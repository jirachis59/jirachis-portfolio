
"use client";

import Image from "next/image";
import Link from "next/link";
import { motion } from "motion/react";
import { useEffect, useState } from "react";
import { useAppDispatch, useAppSelector } from "@/store/hooks";
import { setMobileMenuOpen } from "@/store/store";
import { api, BROWSER_API_BASE_URL } from "@/services/api";
import { contactSchema, type ContactSubmission } from "@/types/contact";
import type { PageResult, Project } from "@/types/project";
import type {
  Education,
  Experience,
  Profile,
  Skill,
} from "@/types/public-content";
import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import {
  ArrowRight,
  BriefcaseBusiness,
  Code2,
  Database,
  Download,
  Github,
  GraduationCap,
  Linkedin,
  Mail,
  Menu,
  Server,
  ShieldCheck,
  X,
  Layers3,
  MapPin,
  Send,
  ExternalLink,
} from "lucide-react";

const email = "jirachisadisu@gmail.com";
const github = "https://github.com/jirachis59";
const linkedin = "https://www.linkedin.com/in/jirachis/";

const navigation = ["About", "Skills", "Projects", "Education", "Contact"];

const skillGroups = [
  {
    title: "Frontend Development",
    icon: Code2,
    skills: [
      "React",
      "Next.js",
      "TypeScript",
      "JavaScript",
      "HTML5",
      "CSS3",
      "Redux Toolkit",
    ],
  },
  {
    title: "Backend Development",
    icon: Server,
    skills: [
      "Java",
      "Spring Boot",
      "Spring Security",
      "REST APIs",
      "JWT Authentication",
      "Maven",
    ],
  },
  {
    title: "Database Engineering",
    icon: Database,
    skills: [
      "PostgreSQL",
      "SQL",
      "Flyway",
      "Relational Database Design",
    ],
  },
  {
    title: "DevOps & Development Tools",
    icon: Layers3,
    skills: [
      "Git",
      "GitHub",
      "Docker",
      "Docker Compose",
      "Postman",
      "API Testing",
    ],
  },
  {
    title: "Software Engineering Practices",
    icon: ShieldCheck,
    skills: [
      "REST API Design",
      "Authentication & Authorization",
      "Input Validation",
      "Automated Testing",
      "Version Control",
      "Database Relationships",
    ],
  },
];

const principles = [
  {
    icon: Code2,
    title: "Maintainable Engineering",
    description:
      "I value readable code, clear structure, and solutions that are practical to maintain.",
  },
  {
    icon: ShieldCheck,
    title: "Reliable Solutions",
    description:
      "I consider validation, security, and dependable application behavior when building software.",
  },
  {
    icon: BriefcaseBusiness,
    title: "Collaborative Mindset",
    description:
      "I enjoy working with others, learning from feedback, and contributing to shared goals.",
  },
];

const projects = [
  {
    name: "FacilityBook",
    category: "Enterprise Facility & Resource Reservation System",
    description:
      "A platform for discovering facilities, submitting reservation requests, managing approvals, and coordinating maintenance operations.",
    image: "/facilitybook-dashboard.webp",
    alt: "FacilityBook application dashboard",
    tone: "blue",
    tags: [
      "React",
      "TypeScript",
      "Java",
      "Spring Boot",
      "PostgreSQL",
      "Docker",
    ],
    links: [
      {
        label: "Frontend",
        href: "https://github.com/jirachis59/facilitybook-frontend",
      },
      {
        label: "Backend",
        href: "https://github.com/jirachis59/facilitybook-backend",
      },
      {
        label: "Database",
        href: "https://github.com/jirachis59/facilitybook-database",
      },
    ],
  },
  {
    name: "IT Asset Tracker",
    category: "IT Asset Management Application",
    description:
      "A web application for tracking organizational assets, locations, categories, and inventory from a centralized dashboard.",
    image: "/it-asset-tracker-dashboard.webp",
    alt: "IT Asset Tracker application dashboard",
    tone: "violet",
    tags: [
      "React",
      "Java",
      "Spring Boot",
      "PostgreSQL",
      "Docker",
    ],
    links: [
      {
        label: "GitHub",
        href: "https://github.com/jirachis59/it-asset-tracker",
      },
    ],
  },
];

