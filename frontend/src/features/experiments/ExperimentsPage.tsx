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

interface Experiment {
  id: string;
  name: string;
  status: string;
  createdAt: string;
  finishedAt: string | null;
}

interface ExperimentResult {
  id: string;
  strategy: string;
  apfd: number | null;
  precision: number | null;
  recall: number | null;
  timeToFirstFailureMs: number | null;
  totalExecutionMs: number | null;
  analysisMs: number | null;
}

interface ExecutionOption {
  id: string;
  analysisId: string;
  status: string;
  buildTool: string;
}

export function ExperimentsPage() {
  const [projectId, setProjectId] = useState(getSelectedProjectId());
  const [analysisId, setAnalysisId] = useState(getSelectedAnalysisId());
  const [executionId, setExecutionId] = useState("");
  const [name, setName] = useState("");
  const [selectedExperiment, setSelectedExperiment] = useState("");
  const experiments = useQuery({
    queryKey: ["experiments"],
    queryFn: async () => (await apiClient.get<Experiment[]>("/experiments")).data
  });
  const executions = useQuery({
    queryKey: ["executions"],
    queryFn: async () => (await apiClient.get<ExecutionOption[]>("/executions")).data
  });
  const createExperiment = useMutation({
    mutationFn: () => apiClient.post<Experiment>("/experiments", {
      name,
      analysisId,
      executionId: executionId || undefined
    }).then(response => response.data),
    onSuccess: experiment => {
      setSelectedExperiment(experiment.id);
      void experiments.refetch();
    }
  });
  const results = useQuery({
    queryKey: ["experiment-results", selectedExperiment],
    enabled: !!selectedExperiment,
    queryFn: async () =>
      (await apiClient.get<ExperimentResult[]>(`/experiments/${selectedExperiment}/results`)).data
  });

  function submit(event: FormEvent) {
    event.preventDefault();
    createExperiment.mutate();
  }

  return (
    <section className="page">
      <header className="page-header">
        <p className="eyebrow">Сравнение по реальным измерениям</p>
        <h1>Эксперименты</h1>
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
        <input placeholder="Название эксперимента" value={name} onChange={event => setName(event.target.value)} required />
        <select
          aria-label="Запуск тестов"
          value={executionId}
          onChange={event => setExecutionId(event.target.value)}
        >
          <option value="">Запуск не выбран</option>
          {(executions.data ?? [])
            .filter(execution => execution.analysisId === analysisId)
            .map(execution => (
              <option value={execution.id} key={execution.id}>
                {execution.buildTool} · {execution.status}
              </option>
            ))}
        </select>
        <button type="submit" disabled={createExperiment.isPending || !analysisId}>Создать</button>
      </form>
      <div className="panel">
        <select
          aria-label="Эксперимент"
          value={selectedExperiment}
          onChange={event => setSelectedExperiment(event.target.value)}
        >
          <option value="">Выберите эксперимент</option>
          {experiments.data?.map(experiment => (
            <option value={experiment.id} key={experiment.id}>{experiment.name}</option>
          ))}
        </select>
        {results.data?.map(result => (
          <article className="rank-row" key={result.id}>
            <span className="rank">{result.strategy}</span>
            <div>
              <strong>APFD {result.apfd?.toFixed(3) ?? "—"}</strong>
              <small>Precision {result.precision?.toFixed(3) ?? "—"} · Recall {result.recall?.toFixed(3) ?? "—"}</small>
            </div>
            <code>
              Первый сбой: {result.timeToFirstFailureMs ?? "—"} мс ·
              выполнение: {result.totalExecutionMs ?? "—"} мс
            </code>
          </article>
        ))}
        {results.data?.length === 0 && <p className="empty">Для эксперимента ещё нет результатов.</p>}
      </div>
    </section>
  );
}
