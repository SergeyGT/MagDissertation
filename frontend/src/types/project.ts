export interface Project {
  id: string;
  name: string;
  description?: string;
  repositoryUrl?: string;
  defaultBranch: string;
  createdAt: string;
  updatedAt: string;
}
