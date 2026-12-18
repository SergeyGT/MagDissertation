import { useMutation, useQuery } from "@tanstack/react-query";
import { FormEvent, useState } from "react";
import { apiClient } from "../../services/api/client";
import { AnalysisSelector } from "../../components/common/AnalysisSelector";
import {
  getSelectedAnalysisId,
  getSelectedProjectId,
  setSelectedAnalysisId,
  setSelectedProjectId
} from "../../utils/selection";

interface Execution {
  id: string;
  status: string;
  buildTool: string;
  startedAt: string | null;
  finishedAt: string | null;
  exitCode: number | null;
  errorMessage: string | null;
}

export function ExecutionsPage() {
  const [projectId, setProjectId] = useState(getSelectedProjectId());
  const [analysisId, setAnalysisId] = useState(getSelectedAnalysisId());
  const [buildTool, setBuildTool] = useState("MAVEN");
  const [executionId, setExecutionId] = useState("");
  const start = useMutation({
    mutationFn: () =>
      apiClient.post<Execution>("/executions", {
        analysisId,
        buildTool,
        timeoutSeconds: 600
      }).then(response => {
        setExecutionId(response.data.id);
        return response.data;
      })
  });
  const status = useQuery({
    queryKey: ["execution", executionId],
    enabled: !!executionId,
    refetchInterval: query => query.state.data?.status === "RUNNING" ||
      query.state.data?.status === "QUEUED" ? 2000 : false,
    queryFn: async () =>
      (await apiClient.get<Execution>(`/executions/${executionId}`)).data
  });

  function submit(event: FormEvent) {
    event.preventDefault();
    start.mutate();
  }

  return (
    <section className="page">
      <header className="page-header">
        <p className="eyebrow">Безопасный запуск процесса</p>
        <h1>Выполнение тестов</h1>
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
      <form className="panel form" onSubmit={submit}>
        <select value={buildTool} onChange={event => setBuildTool(event.target.value)}>
          <option value="MAVEN">Maven</option>
          <option value="GRADLE">Gradle</option>
        </select>
        <button type="submit" disabled={start.isPending || !analysisId}>
          {start.isPending ? "Запуск..." : "Запустить"}
        </button>
      </form>
      <div className="panel">
        {!status.data && <p className="empty">Запуск ещё не выполнялся.</p>}
        {status.data && (
          <article className="rank-row">
            <span className="rank">{status.data.status}</span>
            <div>
              <strong>{status.data.buildTool}</strong>
              <small>Код завершения: {status.data.exitCode ?? "ожидание"}</small>
            </div>
            <code>{status.data.errorMessage || "Ошибок не зафиксировано"}</code>
          </article>
        )}
      </div>
    </section>
  );
}
