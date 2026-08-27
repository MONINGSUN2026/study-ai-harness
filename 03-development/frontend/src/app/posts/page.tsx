import { Suspense } from "react";

import PostsView from "./posts-view";

/**
 * UI-1 게시글 목록 화면.
 * useSearchParams를 사용하는 PostsView를 Suspense 경계로 감싸
 * Next.js 16 프리렌더링 규칙을 준수한다.
 */
export default function PostsPage() {
    return (
        <Suspense fallback={<p>로딩 중...</p>}>
            <PostsView />
        </Suspense>
    );
}
