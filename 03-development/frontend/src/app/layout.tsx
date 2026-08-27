import type { Metadata } from "next";
import { Geist, Geist_Mono } from "next/font/google";
import "./globals.css";

import { AuthProvider } from "@/features/auth/auth-context";
import { NavBar } from "@/components/nav-bar";

const geistSans = Geist({
    variable: "--font-geist-sans",
    subsets: ["latin"],
});

const geistMono = Geist_Mono({
    variable: "--font-geist-mono",
    subsets: ["latin"],
});

export const metadata: Metadata = {
    title: "Test Board",
    description: "테스트 보드 MVP",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
    return (
        <html
            lang="ko"
            className={`${geistSans.variable} ${geistMono.variable}`}
        >
            <body>
                <AuthProvider>
                    <NavBar />
                    <div className="page-container">{children}</div>
                </AuthProvider>
            </body>
        </html>
    );
}