export default function Home() {
  const dispatch = useAppDispatch();
  const menuOpen = useAppSelector(
    (state) => state.ui.mobileMenuOpen,
  );

  const closeMenu = () => dispatch(setMobileMenuOpen(false));

  const [profile, setProfile] = useState<Profile | null>(null);
  const [liveProjects, setLiveProjects] = useState<Project[] | null>(null);
  const [liveSkills, setLiveSkills] = useState<Skill[] | null>(null);
  const [liveEducation, setLiveEducation] = useState<Education[] | null>(
    null,
  );
  const [liveExperience, setLiveExperience] = useState<Experience[] | null>(
    null,
  );
  const [theme, setTheme] = useState<"light" | "dark">("light");
  const [projectSearch, setProjectSearch] = useState("");
  const [projectCategory, setProjectCategory] = useState("");
  const [projectTechnology, setProjectTechnology] = useState("");
  const [contentUnavailable, setContentUnavailable] = useState(false);
  const [contactMessage, setContactMessage] = useState("");
  const [contactError, setContactError] = useState("");

  const {
    register: registerContact,
    handleSubmit: handleContactSubmit,
    reset: resetContact,
    formState: {
      errors: contactErrors,
      isSubmitting: contactSubmitting,
    },
  } = useForm<ContactSubmission>({
    resolver: zodResolver(contactSchema),
    defaultValues: {
      senderName: "",
      senderEmail: "",
      subject: "",
      message: "",
    },
  });

  useEffect(() => {
    let active = true;

    void Promise.allSettled([
      api.get<Profile>("/public/profile"),
      api.get<PageResult<Project>>("/public/projects", {
        params: { page: 0, size: 100 },
      }),
      api.get<Skill[]>("/public/skills"),
      api.get<Education[]>("/public/education"),
      api.get<Experience[]>("/public/experience"),
      api.get<{ key: string; value: string | null }[]>(
        "/public/settings",
      ),
    ]).then(
      ([
        profileResult,
        projectsResult,
        skillsResult,
        educationResult,
        experienceResult,
        settingsResult,
      ]) => {
        if (!active) return;

        if (profileResult.status === "fulfilled") {
          setProfile(profileResult.value.data);
        }

        if (projectsResult.status === "fulfilled") {
          setLiveProjects(projectsResult.value.data.content);
        }

        if (skillsResult.status === "fulfilled") {
          setLiveSkills(skillsResult.value.data);
        }

        if (educationResult.status === "fulfilled") {
          setLiveEducation(educationResult.value.data);
        }

        if (experienceResult.status === "fulfilled") {
          setLiveExperience(experienceResult.value.data);
        }

        if (settingsResult.status === "fulfilled") {
          setTheme(
            settingsResult.value.data.find(
              (setting) => setting.key === "public.theme",
            )?.value === "dark"
              ? "dark"
              : "light",
          );
        }

        setContentUnavailable(
          [
            profileResult,
            projectsResult,
            skillsResult,
            educationResult,
            experienceResult,
          ].some((result) => result.status === "rejected"),
        );
      },
    );

    return () => {
      active = false;
    };
  }, []);

  const displayName = profile?.fullName || "Jirachis Adisu";
  const nameParts = displayName.trim().split(/\s+/);

  const firstName =
    nameParts.length > 1
      ? nameParts.slice(0, -1).join(" ")
      : displayName;

  const lastName =
    nameParts.length > 1
      ? nameParts[nameParts.length - 1]
      : "";

  const emailAddress = profile?.email || email;
  const githubUrl = profile?.githubUrl || github;
  const linkedinUrl = profile?.linkedinUrl || linkedin;

  const cvHref = profile?.cvFileId
    ? `${BROWSER_API_BASE_URL}/public/cv`
    : `mailto:${emailAddress}?subject=CV%20request`;

  const skillCards = liveSkills?.length
    ? Array.from(
        new Map(
          liveSkills.map((skill) => [
            skill.category || "Other",
            skill.category || "Other",
          ]),
        ).values(),
      ).map((category) => ({
        title: category,
        icon: Code2,
        skills: liveSkills
          .filter(
            (skill) => (skill.category || "Other") === category,
          )
          .map((skill) => skill.name),
      }))
    : skillGroups;

  const projectImages: Record<
    string,
    { image: string; alt: string; tone: string }
  > = {
    facilitybook: {
      image: "/facilitybook-dashboard.webp",
      alt: "FacilityBook application dashboard",
      tone: "blue",
    },
    "it asset tracker": {
      image: "/it-asset-tracker-dashboard.webp",
      alt: "IT Asset Tracker application dashboard",
      tone: "violet",
    },
  };

  const projectCategories = [
    ...new Set(
      (liveProjects ?? [])
        .map((project) => project.categoryName)
        .filter((category): category is string => Boolean(category)),
    ),
  ].sort((first, second) => first.localeCompare(second));

  const projectTechnologies = [
    ...new Set(
      (liveProjects ?? []).flatMap(
        (project) => project.skills ?? [],
      ),
    ),
  ].sort((first, second) => first.localeCompare(second));

  const filteredLiveProjects = (liveProjects ?? []).filter(
    (project) => {
      const term = projectSearch.trim().toLocaleLowerCase();

      const matchesText =
        !term ||
        [
          project.title,
          project.summary ?? "",
          project.description ?? "",
          project.categoryName ?? "",
          ...(project.skills ?? []),
        ].some((value) => value.toLocaleLowerCase().includes(term));

      const matchesCategory =
        !projectCategory ||
        project.categoryName === projectCategory;

      const matchesTechnology =
        !projectTechnology ||
        (project.skills ?? []).includes(projectTechnology);

      return (
        matchesText &&
        matchesCategory &&
        matchesTechnology
      );
    },
  );

  const displayProjects =
    liveProjects !== null
      ? filteredLiveProjects.map((project, index) => {
          const knownImage =
            projectImages[project.title.toLowerCase()];

          return {
            href: `/projects/${project.slug}`,
            name: project.title,
            category: project.categoryName || "Software Project",
            description:
              project.summary || project.description || "",
            image: knownImage?.image || "/jirachis-adisu.webp",
            alt: knownImage?.alt || `${project.title} project`,
            tone:
              knownImage?.tone ||
              (index % 2 === 0 ? "blue" : "violet"),
            tags: project.skills || [],
            links: [
              ...(project.liveUrl
                ? [
                    {
                      label: "Live demo",
                      href: project.liveUrl,
                    },
                  ]
                : []),
              ...(project.repositoryUrl
                ? [
                    {
                      label: "GitHub",
                      href: project.repositoryUrl,
                    },
                  ]
                : []),
            ],
          };
        })
      : projects;

  const submitContact = async (values: ContactSubmission) => {
    setContactError("");
    setContactMessage("");

    try {
      await api.get("/auth/csrf");
      await api.post("/public/contact", values);

      setContactMessage(
        "Thanks for reaching out. Your message has been received.",
      );

      resetContact();
    } catch (error) {
      setContactError(
        error instanceof Error
          ? error.message
          : "Your message could not be sent. Please try again.",
      );
    }
  };

  return (
    <main
      className="portfolio-shell"
      id="home"
      data-theme={theme}
    >
      <header className="header">
        <a
          className="wordmark"
          href="#home"
          aria-label="Jirachis Adisu home"
        >
          <span>JA</span>
          <b>Jirachis Adisu</b>
        </a>

        <nav className="desktop-nav" aria-label="Main navigation">
          <a className="nav-home" href="#home">
            Home
          </a>

          {navigation.map((item) => (
            <a
              key={item}
              href={`#${item.toLowerCase()}`}
            >
              {item}
            </a>
          ))}
        </nav>

        <div className="header-actions">
          <button
            className="theme-toggle"
            type="button"
            aria-pressed={theme === "dark"}
            onClick={() =>
              setTheme((current) =>
                current === "dark" ? "light" : "dark",
              )
            }
          >
            {theme === "dark" ? "Light theme" : "Dark theme"}
          </button>

          <a
            className="button button-primary button-small"
            href={cvHref}
          >
            Request CV <Download size={15} />
          </a>

          <button
            className="menu-toggle"
            type="button"
            onClick={() =>
              dispatch(setMobileMenuOpen(!menuOpen))
            }
            aria-label={
              menuOpen ? "Close navigation" : "Open navigation"
            }
            aria-expanded={menuOpen}
          >
            {menuOpen ? <X /> : <Menu />}
          </button>
        </div>

        {menuOpen && (
          <nav
            className="mobile-nav"
            aria-label="Mobile navigation"
          >
            <a href="#home" onClick={closeMenu}>
              Home
            </a>

            {navigation.map((item) => (
              <a
                key={item}
                href={`#${item.toLowerCase()}`}
                onClick={closeMenu}
              >
                {item}
              </a>
            ))}

            <a
              href={`mailto:${emailAddress}`}
              onClick={closeMenu}
            >
              Email me
            </a>
          </nav>
        )}
      </header>

      {contentUnavailable && (
        <p className="content-notice" role="status">
          Some live portfolio content is temporarily unavailable;
          saved portfolio content is shown where available.
        </p>
      )}

      <section className="hero">
        <div className="hero-backdrop" aria-hidden="true">
          <span />
          <span />
          <span />
        </div>

        <div className="hero-inner page-width">
          <motion.div
            className="hero-copy"
            initial={{ opacity: 0, y: 18 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.55 }}
          >
            <div className="availability">
              <span />
              Available for new opportunities
            </div>

            <p className="hero-pretitle">HELLO, I&apos;M</p>

            <h1>
              {firstName} {lastName && <span>{lastName}</span>}
            </h1>

            <h2>
              {profile?.headline ||
                "Full-Stack Software Developer"}
            </h2>

            <p className="hero-description">
              {profile?.summary ||
                "I build modern, scalable and user-friendly web applications using Java, Spring Boot, React, and modern technologies."}
            </p>

            <div className="hero-buttons">
              <a
                className="button button-primary"
                href="#contact"
              >
                <Send size={16} />
                Contact Me
                <ArrowRight size={16} />
              </a>

              <a
                className="button button-secondary"
                href={cvHref}
              >
                <Download size={17} />
                Request CV
              </a>
            </div>

            <div className="hero-socials">
              <a
                href={githubUrl}
                target="_blank"
                rel="noreferrer"
                aria-label="GitHub"
              >
                <Github />
              </a>

              <a
                href={linkedinUrl}
                target="_blank"
                rel="noreferrer"
                aria-label="LinkedIn"
              >
                <Linkedin />
              </a>

              <a
                href={`mailto:${emailAddress}`}
                aria-label="Email"
              >
                <Mail />
              </a>

              <span className="social-divider" />

              <span className="location-label">
                <MapPin size={14} />
                {profile?.location || "Ethiopia"}
              </span>
            </div>
          </motion.div>

          <motion.div
            className="hero-portrait"
            initial={{ opacity: 0, scale: 0.97 }}
            animate={{ opacity: 1, scale: 1 }}
            transition={{ duration: 0.7, delay: 0.1 }}
          >
            <span className="portrait-shape shape-one" />
            <span className="portrait-shape shape-two" />

            <div className="portrait-image">
              {profile?.profileImageUrl ? (
                // eslint-disable-next-line @next/next/no-img-element
                <img
                  src={`${BROWSER_API_BASE_URL}${profile.profileImageUrl}`}
                  alt={`Portrait of ${displayName}`}
                  loading="eager"
                />
              ) : (
                <Image
                  src="/jirachis-adisu.webp"
                  alt="Portrait of Jirachis Adisu"
                  fill
                  priority
                  sizes="(max-width: 720px) 72vw, 390px"
                  style={{
                    objectFit: "cover",
                    objectPosition: "center 25%",
                  }}
                />
              )}
            </div>

            <div className="portrait-note">
              <span className="note-mark">✳</span>
              Build
              <br />
              Innovate
              <br />
              Grow
            </div>

            <div className="portrait-caption">
              JIRACHIS ADISU <span>· DEVELOPER</span>
            </div>
          </motion.div>
        </div>

        <div className="scroll-cue">
          <span>SCROLL TO EXPLORE</span>
          <ArrowRight size={13} />
        </div>
      </section>

      <section
        className="intro-band page-width"
        aria-label="Professional overview"
      >
        <div>
          <span className="intro-number">01</span>
          <b>Full-Stack Development</b>
          <small>Frontend and backend applications</small>
        </div>

        <div>
          <span className="intro-number">02</span>
          <b>Modern Technologies</b>
          <small>Java · Spring Boot · React</small>
        </div>

        <div>
          <span className="intro-number">03</span>
          <b>Practical Projects</b>
          <small>Building solutions for real needs</small>
        </div>
      </section>

      <section className="section page-width" id="about">
        <div className="section-heading">
          <div>
            <p className="section-label">01 / ABOUT ME</p>
            <h2>
              Passionate about building
              <br />
              <span>useful software.</span>
            </h2>
          </div>

          <p>
            I enjoy turning complex requirements into simple,
            reliable, and useful software solutions.
          </p>
        </div>

        <div className="about-layout">
          <div className="about-copy">
            <p>
              I&apos;m <strong>Jirachis Adisu</strong>, a Computer
              Science and Engineering student focused on full-stack
              software development. I enjoy learning how complete
              applications work—from user interfaces and APIs to
              databases and deployment.
            </p>

            <p>
              My project experience includes React, Next.js,
              TypeScript, Java, Spring Boot, PostgreSQL, REST APIs,
              and secure backend development. I aim to write clean,
              maintainable code and continuously improve my
              engineering skills.
            </p>

            <a
              className="inline-link"
              href={linkedinUrl}
              target="_blank"
              rel="noreferrer"
            >
              Connect on LinkedIn <ArrowRight size={15} />
            </a>
          </div>

          <div className="principle-list">
            {principles.map((item) => {
              const Icon = item.icon;

              return (
                <div className="principle" key={item.title}>
                  <span className="principle-icon">
                    <Icon size={19} />
                  </span>

                  <div>
                    <h3>{item.title}</h3>
                    <p>{item.description}</p>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      <section className="skills-section" id="skills">
        <div className="section page-width">
          <div className="section-heading">
            <div>
              <p className="section-label">
                02 / TECHNICAL SKILLS
              </p>
              <h2>
                Tools I use to
                <br />
                <span>build solutions.</span>
              </h2>
            </div>

            <p>
              A growing toolkit across frontend development,
              backend engineering, databases, and software delivery.
            </p>
          </div>

          <div className="skill-grid">
            {skillCards.map((group) => {
              const Icon = group.icon;

              return (
                <article
                  className="skill-card"
                  key={group.title}
                >
                  <div className="skill-card-head">
                    <span>
                      <Icon size={18} />
                    </span>
                    <h3>{group.title}</h3>
                  </div>

                  <div className="skill-pills">
                    {group.skills.map((skill) => (
                      <span key={skill}>{skill}</span>
                    ))}
                  </div>
                </article>
              );
            })}
          </div>
        </div>
      </section>

      <section className="section page-width" id="projects">
        <div className="section-heading">
          <div>
            <p className="section-label">03 / SELECTED WORK</p>
            <h2>
              Projects built to
              <br />
              <span>solve real problems.</span>
            </h2>
          </div>

          <p>
            Selected projects that demonstrate my experience
            building full-stack applications and working across
            application layers.
          </p>
        </div>

        {liveProjects !== null && (
          <div
            className="project-filters"
            role="search"
            aria-label="Filter published projects"
          >
            <label>
              <span>Search projects</span>
              <input
                type="search"
                value={projectSearch}
                onChange={(event) =>
                  setProjectSearch(event.target.value)
                }
                placeholder="Search title, description, or technology"
              />
            </label>

            <label>
              <span>Category</span>
              <select
                value={projectCategory}
                onChange={(event) =>
                  setProjectCategory(event.target.value)
                }
              >
                <option value="">All categories</option>
                {projectCategories.map((category) => (
                  <option key={category} value={category}>
                    {category}
                  </option>
                ))}
              </select>
            </label>

            <label>
              <span>Technology</span>
              <select
                value={projectTechnology}
                onChange={(event) =>
                  setProjectTechnology(event.target.value)
                }
              >
                <option value="">All technologies</option>
                {projectTechnologies.map((technology) => (
                  <option key={technology} value={technology}>
                    {technology}
                  </option>
                ))}
              </select>
            </label>
          </div>
        )}

        <div className="project-grid">
          {displayProjects.map((project, index) => (
            <article
              className={`project-card ${project.tone}`}
              key={project.name}
            >
              <div className="project-art project-screenshot">
                <span className="project-index">
                  PROJECT / 0{index + 1}
                </span>

                <div className="project-image-frame">
                  <Image
                    src={project.image}
                    alt={project.alt}
                    fill
                    sizes="(max-width: 720px) 90vw, 540px"
                    style={{ objectFit: "contain" }}
                  />
                </div>
              </div>

              <div className="project-details">
                <p className="project-category">
                  {project.category}
                </p>

                <h3>
                  {"href" in project && project.href ? (
                    <Link href={project.href}>
                      {project.name}
                    </Link>
                  ) : (
                    project.name
                  )}
                </h3>

                <p className="project-description">
                  {project.description}
                </p>

                <div className="project-tags">
                  {project.tags.map((tag) => (
                    <span key={tag}>{tag}</span>
                  ))}
                </div>

                <div className="project-repos">
                  {project.links.map((link) => (
                    <a
                      href={link.href}
                      key={link.label}
                      target="_blank"
                      rel="noreferrer"
                    >
                      <Github size={14} />
                      {link.label}
                      <ExternalLink size={11} />
                    </a>
                  ))}
                </div>
              </div>
            </article>
          ))}
        </div>

        {liveProjects !== null &&
          displayProjects.length === 0 && (
            <p className="project-empty-state" role="status">
              No published projects match those filters.
            </p>
          )}
      </section>

      {liveExperience?.length ? (
        <section
          className="education-section"
          aria-label="Professional experience"
        >
          <div className="education-inner page-width experience-inner">
            <div>
              <p className="section-label">04 / EXPERIENCE</p>
              <h2>
                Experience that
                <br />
                <span>keeps me growing.</span>
              </h2>
            </div>

            <div className="experience-list">
              {liveExperience.map((entry) => (
                <article
                  className="education-card"
                  key={entry.id}
                >
                  <span className="education-icon">
                    <BriefcaseBusiness size={22} />
                  </span>

                  <div>
                    <p className="education-type">
                      {entry.employmentType ||
                        "PROFESSIONAL EXPERIENCE"}
                    </p>

                    <h3>{entry.position}</h3>

                    <p className="education-school">
                      {entry.organization}
                      {entry.location
                        ? ` · ${entry.location}`
                        : ""}
                    </p>

                    <p className="education-school">
                      {entry.startDate || ""}
                      {entry.currentPosition
                        ? " – Present"
                        : entry.endDate
                          ? ` – ${entry.endDate}`
                          : ""}
                    </p>

                    {entry.description && (
                      <p className="education-school">
                        {entry.description}
                      </p>
                    )}
                  </div>
                </article>
              ))}
            </div>
          </div>
        </section>
      ) : null}

      <section className="education-section" id="education">
        <div className="education-inner page-width">
          <div>
            <p className="section-label">04 / EDUCATION</p>
            <h2>
              Learning today.
              <br />
              <span>Building tomorrow.</span>
            </h2>
          </div>

          {liveEducation?.length ? (
            liveEducation.map((entry) => (
              <article
                className="education-card"
                key={entry.id}
              >
                <span className="education-icon">
                  <GraduationCap size={25} />
                </span>

                <div>
                  <p className="education-type">
                    {entry.degree || "EDUCATION"}
                  </p>

                  <h3>
                    {entry.fieldOfStudy || entry.degree}
                  </h3>

                  <p className="education-school">
                    {entry.institution}
                  </p>

                  <p className="education-school">
                    {entry.startDate || ""}
                    {entry.endDate
                      ? ` – ${entry.endDate}`
                      : " – Present"}
                  </p>

                  {entry.description && (
                    <p className="education-school">
                      {entry.description}
                    </p>
                  )}
                </div>

                <span className="education-mark">
                  {entry.endDate?.slice(0, 4) || ""}
                </span>
              </article>
            ))
          ) : (
            <article className="education-card">
              <span className="education-icon">
                <GraduationCap size={25} />
              </span>

              <div>
                <p className="education-type">
                  UNDERGRADUATE STUDIES
                </p>

                <h3>Computer Science and Engineering</h3>

                <p className="education-school">
                  Ethiopian Defence University · College of Engineering
                </p>

                <p className="education-school">
                  Expected Graduation: 2027
                </p>
              </div>

              <span className="education-mark">2027</span>
            </article>
          )}
        </div>
      </section>

      <section className="contact-section" id="contact">
        <div className="contact-inner page-width">
          <div>
            <p className="section-label">05 / GET IN TOUCH</p>
            <h2>
              Have a project or
              <br />
              <span>opportunity in mind?</span>
            </h2>

            <p>
              I&apos;m open to connecting about software development
              opportunities, collaborations, and interesting projects.
            </p>
          </div>

          <div className="contact-panel">
            <p className="contact-overline">
              LET&apos;S START A CONVERSATION
            </p>

            <a
              className="contact-email"
              href={`mailto:${emailAddress}`}
            >
              <Mail size={18} />
              {emailAddress}
            </a>

            <div className="contact-links">
              <a
                href={githubUrl}
                target="_blank"
                rel="noreferrer"
              >
                <Github size={15} />
                GitHub
              </a>

              <a
                href={linkedinUrl}
                target="_blank"
                rel="noreferrer"
              >
                <Linkedin size={15} />
                LinkedIn
              </a>
            </div>

            <form
              className="contact-form"
              onSubmit={handleContactSubmit(submitContact)}
              noValidate
            >
              <label htmlFor="contact-name">Your name</label>
              <input
                id="contact-name"
                autoComplete="name"
                {...registerContact("senderName")}
              />

              {contactErrors.senderName && (
                <small className="contact-error">
                  {contactErrors.senderName.message}
                </small>
              )}

              <label htmlFor="contact-email">
                Email address
              </label>
              <input
                id="contact-email"
                type="email"
                autoComplete="email"
                {...registerContact("senderEmail")}
              />

              {contactErrors.senderEmail && (
                <small className="contact-error">
                  {contactErrors.senderEmail.message}
                </small>
              )}

              <label htmlFor="contact-subject">
                Subject <span>(optional)</span>
              </label>
              <input
                id="contact-subject"
                {...registerContact("subject")}
              />

              <label htmlFor="contact-message">Message</label>
              <textarea
                id="contact-message"
                rows={4}
                {...registerContact("message")}
              />

              {contactErrors.message && (
                <small className="contact-error">
                  {contactErrors.message.message}
                </small>
              )}

              {contactError && (
                <p className="contact-error" role="alert">
                  {contactError}
                </p>
              )}

              {contactMessage && (
                <p className="contact-success" role="status">
                  {contactMessage}
                </p>
              )}

              <button
                className="button button-primary contact-button"
                type="submit"
                disabled={contactSubmitting}
              >
                <Send size={15} />
                {contactSubmitting
                  ? "Sending..."
                  : "Send message"}
                <ArrowRight size={15} />
              </button>
            </form>
          </div>
        </div>
      </section>

      <footer className="footer">
        <div className="footer-inner page-width">
          <a className="footer-brand" href="#home">
            <b>JA</b>
            <span>Jirachis Adisu</span>
          </a>

          <div className="footer-socials">
            <a
              href={githubUrl}
              target="_blank"
              rel="noreferrer"
              aria-label="GitHub"
            >
              <Github size={15} />
            </a>

            <a
              href={linkedinUrl}
              target="_blank"
              rel="noreferrer"
              aria-label="LinkedIn"
            >
              <Linkedin size={15} />
            </a>

            <a
              href={`mailto:${emailAddress}`}
              aria-label="Email"
            >
              <Mail size={15} />
            </a>
          </div>

          <p>
            © {new Date().getFullYear()} Jirachis Adisu. All rights reserved.
          </p>

          <small>Designed & built with care.</small>
        </div>
      </footer>
    </main>
  );
}
