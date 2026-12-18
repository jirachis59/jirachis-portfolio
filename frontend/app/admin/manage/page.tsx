
"use client";

import Link from "next/link";
import { useCallback, useEffect, useMemo, useState } from "react";
import { api, BROWSER_API_BASE_URL } from "@/services/api";
import type { Administrator, PageResult, Project } from "@/types/project";

type Value = string | number | boolean | null | undefined;
type Row = Record<string, Value> & { id?: string };

type Field = {
  key: string;
  label: string;
  type?: "text" | "email" | "url" | "date" | "number" | "textarea" | "checkbox";
  required?: boolean;
};

type Section =
  | "profile"
  | "categories"
  | "skills"
  | "education"
  | "experience"
  | "messages"
  | "files"
  | "settings"
  | "activity";

const resourceFields: Partial<Record<Section, Field[]>> = {
  profile: [
    { key: "fullName", label: "Full name", required: true },
    { key: "headline", label: "Headline", required: true },
    { key: "summary", label: "Biography", type: "textarea" },
    { key: "email", label: "Contact email", type: "email" },
    { key: "phone", label: "Phone" },
    { key: "location", label: "Location" },
    { key: "githubUrl", label: "GitHub URL", type: "url" },
    { key: "linkedinUrl", label: "LinkedIn URL", type: "url" },
  ],
  categories: [
    { key: "name", label: "Category name", required: true },
    { key: "slug", label: "URL slug" },
  ],
  skills: [
    { key: "name", label: "Skill", required: true },
    { key: "slug", label: "URL slug" },
    { key: "category", label: "Skill category" },
    { key: "proficiency", label: "Proficiency" },
    { key: "sortOrder", label: "Display order", type: "number" },
  ],
  education: [
    { key: "institution", label: "Institution", required: true },
    { key: "degree", label: "Degree" },
    { key: "fieldOfStudy", label: "Field of study" },
    { key: "startDate", label: "Start date", type: "date" },
    { key: "endDate", label: "End date", type: "date" },
    { key: "description", label: "Description", type: "textarea" },
    { key: "sortOrder", label: "Display order", type: "number" },
  ],
  experience: [
    { key: "organization", label: "Organization", required: true },
    { key: "position", label: "Position", required: true },
    { key: "location", label: "Location" },
    { key: "employmentType", label: "Employment type" },
    { key: "startDate", label: "Start date", type: "date" },
    { key: "endDate", label: "End date", type: "date" },
    { key: "currentPosition", label: "Current position", type: "checkbox" },
    { key: "description", label: "Description", type: "textarea" },
    { key: "sortOrder", label: "Display order", type: "number" },
  ],
};

const endpoints: Partial<Record<Section, string>> = {
  categories: "/admin/categories",
  skills: "/admin/skills",
  education: "/admin/education",
  experience: "/admin/experience",
};

const sections: { id: Section; label: string }[] = [
  { id: "profile", label: "Profile" },
  { id: "categories", label: "Categories" },
  { id: "skills", label: "Skills" },
  { id: "education", label: "Education" },
  { id: "experience", label: "Experience" },
  { id: "messages", label: "Messages" },
  { id: "files", label: "Files" },
  { id: "settings", label: "Settings" },
  { id: "activity", label: "Activity" },
];

const emptyValues = (fields: Field[]) =>
  Object.fromEntries(
    fields.map((field) => [
      field.key,
      field.type === "checkbox" ? false : "",
    ]),
  ) as Record<string, Value>;

const valueAsString = (value: Value) =>
  value == null ? "" : String(value);

