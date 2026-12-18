"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { api } from "@/services/api";

const loginSchema = z.object({
  email: z.email().max(255),
  password: z.string().min(1).max(72),
});

type LoginInput = z.infer<typeof loginSchema>;

export default function LoginPage() {
  const router = useRouter();
  const [requestError, setRequestError] = useState("");
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginInput>({ resolver: zodResolver(loginSchema) });

  const onSubmit = async (values: LoginInput) => {
    setRequestError("");
    try {
      await api.get("/auth/csrf");
      await api.post("/auth/login", values);
      await api.get("/auth/csrf");
      router.replace("/admin");
    } catch (error) {
      setRequestError(error instanceof Error ? error.message : "Unable to sign in.");
    }
  };

  return (
    <main className="admin-auth">
      <section className="admin-auth-card">
        <Link className="admin-brand" href="/">JA <span>Jirachis Adisu</span></Link>
        <p className="admin-eyebrow">PRIVATE WORKSPACE</p>
        <h1>Welcome back</h1>
        <p className="admin-muted">Sign in to manage your portfolio content.</p>
        <form className="admin-form" onSubmit={handleSubmit(onSubmit)} noValidate>
          <label htmlFor="email">Email address</label>
          <input id="email" type="email" autoComplete="username" {...register("email")} />
          {errors.email && <small className="admin-error">{errors.email.message}</small>}
          <label htmlFor="password">Password</label>
          <input id="password" type="password" autoComplete="current-password" {...register("password")} />
          {errors.password && <small className="admin-error">{errors.password.message}</small>}
          {requestError && <p className="admin-error" role="alert">{requestError}</p>}
          <button className="admin-primary-button" type="submit" disabled={isSubmitting}>
            {isSubmitting ? "Signing in..." : "Sign in"}
          </button>
        </form>
        <Link className="admin-back-link" href="/">Back to portfolio</Link>
      </section>
    </main>
  );
}
