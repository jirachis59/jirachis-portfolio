
import type { Metadata } from "next";
import { notFound } from "next/navigation";
import {
  BROWSER_API_BASE_URL,
  SERVER_API_BASE_URL,
} from "@/services/config";

type ProjectImage = {
  id: string;
  originalFilename: string;
  contentType: string;
  fileSize: number;
  altText: string;
  sortOrder: number;
  url: string;
};

type Project = {
  id: string;
  title: string;
  slug: string;
  summary: string;
  description: string;
  status: string;
  technologies: string[];
  sourceUrl?: string | null;
  liveUrl?: string | null;
  images?: ProjectImage[];
};

type ProjectPageProps = {
  params: Promise<{ slug: string }>;
};

async function getProject(slug: string): Promise<Project | null> {
  const response = await fetch(
    `${SERVER_API_BASE_URL}/public/projects/${encodeURIComponent(slug)}`,
    {
      cache: "no-store",
    },
  );

  if (response.status === 404) {
    return null;
  }

  if (!response.ok) {
    throw new Error(
      `Project request failed with status ${response.status}`,
    );
  }

  const project = (await response.json()) as Project;

  const imageResponse = await fetch(
    `${SERVER_API_BASE_URL}/public/projects/${project.id}/images`,
    {
      cache: "no-store",
    },
  );

  if (!imageResponse.ok) {
    throw new Error(
      `Project images request failed with status ${imageResponse.status}`,
    );
  }

  const images = (await imageResponse.json()) as ProjectImage[];

  return {
    ...project,
    images,
  };
}

export async function generateMetadata({
  params,
}: ProjectPageProps): Promise<Metadata> {
  const { slug } = await params;
  const project = await getProject(slug);

  if (!project) {
    return {
      title: "Project Not Found | Jirachis Adisu",
    };
  }

  return {
    title: `${project.title} | Jirachis Adisu`,
    description: project.summary,
    openGraph: {
      title: `${project.title} | Jirachis Adisu`,
      description: project.summary,
      type: "article",
    },
  };
}

export default async function ProjectDetailPage({
  params,
}: ProjectPageProps) {
  const { slug } = await params;
  const project = await getProject(slug);

  if (!project) {
    notFound();
  }

  return (
    <main className="page-shell">
      <section className="section-container">
        <div className="section-heading">
          <p className="eyebrow">PROJECT DETAILS</p>
          <h1>{project.title}</h1>
          <p>{project.summary}</p>
        </div>

        {project.images && project.images.length > 0 && (
          <section
            className="project-gallery"
            aria-label="Project screenshots"
          >
            {project.images.map((image) => (
              <div
                key={image.id}
                className="project-gallery-image"
                role="img"
                aria-label={image.altText || image.originalFilename}
                style={{
                  backgroundImage: `url("${BROWSER_API_BASE_URL}/public/project-images/${encodeURIComponent(image.id)}")`,
                }}
              />
            ))}
          </section>
        )}

        <article className="project-detail-content">
          <p>{project.description}</p>

          {project.technologies.length > 0 && (
            <div className="project-tags" aria-label="Technologies">
              {project.technologies.map((technology) => (
                <span key={technology}>{technology}</span>
              ))}
            </div>
          )}

          <div className="project-links">
            {project.sourceUrl && (
              <a
                href={project.sourceUrl}
                target="_blank"
                rel="noopener noreferrer"
              >
                View source code
              </a>
            )}

            {project.liveUrl && (
              <a
                href={project.liveUrl}
                target="_blank"
                rel="noopener noreferrer"
              >
                View live project
              </a>
            )}
          </div>
        </article>
      </section>
    </main>
  );
}