export default function AdminManagePage() {
  const [administrator, setAdministrator] =
    useState<Administrator | null>(null);

  const [section, setSection] = useState<Section>("profile");
  const [rows, setRows] = useState<Row[]>([]);
  const [profile, setProfile] = useState<Row | null>(null);
  const [draft, setDraft] = useState<Record<string, Value>>({});
  const [editingId, setEditingId] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [projectList, setProjectList] = useState<Project[]>([]);
  const [selectedProjectId, setSelectedProjectId] = useState("");
  const [images, setImages] = useState<Row[]>([]);
  const [cv, setCv] = useState<Row | null>(null);

  const [settingsDraft, setSettingsDraft] = useState({
    key: "",
    value: "",
    description: "",
  });

  const fields = useMemo(
    () => resourceFields[section] ?? [],
    [section],
  );

  const endpoint = endpoints[section];

  const loadSection = useCallback(async () => {
    if (section === "profile") {
      const response = await api.get<Row>("/admin/profile");

      setProfile(response.data);

      setDraft(
        Object.fromEntries(
          (resourceFields.profile ?? []).map((field) => [
            field.key,
            response.data[field.key] ?? "",
          ]),
        ),
      );

      return;
    }

    if (endpoint) {
      const response = await api.get<Row[]>(endpoint);
      setRows(response.data);
      return;
    }

    if (section === "messages") {
      const response = await api.get<PageResult<Row>>(
        "/admin/contact-messages",
        { params: { page: 0, size: 50 } },
      );

      setRows(response.data.content);
      return;
    }

    if (section === "settings") {
      const response = await api.get<Row[]>("/admin/settings");
      setRows(response.data);
      return;
    }

    if (section === "activity") {
      const response = await api.get<PageResult<Row>>(
        "/admin/activity-logs",
        { params: { page: 0, size: 50 } },
      );

      setRows(response.data.content);
      return;
    }

    if (section === "files") {
      const response = await api.get<PageResult<Project>>(
        "/admin/projects",
        { params: { page: 0, size: 100 } },
      );

      setProjectList(response.data.content);

      if (!selectedProjectId && response.data.content[0]) {
        setSelectedProjectId(response.data.content[0].id);
      }

      try {
        const cvResponse = await api.get<Row>("/admin/cv");
        setCv(cvResponse.data);
      } catch (requestError) {
        if (
          requestError instanceof Error &&
          requestError.message.includes("CV is not available")
        ) {
          setCv(null);
        } else {
          throw requestError;
        }
      }
    }
  }, [endpoint, section, selectedProjectId]);

  useEffect(() => {
    let active = true;

    void api
      .get<Administrator>("/admin/me")
      .then((response) => {
        if (active) {
          setAdministrator(response.data);
        }
      })
      .catch((requestError: unknown) => {
        if (active) {
          setError(
            requestError instanceof Error
              ? requestError.message
              : "Administrator sign-in is required.",
          );
        }
      })
      .finally(() => {
        if (active) {
          setLoading(false);
        }
      });

    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    if (!administrator) return;

    let active = true;

    void Promise.resolve()
      .then(() => loadSection())
      .catch((requestError: unknown) => {
        if (active) {
          setError(
            requestError instanceof Error
              ? requestError.message
              : "Could not load this section.",
          );
        }
      });

    return () => {
      active = false;
    };
  }, [administrator, loadSection]);

  useEffect(() => {
    if (section !== "files" || !selectedProjectId) return;

    let active = true;

    void api
      .get<Row[]>(`/admin/projects/${selectedProjectId}/images`)
      .then((response) => {
        if (active) {
          setImages(response.data);
        }
      })
      .catch((requestError: unknown) => {
        if (active) {
          setError(
            requestError instanceof Error
              ? requestError.message
              : "Could not load project images.",
          );
        }
      });

    return () => {
      active = false;
    };
  }, [section, selectedProjectId]);

  const prepareMutation = async () => {
    await api.get("/auth/csrf");
  };

  const saveResource = async (
    event: React.FormEvent<HTMLFormElement>,
  ) => {
    event.preventDefault();

    setBusy(true);
    setError("");
    setMessage("");

    try {
      await prepareMutation();

      if (section === "profile") {
        const response = await api.put<Row>("/admin/profile", draft);
        setProfile(response.data);
      } else if (endpoint) {
        const payload = Object.fromEntries(
          fields.map((field) => {
            const value = draft[field.key];

            if (field.type === "number") {
              return [field.key, Number(value || 0)];
            }

            if (field.type === "checkbox") {
              return [field.key, Boolean(value)];
            }

            return [field.key, value === "" ? null : value];
          }),
        );

        if (editingId) {
          await api.put(`${endpoint}/${editingId}`, payload);
        } else {
          await api.post(endpoint, payload);
        }

        setDraft(emptyValues(fields));
        setEditingId(null);
        await loadSection();
      }

      setMessage("Changes saved.");
    } catch (requestError) {
      setError(
        requestError instanceof Error
          ? requestError.message
          : "Could not save changes.",
      );
    } finally {
      setBusy(false);
    }
  };

  const editRow = (row: Row) => {
    setEditingId(row.id ?? null);

    setDraft(
      Object.fromEntries(
        fields.map((field) => [
          field.key,
          row[field.key] ?? "",
        ]),
      ),
    );
  };

  const deleteRow = async (row: Row) => {
    if (
      !row.id ||
      !endpoint ||
      !window.confirm("Delete this item? This cannot be undone.")
    ) {
      return;
    }

    setBusy(true);
    setError("");

    try {
      await prepareMutation();
      await api.delete(`${endpoint}/${row.id}`);
      await loadSection();
      setMessage("Item deleted.");
    } catch (requestError) {
      setError(
        requestError instanceof Error
          ? requestError.message
          : "Could not delete this item.",
      );
    } finally {
      setBusy(false);
    }
  };

  const saveSetting = async (
    event: React.FormEvent<HTMLFormElement>,
  ) => {
    event.preventDefault();

    setBusy(true);
    setError("");

    try {
      await prepareMutation();
      await api.put("/admin/settings", settingsDraft);

      setSettingsDraft({
        key: "",
        value: "",
        description: "",
      });

      await loadSection();
      setMessage("Setting saved.");
    } catch (requestError) {
      setError(
        requestError instanceof Error
          ? requestError.message
          : "Could not save the setting.",
      );
    } finally {
      setBusy(false);
    }
  };

  const deleteSetting = async (key: string) => {
    if (!window.confirm(`Delete setting "${key}"?`)) return;

    setBusy(true);

    try {
      await prepareMutation();
      await api.delete(`/admin/settings/${encodeURIComponent(key)}`);
      await loadSection();
    } catch (requestError) {
      setError(
        requestError instanceof Error
          ? requestError.message
          : "Could not delete the setting.",
      );
    } finally {
      setBusy(false);
    }
  };

  const changeMessageStatus = async (
    id: string,
    status: string,
  ) => {
    setBusy(true);
    setError("");

    try {
      await prepareMutation();

      await api.patch(
        `/admin/contact-messages/${id}/status`,
        { status },
      );

      await loadSection();
    } catch (requestError) {
      setError(
        requestError instanceof Error
          ? requestError.message
          : "Could not update the message.",
      );
    } finally {
      setBusy(false);
    }
  };

  const deleteMessage = async (id: string) => {
    if (!window.confirm("Delete this message? This cannot be undone.")) {
      return;
    }

    setBusy(true);

    try {
      await prepareMutation();
      await api.delete(`/admin/contact-messages/${id}`);
      await loadSection();
    } catch (requestError) {
      setError(
        requestError instanceof Error
          ? requestError.message
          : "Could not delete this message.",
      );
    } finally {
      setBusy(false);
    }
  };

  const uploadFile = async (
    event: React.ChangeEvent<HTMLInputElement>,
    url: string,
  ) => {
    const file = event.target.files?.[0];

    if (!file) return;

    const body = new FormData();
    body.append("file", file);

    if (url.includes("/projects/")) {
      body.append("altText", file.name);
    }

    setBusy(true);
    setError("");

    try {
      await prepareMutation();

      await api.post(url, body, {
        headers: {
          "Content-Type": "multipart/form-data",
        },
      });

      if (url.includes("/projects/")) {
        const response = await api.get<Row[]>(
          `/admin/projects/${selectedProjectId}/images`,
        );

        setImages(response.data);
      } else {
        await loadSection();
      }

      setMessage("Upload complete.");
    } catch (requestError) {
      setError(
        requestError instanceof Error
          ? requestError.message
          : "Upload failed.",
      );
    } finally {
      setBusy(false);
      event.target.value = "";
    }
  };

  const deleteImage = async (id: string) => {
    if (!window.confirm("Delete this image?")) return;

    setBusy(true);

    try {
      await prepareMutation();
      await api.delete(`/admin/project-images/${id}`);

      const response = await api.get<Row[]>(
        `/admin/projects/${selectedProjectId}/images`,
      );

      setImages(response.data);
    } catch (requestError) {
      setError(
        requestError instanceof Error
          ? requestError.message
          : "Could not delete the image.",
      );
    } finally {
      setBusy(false);
    }
  };

  const deleteCv = async () => {
    if (!window.confirm("Remove the public CV?")) return;

    setBusy(true);

    try {
      await prepareMutation();
      await api.delete("/admin/cv");
      setCv(null);
    } catch (requestError) {
      setError(
        requestError instanceof Error
          ? requestError.message
          : "Could not remove the CV.",
      );
    } finally {
      setBusy(false);
    }
  };

  const renderFields = () =>
    fields.map((field) => (
      <label
        key={field.key}
        className={
          field.type === "checkbox"
            ? "admin-checkbox"
            : undefined
        }
      >
        {field.type === "checkbox" ? (
          <>
            <input
              type="checkbox"
              checked={Boolean(draft[field.key])}
              onChange={(event) =>
                setDraft((current) => ({
                  ...current,
                  [field.key]: event.target.checked,
                }))
              }
            />
            {field.label}
          </>
        ) : (
          <>
            {field.label}

            {field.type === "textarea" ? (
              <textarea
                required={field.required}
                rows={5}
                value={valueAsString(draft[field.key])}
                onChange={(event) =>
                  setDraft((current) => ({
                    ...current,
                    [field.key]: event.target.value,
                  }))
                }
              />
            ) : (
              <input
                required={field.required}
                type={field.type ?? "text"}
                min={field.type === "number" ? 0 : undefined}
                value={valueAsString(draft[field.key])}
                onChange={(event) =>
                  setDraft((current) => ({
                    ...current,
                    [field.key]:
                      field.type === "number"
                        ? Number(event.target.value)
                        : event.target.value,
                  }))
                }
              />
            )}
          </>
        )}
      </label>
    ));

  if (loading) {
    return (
      <main className="admin-shell">
        <p className="admin-muted">Loading administration...</p>
      </main>
    );
  }

  if (!administrator) {
    return (
      <main className="admin-auth">
        <section className="admin-auth-card">
          <h1>Administrator sign-in required</h1>

          <p className="admin-muted">
            {error || "Sign in to manage portfolio content."}
          </p>

          <Link
            className="admin-primary-button admin-button-link"
            href="/login"
          >
            Go to sign in
          </Link>
        </section>
      </main>
    );
  }

  return (
    <main className="admin-shell">
      <header className="admin-topbar">
        <Link className="admin-brand" href="/">
          JA <span>Portfolio Admin</span>
        </Link>

        <div className="admin-account">
          <span>
            {administrator.displayName} · {administrator.role}
          </span>

          <Link className="admin-quiet-button" href="/admin">
            Projects dashboard
          </Link>
        </div>
      </header>

      <section className="admin-content">
        <div className="admin-heading">
          <div>
            <p className="admin-eyebrow">PORTFOLIO MANAGEMENT</p>
            <h1>Content workspace</h1>

            <p className="admin-muted">
              Update public content and manage visitor messages.
            </p>
          </div>
        </div>

        <nav
          className="admin-tabs"
          aria-label="Content management sections"
        >
          {sections.map((item) => (
            <button
              type="button"
              className={
                section === item.id
                  ? "admin-tab active"
                  : "admin-tab"
              }
              key={item.id}
              onClick={() => {
                setSection(item.id);
                setRows([]);
                setImages([]);
                setMessage("");
                setError("");
                setEditingId(null);
              }}
            >
              {item.label}
            </button>
          ))}
        </nav>

        {error && (
          <p className="admin-error" role="alert">
            {error}
          </p>
        )}

        {message && (
          <p className="admin-success" role="status">
            {message}
          </p>
        )}

        {section === "profile" && (
          <div className="admin-grid">
            <section className="admin-panel">
              <p className="admin-eyebrow">PUBLIC PROFILE</p>
              <h2>Edit profile</h2>

              <form
                className="admin-form"
                onSubmit={(event) => void saveResource(event)}
              >
                {renderFields()}

                <button
                  className="admin-primary-button"
                  disabled={busy}
                >
                  {busy ? "Saving..." : "Save profile"}
                </button>
              </form>
            </section>

            <section className="admin-panel">
              <p className="admin-eyebrow">PROFILE PHOTO</p>
              <h2>Update profile image</h2>

              <p className="admin-muted">
                PNG, JPEG, or WebP up to the configured upload limit.
              </p>

              {profile?.profileImageUrl && (
                // eslint-disable-next-line @next/next/no-img-element
                <img
                  className="admin-profile-preview"
                  src={`${BROWSER_API_BASE_URL}${String(profile.profileImageUrl)}`}
                  alt="Current profile"
                />
              )}

              <label className="admin-upload-label">
                Choose an image

                <input
                  type="file"
                  accept="image/png,image/jpeg,image/webp"
                  disabled={busy}
                  onChange={(event) =>
                    void uploadFile(event, "/admin/profile-image")
                  }
                />
              </label>

              {profile?.profileImageUrl && (
                <button
                  className="admin-danger-button"
                  type="button"
                  disabled={busy}
                  onClick={async () => {
                    setBusy(true);

                    try {
                      await prepareMutation();
                      await api.delete("/admin/profile-image");
                      await loadSection();
                    } catch (requestError) {
                      setError(
                        requestError instanceof Error
                          ? requestError.message
                          : "Could not remove profile image.",
                      );
                    } finally {
                      setBusy(false);
                    }
                  }}
                >
                  Remove profile image
                </button>
              )}
            </section>
          </div>
        )}

        {endpoint && (
          <div className="admin-grid">
            <section className="admin-panel">
              <p className="admin-eyebrow">
                {editingId ? "UPDATE ITEM" : "NEW ITEM"}
              </p>

              <h2>
                {editingId ? `Edit ${section}` : `Add ${section}`}
              </h2>

              <form
                className="admin-form"
                onSubmit={(event) => void saveResource(event)}
              >
                {renderFields()}

                <button
                  className="admin-primary-button"
                  disabled={busy}
                >
                  {busy
                    ? "Saving..."
                    : editingId
                      ? "Save changes"
                      : "Add item"}
                </button>

                {editingId && (
                  <button
                    className="admin-quiet-button"
                    type="button"
                    onClick={() => {
                      setEditingId(null);
                      setDraft(emptyValues(fields));
                    }}
                  >
                    Cancel
                  </button>
                )}
              </form>
            </section>

            <section className="admin-panel">
              <p className="admin-eyebrow">SAVED CONTENT</p>
              <h2>{section}</h2>

              {rows.length === 0 ? (
                <p className="admin-muted">No items yet.</p>
              ) : (
                <div className="admin-project-list">
                  {rows.map((row) => (
                    <article
                      className="admin-project-row"
                      key={row.id}
                    >
                      <div>
                        <strong>
                          {String(
                            row.name ??
                              row.institution ??
                              row.organization ??
                              row.position ??
                              "Item",
                          )}
                        </strong>

                        <span>
                          {String(
                            row.slug ??
                              row.category ??
                              row.degree ??
                              row.employmentType ??
                              "",
                          )}
                        </span>
                      </div>

                      <div className="admin-row-actions">
                        <button
                          className="admin-quiet-button"
                          type="button"
                          onClick={() => editRow(row)}
                        >
                          Edit
                        </button>

                        <button
                          className="admin-danger-button"
                          type="button"
                          disabled={busy}
                          onClick={() => void deleteRow(row)}
                        >
                          Delete
                        </button>
                      </div>
                    </article>
                  ))}
                </div>
              )}
            </section>
          </div>
        )}

        {section === "messages" && (
          <section className="admin-panel">
            <p className="admin-eyebrow">CONTACT INBOX</p>
            <h2>Visitor messages</h2>

            {rows.length === 0 ? (
              <p className="admin-muted">No messages received.</p>
            ) : (
              rows.map((row) => (
                <article className="admin-message" key={row.id}>
                  <div className="admin-message-heading">
                    <strong>
                      {String(row.subject || "No subject")}
                    </strong>

                    <span>{String(row.status)}</span>
                  </div>

                  <p>
                    <a href={`mailto:${String(row.senderEmail)}`}>
                      {String(row.senderName)} · {String(row.senderEmail)}
                    </a>
                  </p>

                  <p>{String(row.message)}</p>

                  <div className="admin-row-actions">
                    <select
                      aria-label={`Set status for message from ${String(row.senderName)}`}
                      value={String(row.status)}
                      disabled={busy}
                      onChange={(event) =>
                        void changeMessageStatus(
                          String(row.id),
                          event.target.value,
                        )
                      }
                    >
                      {["UNREAD", "READ", "REPLIED", "ARCHIVED"].map(
                        (status) => (
                          <option key={status}>{status}</option>
                        ),
                      )}
                    </select>

                    <button
                      className="admin-danger-button"
                      type="button"
                      disabled={busy}
                      onClick={() => void deleteMessage(String(row.id))}
                    >
                      Delete
                    </button>
                  </div>
                </article>
              ))
            )}
          </section>
        )}

        {section === "files" && (
          <div className="admin-grid">
            <section className="admin-panel">
              <p className="admin-eyebrow">PROJECT SCREENSHOTS</p>
              <h2>Project images</h2>

              <label className="admin-form">
                Project

                <select
                  value={selectedProjectId}
                  onChange={(event) => {
                    setImages([]);
                    setSelectedProjectId(event.target.value);
                  }}
                >
                  <option value="">Select a project</option>

                  {projectList.map((project) => (
                    <option key={project.id} value={project.id}>
                      {project.title}
                    </option>
                  ))}
                </select>
              </label>

              {selectedProjectId && (
                <label className="admin-upload-label">
                  Upload screenshot

                  <input
                    type="file"
                    accept="image/png,image/jpeg,image/webp"
                    disabled={busy}
                    onChange={(event) =>
                      void uploadFile(
                        event,
                        `/admin/projects/${selectedProjectId}/images`,
                      )
                    }
                  />
                </label>
              )}

              {images.map((image) => (
                <article
                  className="admin-project-row"
                  key={image.id}
                >
                  <span>
                    {String(image.originalFilename)} ·{" "}
                    {String(image.contentType)}
                  </span>

                  <button
                    className="admin-danger-button"
                    type="button"
                    disabled={busy}
                    onClick={() => void deleteImage(String(image.id))}
                  >
                    Delete
                  </button>
                </article>
              ))}
            </section>

            <section className="admin-panel">
              <p className="admin-eyebrow">PUBLIC RESUME</p>
              <h2>CV / resume</h2>

              {cv ? (
                <p className="admin-muted">
                  {String(cv.originalFilename)} ·{" "}
                  {Math.ceil(Number(cv.fileSize) / 1024)} KB
                </p>
              ) : (
                <p className="admin-muted">No CV uploaded.</p>
              )}

              <label className="admin-upload-label">
                Upload or replace PDF

                <input
                  type="file"
                  accept="application/pdf,.pdf"
                  disabled={busy}
                  onChange={(event) =>
                    void uploadFile(event, "/admin/cv")
                  }
                />
              </label>

              {cv && (
                <button
                  className="admin-danger-button"
                  type="button"
                  disabled={busy}
                  onClick={() => void deleteCv()}
                >
                  Remove public CV
                </button>
              )}

              {cv && (
                <a
                  className="admin-back-link"
                  href={`${BROWSER_API_BASE_URL}/public/cv`}
                >
                  Download current CV
                </a>
              )}
            </section>
          </div>
        )}

        {section === "settings" && (
          <div className="admin-grid">
            <section className="admin-panel">
              <p className="admin-eyebrow">WEBSITE SETTINGS</p>
              <h2>Add or update a setting</h2>

              <form
                className="admin-form"
                onSubmit={(event) => void saveSetting(event)}
              >
                <label>
                  Key

                  <input
                    required
                    maxLength={120}
                    placeholder="public.theme or public.seo.title"
                    value={settingsDraft.key}
                    onChange={(event) =>
                      setSettingsDraft((current) => ({
                        ...current,
                        key: event.target.value,
                      }))
                    }
                  />
                </label>

                <label>
                  Value

                  <textarea
                    rows={4}
                    maxLength={5000}
                    value={settingsDraft.value}
                    onChange={(event) =>
                      setSettingsDraft((current) => ({
                        ...current,
                        value: event.target.value,
                      }))
                    }
                  />
                </label>

                <label>
                  Description

                  <input
                    maxLength={255}
                    value={settingsDraft.description}
                    onChange={(event) =>
                      setSettingsDraft((current) => ({
                        ...current,
                        description: event.target.value,
                      }))
                    }
                  />
                </label>

                <button
                  className="admin-primary-button"
                  disabled={busy}
                >
                  Save setting
                </button>
              </form>
            </section>

            <section className="admin-panel">
              <p className="admin-eyebrow">CURRENT SETTINGS</p>
              <h2>Stored values</h2>

              {rows.map((row) => (
                <article
                  className="admin-project-row"
                  key={String(row.key)}
                >
                  <div>
                    <strong>{String(row.key)}</strong>
                    <span>{String(row.description ?? "")}</span>
                    <p>{String(row.value ?? "")}</p>
                  </div>

                  <button
                    className="admin-primary-button"
                    type="button"
                    disabled={busy}
                    onClick={() =>
                      setSettingsDraft({
                        key: String(row.key),
                        value: String(row.value ?? ""),
                        description: String(row.description ?? ""),
                      })
                    }
                  >
                    Edit
                  </button>

                  <button
                    className="admin-danger-button"
                    type="button"
                    disabled={busy}
                    onClick={() => void deleteSetting(String(row.key))}
                  >
                    Delete
                  </button>
                </article>
              ))}
            </section>
          </div>
        )}

        {section === "activity" && (
          <section className="admin-panel">
            <p className="admin-eyebrow">ADMINISTRATIVE AUDIT</p>
            <h2>Recent activity</h2>

            {rows.length === 0 ? (
              <p className="admin-muted">No activity recorded yet.</p>
            ) : (
              rows.map((row) => (
                <article
                  className="admin-project-row"
                  key={row.id}
                >
                  <div>
                    <strong>{String(row.action)}</strong>

                    <span>
                      {String(row.administratorEmail ?? "System")} ·{" "}
                      {String(row.entityType ?? "")} ·{" "}
                      {String(row.createdAt ?? "")}
                    </span>
                  </div>
                </article>
              ))
            )}
          </section>
        )}
      </section>
    </main>
  );
}
