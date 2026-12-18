import { z } from "zod";

export const contactSchema = z.object({
  senderName: z.string().trim().min(2).max(160),
  senderEmail: z.email().max(255),
  subject: z.string().trim().max(255).optional(),
  message: z.string().trim().min(10).max(5000),
});

export type ContactSubmission = z.infer<typeof contactSchema>;
