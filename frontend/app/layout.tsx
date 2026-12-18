
import type { Metadata } from "next";
import { connection } from "next/server";
import "./globals.css";
import StoreProvider from "@/components/StoreProvider";
import { SERVER_API_BASE_URL } from "@/services/config";

const defaultTitle = "Jirachis Adisu | Full-Stack Software Developer";

const defaultDescription =
  "Jirachis Adisu is a full-stack software developer building useful web applications with React, Next.js, Java, Spring Boot, and PostgreSQL.";

const defaultMetadata: Metadata = {
  title: defaultTitle,
  description: defaultDescription,
  openGraph: {
    title: defaultTitle,
    description: "Building useful, reliable software for real-world problems.",
    type: "website",
  },
};

export async function generateMetadata(): Promise<Metadata> {
  await connection();

  try {
    const response = await fetch(
      `${SERVER_API_BASE_URL}/public/settings`,
      {
        cache: "no-store",
      },
    );

    if (!response.ok) {
      throw new Error(
        `SEO settings request failed with status ${response.status}`,
      );
    }

    const settings = (await response.json()) as {
      key: string;
      value: string | null;
    }[];

    const values = new Map(
      settings.map(({ key, value }) => [key, value ?? ""]),
    );

    const title = values.get("public.seo.title") || defaultTitle;

    const description =
      values.get("public.seo.description") || defaultDescription;

    return {
      ...defaultMetadata,
      title,
      description,
      openGraph: {
        ...defaultMetadata.openGraph,
        title,
        description,
      },
    };
  } catch (error) {
    console.error(
      "Could not load configurable SEO metadata; using the portfolio defaults.",
      error,
    );

    return defaultMetadata;
  }
}

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body>
        <StoreProvider>{children}</StoreProvider>
      </body>
    </html>
  );
}
