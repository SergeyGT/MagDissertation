import { useQuery } from "@tanstack/react-query";
import { apiClient } from "../../services/api/client";

export interface ProjectOption {
  id: string;
  name: string;
}

export interface AnalysisOption {
  id: string;
  projectId: string;
  baseRevision: string;
  targetRevision: string;
  status: string;
}

interface AnalysisSelectorProps {
  projectId: string;
  analysisId: string;
  onProjectChange: (projectId: string) => void;
  onAnalysisChange: (analysisId: string) => void;
}

export function AnalysisSelector({
  projectId,
  analysisId,
  onProjectChange,
  onAnalysisChange
}: AnalysisSelectorProps) {
  const projects = useQuery({
    queryKey: ["projects"],
    queryFn: async () =>
      (await apiClient.get<{ content: ProjectOption[] }>("/projects")).data.content
  });
  const analyses = useQuery({
    queryKey: ["analyses"],
    queryFn: async () =>
      (await apiClient.get<{ content: AnalysisOption[] }>("/analysis?size=100")).data.content
  });
  const filtered = (analyses.data ?? []).filter(
    analysis => !projectId || analysis.projectId === projectId
  );

  return (
    <div className="panel form analysis-form">
      <select
        aria-label="Проект"
        value={projectId}
        onChange={event => {
          onProjectChange(event.target.value);
          onAnalysisChange("");
        }}
      >
        <option value="">Выберите проект</option>
        {projects.data?.map(project => (
          <option value={project.id} key={project.id}>{project.name}</option>
        ))}
      </select>
      <select
        aria-label="Анализ"
        value={analysisId}
        onChange={event => onAnalysisChange(event.target.value)}
        disabled={!projectId}
      >
        <option value="">Выберите анализ</option>
        {filtered.map(analysis => (
          <option value={analysis.id} key={analysis.id}>
            {analysis.baseRevision} → {analysis.targetRevision} · {analysis.status}
          </option>
        ))}
      </select>
    </div>
  );
}
