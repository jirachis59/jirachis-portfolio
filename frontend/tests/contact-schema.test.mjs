import test from "node:test";
import assert from "node:assert/strict";
import { contactSchema } from "../types/contact.ts";

test("accepts a complete public contact submission", () => {
  const result = contactSchema.safeParse({
    senderName: "Ada Lovelace",
    senderEmail: "ada@example.com",
    subject: "Project inquiry",
    message: "I would like to discuss a project.",
  });

  assert.equal(result.success, true);
});

test("rejects malformed or incomplete contact submissions", () => {
  const result = contactSchema.safeParse({
    senderName: "A",
    senderEmail: "not-an-email",
    message: "short",
  });

  assert.equal(result.success, false);
  if (!result.success) {
    assert.deepEqual(
      result.error.issues.map((issue) => issue.path[0]).sort(),
      ["message", "senderEmail", "senderName"],
    );
  }
});
