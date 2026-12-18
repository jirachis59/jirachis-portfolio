import { z } from "zod";

export const projectSchema = z.object({
  title: z.string().trim().min(2).max(180),
  slug: z.string().trim().max(200).optional(),
  summary: z.string().trim().max(500).optional(),
  description: z.string().trim().max(20000).optional(),
  liveUrl: z.union([z.literal(""), z.url()]).optional(),
  repositoryUrl: z.union([z.literal(""), z.url()]).optional(),
  status: z.enum(["DRAFT", "PUBLISHED", "ARCHIVED"]),
  featured: z.boolean(),
  sortOrder: z.number().int().min(0).max(10000),
});

export type ProjectInput = z.infer<typeof projectSchema>;

export interface Project {
  id: string;
  title: string;
  slug: string;
  summary: string | null;
  description: string | null;
  liveUrl: string | null;
  repositoryUrl: string | null;
  status: "DRAFT" | "PUBLISHED" | "ARCHIVED";
  featured: boolean;
  sortOrder: number;
  categoryName: string | null;
  categorySlug: string | null;
  publishedAt: string | null;
  skills?: string[];
}

export interface PageResult<T> {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface Administrator {
  id: string;
  email: string;
  displayName: string;
  role: string;
}
