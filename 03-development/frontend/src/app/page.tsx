import styles from "./page.module.css";

/**
 * 홈 페이지.
 * 게시글 화면 구현 전 임시 랜딩 페이지.
 */
export default function Home() {
    return (
        <main className={styles.main}>
            <h1>Test Board</h1>
            <p>테스트 보드 MVP</p>
        </main>
    );
}
