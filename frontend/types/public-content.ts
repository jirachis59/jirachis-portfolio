export interface Profile {
  fullName: string;
  headline: string | null;
  summary: string | null;
  email: string | null;
  phone: string | null;
  location: string | null;
  githubUrl: string | null;
  linkedinUrl: string | null;
  cvFileId: string | null;
  profileImageUrl: string | null;
}

export interface Skill {
  id: string;
  name: string;
  category: string | null;
  proficiency: string | null;
  sortOrder: number;
}

export interface Education {
  id: string;
  institution: string;
  degree: string;
  fieldOfStudy: string | null;
  startDate: string | null;
  endDate: string | null;
  description: string | null;
}

export interface Experience {
  id: string;
  organization: string;
  position: string;
  location: string | null;
  employmentType: string | null;
  startDate: string | null;
  endDate: string | null;
  currentPosition: boolean;
  description: string | null;
}
