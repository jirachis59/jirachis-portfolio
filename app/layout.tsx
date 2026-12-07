import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Jirachis Adisu | Full-Stack Software Developer",
  description:
    "Jirachis Adisu is a full-stack software developer building useful web applications with React, Next.js, Java, Spring Boot, and PostgreSQL.",
  openGraph: {
    title: "Jirachis Adisu | Full-Stack Software Developer",
    description: "Building useful, reliable software for real-world problems.",
    type: "website",
  },
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
