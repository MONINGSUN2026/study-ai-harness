import { redirect } from "next/navigation";

/**
 * 홈 페이지.
 * 게시글 목록으로 리다이렉트한다.
 */
export default function Home() {
    redirect("/posts");
}
