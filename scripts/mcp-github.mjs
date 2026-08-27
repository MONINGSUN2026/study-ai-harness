#!/usr/bin/env node
/**
 * MCP stdio → HTTP 프록시 (GitHub Copilot 원격 MCP)
 *
 * - .private/mcp-github-token.dpapi (raw DPAPI blob) 만 읽는다.
 *   이 파일은 사용자가 직접 생성·관리하며, 스크립트는 평문 토큰 파일에 접근하지 않는다.
 * - Windows DPAPI(CurrentUser)로 복호화한 토큰은 프로세스 메모리에만 보관되며
 *   환경변수·디스크 평문으로는 노출되지 않는다.
 * - stdin 으로 받은 JSON-RPC 메시지를 https://api.githubcopilot.com/mcp/ 에
 *   Authorization: Bearer <token> 헤더와 함께 POST 전달하고,
 *   응답(JSON 또는 text/event-stream)을 stdout 으로 다시 JSON-RPC 라인으로 출력한다.
 *
 * 외부 npm 의존성 없음. Node v24 내장 fetch(스트리밍) + child_process(PowerShell) 사용.
 */
import { readFileSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';
import path from 'node:path';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const REPO_ROOT = path.resolve(__dirname, '..');

// 거버넌스 예외: .private/ 하위의 DPAPI 토큰 파일만 읽는다.
const DPAPI_FILE = path.join(REPO_ROOT, '.private', 'token', 'mcp-github-token.dpapi');
const ENDPOINT = 'https://api.githubcopilot.com/mcp/';

const log = (...a) => process.stderr.write('[mcp-github] ' + a.join(' ') + '\n');

/**
 * DPAPI(CurrentUser) 복호화.
 * base64 암호문을 PowerShell stdin 으로 전달 → base64 평문 반환.
 * Node 가 인코딩/디코딩을 담당해 토큰 값이 PS argv 에 직접 노출되지 않는다.
 */
function dpapiUnprotect(encBytes) {
    const b64In = Buffer.from(encBytes).toString('base64');
    const ps = [
        '$ErrorActionPreference = "Stop"',
        'Add-Type -AssemblyName System.Security',
        '$b64 = ($input | Out-String).Trim()',
        '$in = [Convert]::FromBase64String($b64)',
        '$out = [System.Security.Cryptography.ProtectedData]::Unprotect($in, $null, [System.Security.Cryptography.DataProtectionScope]::CurrentUser)',
        '[Convert]::ToBase64String($out)',
    ].join(';');
    const b64Out = execFileSync('powershell', ['-NoProfile', '-NonInteractive', '-Command', ps], {
        input: b64In,
        encoding: 'utf8',
    }).trim();
    return Buffer.from(b64Out, 'base64').toString('utf8');
}

let token;
try {
    const encBytes = readFileSync(DPAPI_FILE);
    token = dpapiUnprotect(encBytes).trim();
    if (!token) throw new Error('decrypted token is empty');
    log('token decrypted from DPAPI, len=' + token.length);
} catch (e) {
    log('FATAL: cannot decrypt token:', e.message);
    process.exit(1);
}

let sessionId = null;

function writeMessage(text) {
    const t = text.trim();
    if (!t) return;
    // 단일 라인으로 정규화해 stdio 줄구분 프로토콜 유지
    try {
        process.stdout.write(JSON.stringify(JSON.parse(t)) + '\n');
    } catch {
        process.stdout.write(t + '\n');
    }
}

function emitSSEBlock(block) {
    const data = block
        .split('\n')
        .filter((l) => l.startsWith('data:'))
        .map((l) => l.slice(5).replace(/^ /, ''));
    if (data.length) writeMessage(data.join('\n'));
}

async function handle(line) {
    let req;
    try {
        req = JSON.parse(line);
    } catch {
        return; // JSON-RPC 가 아니면 무시
    }

    const headers = {
        'Content-Type': 'application/json',
        'Accept': 'application/json, text/event-stream',
        'Authorization': `Bearer ${token}`,
    };
    if (sessionId) headers['Mcp-Session-Id'] = sessionId;

    let res;
    try {
        res = await fetch(ENDPOINT, { method: 'POST', headers, body: line });
    } catch (e) {
        if (req.id !== undefined) {
            process.stdout.write(
                JSON.stringify({ jsonrpc: '2.0', id: req.id, error: { code: -32603, message: String(e) } }) + '\n'
            );
        }
        return;
    }

    const sid = res.headers.get('mcp-session-id');
    if (sid) sessionId = sid;

    const ct = res.headers.get('content-type') || '';
    if (ct.includes('text/event-stream')) {
        const reader = res.body.getReader();
        const dec = new TextDecoder();
        let buf = '';
        for (;;) {
            const { value, done } = await reader.read();
            if (done) break;
            buf += dec.decode(value, { stream: true });
            let i;
            while ((i = buf.indexOf('\n\n')) !== -1) {
                emitSSEBlock(buf.slice(0, i));
                buf = buf.slice(i + 2);
            }
        }
        if (buf.trim()) emitSSEBlock(buf); // 잔여 블록 flush
    } else {
        const text = await res.text();
        if (!text.trim() && res.status >= 400 && req.id !== undefined) {
            process.stdout.write(
                JSON.stringify({
                    jsonrpc: '2.0',
                    id: req.id,
                    error: { code: -32603, message: `HTTP ${res.status}` },
                }) + '\n'
            );
            return;
        }
        writeMessage(text);
    }
}

// 요청 직렬화 — 응답 순서 보장
let chain = Promise.resolve();
let pending = '';

process.stdin.on('data', (chunk) => {
    pending += chunk.toString();
    let i;
    while ((i = pending.indexOf('\n')) !== -1) {
        const line = pending.slice(0, i);
        pending = pending.slice(i + 1);
        if (line.trim()) {
            const l = line;
            chain = chain.then(() => handle(l));
        }
    }
});

process.stdin.on('end', () => process.exit(0));
