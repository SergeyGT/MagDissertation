import { useMutation, useQuery } from "@tanstack/react-query";
import { FormEvent, useEffect, useState } from "react";
import { apiClient } from "../../services/api/client";
import {
  getSelectedAnalysisId,
  getSelectedProjectId,
  setSelectedAnalysisId,
  setSelectedProjectId
} from "../../utils/selection";

interface Project {
  id: string;
  name: string;
  repositoryUrl?: string;
  defaultBranch: string;
}

interface Analysis {
  id: string;
  projectId: string;
  baseRevision: string;
  targetRevision: string;
  status: string;
  errorMessage?: string;
  createdAt: string;
}

interface TestCase {
  id: string;
  className: string;
  methodName: string;
  coverageRatio: number | null;
  coverageAvailable: boolean;
  failureHistoryRatio: number;
}

interface CoverageJob {
  id: string;
  status: string;
  totalTests: number;
  completedTests: number;
  errorMessage: string | null;
}

export function RepositoryAnalysisPage() {
  const [projectId, setProjectId] = useState(getSelectedProjectId());
  const [baseRevision, setBaseRevision] = useState("HEAD~1");
  const [targetRevision, setTargetRevision] = useState("HEAD");
  const [analysisId, setAnalysisId] = useState(getSelectedAnalysisId());
  const [coverageJobId, setCoverageJobId] = useState("");

  const projects = useQuery({
    queryKey: ["projects"],
    queryFn: async () =>
      (await apiClient.get<{ content: Project[] }>("/projects")).data.content
  });

  const startAnalysis = useMutation({
    mutationFn: async () =>
      (await apiClient.post<Analysis>("/analysis", {
        projectId,
        baseRevision,
        targetRevision
      })).data,
    onSuccess: analysis => {
      setAnalysisId(analysis.id);
      setSelectedAnalysisId(analysis.id);
      setSelectedProjectId(projectId);
    }
  });

  const analysis = useQuery({
    queryKey: ["analysis", analysisId],
    enabled: !!analysisId,
    refetchInterval: query =>
      ["QUEUED", "RUNNING"].includes(query.state.data?.status ?? "")
        ? 2000
        : false,
    queryFn: async () =>
      (await apiClient.get<Analysis>(`/analysis/${analysisId}`)).data
  });

  const changes = useQuery({
    queryKey: ["changes", analysisId],
    enabled: !!analysisId && analysis.data?.status === "COMPLETED",
    queryFn: async () =>
      (await apiClient.get<Array<{
        id: string;
        filePath: string;
        changeType: string;
        addedLines: number;
        deletedLines: number;
        changedMethods: string;
        changedClasses: string;
      }>>(`/analysis/${analysisId}/changes`)).data
  });

  const tests = useQuery({
    queryKey: ["tests", analysisId],
    enabled: !!analysisId && analysis.data?.status === "COMPLETED",
    queryFn: async () =>
      (await apiClient.get<TestCase[]>(`/analysis/${analysisId}/tests`)).data
  });

  const discoverTests = useMutation({
    mutationFn: async () =>
      (await apiClient.post<TestCase[]>(`/analysis/${analysisId}/tests/discover`)).data,
    onSuccess: () => void tests.refetch()
  });

  const startCoverage = useMutation({
    mutationFn: async () =>
      (await apiClient.post<CoverageJob>(`/analysis/${analysisId}/tests/coverage`)).data,
    onSuccess: job => setCoverageJobId(job.id)
  });
  const coverageJob = useQuery({
    queryKey: ["coverage-job", analysisId],
    enabled: !!coverageJobId,
    refetchInterval: query =>
      ["QUEUED", "RUNNING"].includes(query.state.data?.status ?? "")
        ? 2000
        : false,
    queryFn: async () =>
      (await apiClient.get<CoverageJob>(`/analysis/${analysisId}/tests/coverage`)).data,
    refetchOnWindowFocus: true
  });
  useEffect(() => {
    if (coverageJob.data?.status === "COMPLETED" ||
        coverageJob.data?.status === "COMPLETED_WITH_WARNINGS") {
      void tests.refetch();
    }
  }, [coverageJob.data?.status, tests.refetch]);

  const analyses = useQuery({
    queryKey: ["analyses"],
    queryFn: async () =>
      (await apiClient.get<{ content: Analysis[] }>("/analysis?size=100")).data.content
  });
  const projectAnalyses = (analyses.data ?? []).filter(
    item => item.projectId === projectId
  );

  const buildGraph = useMutation({
    mutationFn: async () =>
      (await apiClient.post(`/analysis/${analysisId}/dependencies/build`)).data
  });

  function submit(event: FormEvent) {
    event.preventDefault();
    startAnalysis.mutate();
  }

  return (
    <section className="page">
      <header className="page-header">
        <p className="eyebrow">Анализ Git-коммитов</p>
        <h1>Анализ репозитория</h1>
      </header>

      <form className="panel form analysis-form" onSubmit={submit}>
        <select
          value={projectId}
          onChange={event => {
            setProjectId(event.target.value);
            setSelectedProjectId(event.target.value);
            setAnalysisId("");
            setSelectedAnalysisId("");
          }}
          required
        >
          <option value="">Выберите проект</option>
          {projects.data?.map(project => (
            <option value={project.id} key={project.id}>
              {project.name}
            </option>
          ))}
        </select>
        {projectAnalyses.length > 0 && (
          <select
            aria-label="Предыдущий анализ"
            value={analysisId}
            onChange={event => {
              setAnalysisId(event.target.value);
              setSelectedAnalysisId(event.target.value);
            }}
          >
            <option value="">Выбрать предыдущий анализ</option>
            {projectAnalyses.map(item => (
              <option value={item.id} key={item.id}>
                {item.baseRevision} → {item.targetRevision} · {item.status}
              </option>
            ))}
          </select>
        )}
        <input
          value={baseRevision}
          onChange={event => setBaseRevision(event.target.value)}
          placeholder="Базовая ревизия, например HEAD~1"
          required
        />
        <input
          value={targetRevision}
          onChange={event => setTargetRevision(event.target.value)}
          placeholder="Целевая ревизия, например HEAD"
          required
        />
        <button type="submit" disabled={!projectId || startAnalysis.isPending}>
          {startAnalysis.isPending ? "Запуск..." : "Запустить анализ"}
        </button>
      </form>

      {projects.isLoading && <div className="panel">Загружаем проекты...</div>}
      {projects.isError && (
        <div className="panel">Не удалось загрузить проекты. Проверьте backend.</div>
      )}

      {analysisId && (
        <div className="panel">
          <h2>Состояние анализа</h2>
          {analysis.isLoading && <p>Получаем состояние анализа...</p>}
          {analysis.data && (
            <article className="analysis-status">
              <strong>{analysis.data.status}</strong>
              {analysis.data.errorMessage && (
                <code>{analysis.data.errorMessage}</code>
              )}
            </article>
          )}

          {analysis.data?.status === "COMPLETED" && (
            <>
              <h2>Изменённые файлы</h2>
              {changes.isLoading && <p>Загружаем изменённые файлы...</p>}
              {changes.data?.map(change => (
                <article className="project-row" key={change.id}>
                  <div>
                    <strong>{change.filePath}</strong>
                    <small>{change.changeType}</small>
                  </div>
                  <code>+{change.addedLines} / -{change.deletedLines}</code>
                </article>
              ))}
              {changes.data?.length === 0 && (
                <p className="empty">Между выбранными ревизиями изменений нет.</p>
              )}

              <div className="action-row">
                <button
                  type="button"
                  onClick={() => discoverTests.mutate()}
                  disabled={discoverTests.isPending}
                >
                  {discoverTests.isPending ? "Поиск тестов..." : "Найти тесты"}
                </button>
                <button
                  type="button"
                  onClick={() => buildGraph.mutate()}
                  disabled={buildGraph.isPending}
                >
                  {buildGraph.isPending ? "Построение..." : "Построить граф"}
                </button>
                <button
                  type="button"
                  onClick={() => startCoverage.mutate()}
                  disabled={startCoverage.isPending || !tests.data?.length}
                >
                  {startCoverage.isPending ? "Запуск..." : "Измерить покрытие"}
                </button>
              </div>

              {coverageJobId && coverageJob.data && (
                <div className="coverage-progress">
                  <strong>Измерение покрытия: {coverageJob.data.status}</strong>
                  <span>
                    Проверено тестов: {coverageJob.data.completedTests} из {coverageJob.data.totalTests}
                  </span>
                  {coverageJob.data.errorMessage && (
                    <small>{coverageJob.data.errorMessage}</small>
                  )}
                </div>
              )}

              <h2>Найденные тесты</h2>
              {(tests.data ?? discoverTests.data ?? []).map(test => (
                <article className="project-row" key={test.id}>
                  <strong>{test.className}.{test.methodName}</strong>
                  <code>
                    {test.coverageAvailable && test.coverageRatio !== null
                      ? `Покрытие изменённых классов: ${(test.coverageRatio * 100).toFixed(1)}%`
                      : "Покрытие не измерено"}
                  </code>
                </article>
              ))}
              {(tests.data ?? discoverTests.data)?.length === 0 && (
                <p className="empty">JUnit-тесты в репозитории не найдены.</p>
              )}

              {buildGraph.isSuccess && (
                <p className="success-message">
                  Граф зависимостей построен. Откройте страницу «Граф зависимостей».
                </p>
              )}
            </>
          )}
        </div>
      )}
    </section>
  );
}
