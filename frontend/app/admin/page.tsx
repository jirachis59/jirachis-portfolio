"use client";

import Link from "next/link";
import { useCallback, useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { api } from "@/services/api";
import {
  type Administrator,
  type PageResult,
  type Project,
  type ProjectInput,
  projectSchema,
} from "@/types/project";

type Category = { id: string; name: string; slug: string };
type SkillChoice = { id: string; name: string; category: string | null };
type Activity = { id: string; administratorEmail: string | null; action: string; entityType: string | null; createdAt: string };
type DashboardStats = {
  totalProjects: number;
  publishedProjects: number;
  draftProjects: number;
  totalMessages: number;
  unreadMessages: number;
  totalSkills: number;
  recentActivity: Activity[];
};

const emptyProject: ProjectInput = {
  title: "",
  slug: "",
  summary: "",
  description: "",
  liveUrl: "",
  repositoryUrl: "",
  status: "DRAFT",
  featured: false,
  sortOrder: 0,
};

export default function AdminPage() {
  const [administrator, setAdministrator] = useState<Administrator | null>(null);
  const [projects, setProjects] = useState<Project[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [skills, setSkills] = useState<SkillChoice[]>([]);
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [loading, setLoading] = useState(true);
  const [requestError, setRequestError] = useState("");
  const [editingId, setEditingId] = useState<string | null>(null);
  const [signedOut, setSignedOut] = useState(false);
  const [selectedCategoryId, setSelectedCategoryId] = useState("");
  const [selectedSkillIds, setSelectedSkillIds] = useState<string[]>([]);
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<ProjectInput>({ resolver: zodResolver(projectSchema), defaultValues: emptyProject });

  const fetchDashboard = useCallback(async () => {
    const [adminResponse, projectsResponse, categoriesResponse, skillsResponse, statsResponse] = await Promise.all([
      api.get<Administrator>("/admin/me"),
      api.get<PageResult<Project>>("/admin/projects", { params: { page: 0, size: 100 } }),
      api.get<Category[]>("/admin/categories"),
      api.get<SkillChoice[]>("/admin/skills"),
      api.get<DashboardStats>("/admin/dashboard/stats"),
    ]);
    return {
      administrator: adminResponse.data,
      projects: projectsResponse.data.content,
      categories: categoriesResponse.data,
      skills: skillsResponse.data,
      stats: statsResponse.data,
    };
  }, []);

  useEffect(() => {
    let active = true;
    void fetchDashboard()
      .then(({ administrator: currentAdministrator, projects: currentProjects, categories: currentCategories, skills: currentSkills, stats: currentStats }) => {
        if (!active) return;
        setAdministrator(currentAdministrator);
        setProjects(currentProjects);
        setCategories(currentCategories);
        setSkills(currentSkills);
        setStats(currentStats);
      })
      .catch((error: unknown) => {
        if (active) {
          setRequestError(error instanceof Error ? error.message : "Could not load the dashboard.");
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => { active = false; };
  }, [fetchDashboard]);

  const loadDashboard = useCallback(async () => {
    setRequestError("");
    try {
      const { administrator: currentAdministrator, projects: currentProjects, categories: currentCategories, skills: currentSkills, stats: currentStats } = await fetchDashboard();
      setAdministrator(currentAdministrator);
      setProjects(currentProjects);
      setCategories(currentCategories);
      setSkills(currentSkills);
      setStats(currentStats);
    } catch (error) {
      setRequestError(error instanceof Error ? error.message : "Could not load the dashboard.");
    }
  }, [fetchDashboard]);

  const saveProject = async (values: ProjectInput) => {
    setRequestError("");
    try {
      const payload = {
        ...values,
        categoryId: selectedCategoryId || null,
        skillIds: selectedSkillIds,
        liveUrl: values.liveUrl || null,
        repositoryUrl: values.repositoryUrl || null,
      };
      if (editingId) {
        await api.put(`/admin/projects/${editingId}`, payload);
      } else {
        await api.post("/admin/projects", payload);
      }
      setEditingId(null);
      setSelectedCategoryId("");
      setSelectedSkillIds([]);
      reset(emptyProject);
      await loadDashboard();
    } catch (error) {
      setRequestError(error instanceof Error ? error.message : "Could not save this project.");
    }
  };

  const beginEdit = (project: Project) => {
    setEditingId(project.id);
    setSelectedCategoryId(categories.find((category) => category.slug === project.categorySlug)?.id ?? "");
    setSelectedSkillIds(skills.filter((skill) => project.skills?.includes(skill.name)).map((skill) => skill.id));
    reset({
      title: project.title,
      slug: project.slug,
      summary: project.summary ?? "",
      description: project.description ?? "",
      liveUrl: project.liveUrl ?? "",
      repositoryUrl: project.repositoryUrl ?? "",
      status: project.status,
      featured: project.featured,
      sortOrder: project.sortOrder,
    });
  };

  const deleteProject = async (project: Project) => {
    if (!window.confirm(`Delete "${project.title}"? This cannot be undone.`)) return;
    setRequestError("");
    try {
      await api.delete(`/admin/projects/${project.id}`);
      if (editingId === project.id) {
        setEditingId(null);
        setSelectedCategoryId("");
        setSelectedSkillIds([]);
        reset(emptyProject);
      }
      await loadDashboard();
    } catch (error) {
      setRequestError(error instanceof Error ? error.message : "Could not delete this project.");
    }
  };

  const logout = async () => {
    setRequestError("");
    try {
      await api.get("/auth/csrf");
      await api.post("/auth/logout");
      setSignedOut(true);
      setAdministrator(null);
      setProjects([]);
    } catch (error) {
      setRequestError(error instanceof Error ? error.message : "Could not sign out.");
    }
  };

  if (loading) {
    return <main className="admin-shell"><p className="admin-muted">Loading dashboard...</p></main>;
  }

  if (signedOut || !administrator) {
    return (
      <main className="admin-auth">
        <section className="admin-auth-card">
          <p className="admin-eyebrow">ADMIN ACCESS</p>
          <h1>{signedOut ? "You are signed out" : "Sign in required"}</h1>
          <p className="admin-muted">{requestError || "Sign in with an administrator account to continue."}</p>
          <Link className="admin-primary-button admin-button-link" href="/login">Go to sign in</Link>
          <Link className="admin-back-link" href="/">Back to portfolio</Link>
        </section>
      </main>
    );
  }

  return (
    <main className="admin-shell">
      <header className="admin-topbar">
        <Link className="admin-brand" href="/">JA <span>Portfolio Admin</span></Link>
        <div className="admin-account">
          <span>{administrator.displayName} · {administrator.role}</span>
          <Link className="admin-quiet-button" href="/admin/manage">Manage all content</Link>
          <button type="button" className="admin-quiet-button" onClick={() => void logout()}>Sign out</button>
        </div>
      </header>

      <section className="admin-content">
        <div className="admin-heading">
          <div>
            <p className="admin-eyebrow">CONTENT MANAGEMENT</p>
            <h1>Dashboard</h1>
            <p className="admin-muted">Manage the projects shown on your public portfolio.</p>
          </div>
          <Link className="admin-back-link" href="/">View public portfolio ↗</Link>
        </div>

        <div className="admin-stats">
          <article><span>Total projects</span><strong>{stats?.totalProjects ?? projects.length}</strong></article>
          <article><span>Published</span><strong>{stats?.publishedProjects ?? projects.filter((project) => project.status === "PUBLISHED").length}</strong></article>
          <article><span>Drafts</span><strong>{stats?.draftProjects ?? projects.filter((project) => project.status === "DRAFT").length}</strong></article>
          <article><span>Unread messages</span><strong>{stats?.unreadMessages ?? 0}</strong></article>
        </div>

        <div className="admin-grid">
          <section className="admin-panel">
            <p className="admin-eyebrow">{editingId ? "UPDATE PROJECT" : "NEW PROJECT"}</p>
            <h2>{editingId ? "Edit project" : "Create a project"}</h2>
            <form className="admin-form" onSubmit={handleSubmit(saveProject)} noValidate>
              <label htmlFor="project-title">Title</label>
              <input id="project-title" {...register("title")} />
              {errors.title && <small className="admin-error">{errors.title.message}</small>}
              <label htmlFor="project-slug">URL slug <span>(optional)</span></label>
              <input id="project-slug" {...register("slug")} />
              <label htmlFor="project-summary">Summary</label>
              <input id="project-summary" {...register("summary")} />
              <label htmlFor="project-description">Description</label>
              <textarea id="project-description" rows={4} {...register("description")} />
              <label htmlFor="project-live-url">Live URL</label>
              <input id="project-live-url" type="url" {...register("liveUrl")} />
              {errors.liveUrl && <small className="admin-error">{errors.liveUrl.message}</small>}
              <label htmlFor="project-repository-url">Repository URL</label>
              <input id="project-repository-url" type="url" {...register("repositoryUrl")} />
              {errors.repositoryUrl && <small className="admin-error">{errors.repositoryUrl.message}</small>}
              <label htmlFor="project-category">Category</label>
              <select id="project-category" value={selectedCategoryId}
                onChange={(event) => setSelectedCategoryId(event.target.value)}>
                <option value="">No category</option>
                {categories.map((category) => <option key={category.id} value={category.id}>{category.name}</option>)}
              </select>
              <label>Technologies</label>
              <div className="admin-skill-choices">
                {skills.map((skill) => (
                  <label className="admin-checkbox" key={skill.id}>
                    <input type="checkbox" checked={selectedSkillIds.includes(skill.id)}
                      onChange={(event) => setSelectedSkillIds((current) => event.target.checked
                        ? [...current, skill.id]
                        : current.filter((id) => id !== skill.id))} />
                    {skill.name}{skill.category ? ` · ${skill.category}` : ""}
                  </label>
                ))}
                {skills.length === 0 && <span className="admin-muted">Add technologies in Manage all content.</span>}
              </div>
              <label htmlFor="project-status">Status</label>
              <select id="project-status" {...register("status")}>
                <option value="DRAFT">Draft</option>
                <option value="PUBLISHED">Published</option>
                <option value="ARCHIVED">Archived</option>
              </select>
              <label htmlFor="project-sort-order">Display order</label>
              <input id="project-sort-order" type="number" min="0" {...register("sortOrder", { valueAsNumber: true })} />
              <label className="admin-checkbox">
                <input type="checkbox" {...register("featured")} />
                Feature this project
              </label>
              {requestError && <p className="admin-error" role="alert">{requestError}</p>}
              <button className="admin-primary-button" type="submit" disabled={isSubmitting}>
                {isSubmitting ? "Saving..." : editingId ? "Save changes" : "Create project"}
              </button>
              {editingId && (
                <button
                  className="admin-quiet-button"
                  type="button"
                  onClick={() => { setEditingId(null); setSelectedCategoryId(""); setSelectedSkillIds([]); reset(emptyProject); }}
                >
                  Cancel editing
                </button>
              )}
            </form>
          </section>

          <section className="admin-panel">
            <p className="admin-eyebrow">PORTFOLIO CONTENT</p>
            <h2>Projects</h2>
            {projects.length === 0 ? (
              <p className="admin-muted">No projects yet. Create one to get started.</p>
            ) : (
              <div className="admin-project-list">
                {projects.map((project) => (
                  <article className="admin-project-row" key={project.id}>
                    <div>
                      <strong>{project.title}</strong>
                      <span>{project.slug}</span>
                      <small className={`admin-status status-${project.status.toLowerCase()}`}>{project.status}</small>
                    </div>
                    <div className="admin-row-actions">
                      <button type="button" className="admin-quiet-button" onClick={() => beginEdit(project)}>Edit</button>
                      <button type="button" className="admin-danger-button" onClick={() => void deleteProject(project)}>Delete</button>
                    </div>
                  </article>
                ))}
              </div>
            )}
          </section>
        </div>
        <section className="admin-panel admin-recent-activity">
          <p className="admin-eyebrow">AUDIT TRAIL</p>
          <h2>Recent activity</h2>
          {(stats?.recentActivity ?? []).length === 0 ? <p className="admin-muted">No activity recorded yet.</p> : (
            <div className="admin-project-list">
              {stats?.recentActivity.map((item) => (
                <article className="admin-project-row" key={item.id}>
                  <div><strong>{item.action.replaceAll("_", " ")}</strong>
                    <span>{item.administratorEmail ?? "System"} · {item.entityType ?? ""} · {new Date(item.createdAt).toLocaleString()}</span></div>
                </article>
              ))}
            </div>
          )}
        </section>
      </section>
    </main>
  );
}
