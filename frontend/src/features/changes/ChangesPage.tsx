import { useQuery } from "@tanstack/react-query";
import { FormEvent, useState } from "react";
import { apiClient } from "../../services/api/client";
import { AnalysisSelector } from "../../components/common/AnalysisSelector";
import {
  getSelectedAnalysisId,
  getSelectedProjectId,
  setSelectedAnalysisId,
  setSelectedProjectId
} from "../../utils/selection";

interface CodeChange {
  id: string;
  filePath: string;
  changeType: string;
  addedLines: number;
  deletedLines: number;
  changedMethods: string;
  changedClasses: string;
}

export function ChangesPage() {
  const [projectId, setProjectId] = useState(getSelectedProjectId());
  const [analysisId, setAnalysisId] = useState(getSelectedAnalysisId());
  const changes = useQuery({
    queryKey: ["changes", analysisId],
    enabled: analysisId.length > 0,
    queryFn: async () =>
      (await apiClient.get<CodeChange[]>(`/analysis/${analysisId}/changes`)).data
  });

  function submit(event: FormEvent) {
    event.preventDefault();
  }

  return (
    <section className="page">
      <header className="page-header">
        <p className="eyebrow">Сравнение ревизий</p>
        <h1>Изменённый код</h1>
      </header>
      <AnalysisSelector
        projectId={projectId}
        analysisId={analysisId}
        onProjectChange={value => {
          setProjectId(value);
          setSelectedProjectId(value);
        }}
        onAnalysisChange={value => {
          setAnalysisId(value);
          setSelectedAnalysisId(value);
        }}
      />
      <div className="panel">
        {changes.isLoading && <p>Загружаем изменения...</p>}
        {changes.isError && <p>Не удалось загрузить изменения анализа.</p>}
        {!changes.isLoading && changes.data?.length === 0 && (
          <p className="empty">Для этого анализа изменённые файлы не найдены.</p>
        )}
        {changes.data?.map(change => (
          <article className="project-row" key={change.id}>
            <div>
              <strong>{change.filePath}</strong>
              <small>{change.changeType}</small>
            </div>
            <code>+{change.addedLines} / -{change.deletedLines}</code>
          </article>
        ))}
      </div>
    </section>
  );
}
