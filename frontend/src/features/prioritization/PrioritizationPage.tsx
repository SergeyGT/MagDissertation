import { FormEvent, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { apiClient } from "../../services/api/client";
import { AnalysisSelector } from "../../components/common/AnalysisSelector";
import {
  getSelectedAnalysisId,
  getSelectedProjectId,
  setSelectedAnalysisId,
  setSelectedProjectId
} from "../../utils/selection";

interface Factor { name: string; value: number | null; weight: number; contribution: number | null }
interface PrioritizedTest { id: string; className: string; methodName: string; priority: number; factors: Factor[] }
interface DiscoveredTest {
  id: string;
  className: string;
  methodName: string;
  coverageRatio: number | null;
  coverageAvailable: boolean;
  failureHistoryRatio: number;
}

export function PrioritizationPage() {
  const [strategy, setStrategy] = useState("PROPOSED_GRAPH");
  const [projectId, setProjectId] = useState(getSelectedProjectId());
  const [analysisId, setAnalysisId] = useState(getSelectedAnalysisId());
  const [tests, setTests] = useState<PrioritizedTest[]>([]);
  const [running, setRunning] = useState(false);
  const discovered = useQuery({
    queryKey: ["analysis-tests", analysisId],
    enabled: !!analysisId,
    queryFn: async () =>
      (await apiClient.get<DiscoveredTest[]>(`/analysis/${analysisId}/tests`)).data
  });

  async function run(event: FormEvent) {
    event.preventDefault();
    setRunning(true);
    try {
      const response = await apiClient.post<{ tests: PrioritizedTest[] }>("/prioritization", {
        strategy,
        tests: (discovered.data ?? []).map(test => ({
          id: test.id,
          className: test.className,
          methodName: test.methodName,
          coverageRatio: test.coverageAvailable ? test.coverageRatio : null,
          directDependencyRatio: 0,
          transitiveDependencyRatio: 0,
          changeScale: 0,
          componentCriticality: 0,
          failureHistoryRatio: test.failureHistoryRatio
        }))
      });
      setTests(response.data.tests);
    } finally {
      setRunning(false);
    }
  }

  return (
    <section className="page">
      <header className="page-header">
        <div>
          <p className="eyebrow">Порядок запуска тестов</p>
          <h1>Приоритизация тестов</h1>
        </div>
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
      <form className="panel form" onSubmit={run}>
        <select value={strategy} onChange={event => setStrategy(event.target.value)}>
          <option value="PROPOSED_GRAPH">Предложенный графовый алгоритм</option>
          <option value="COVERAGE">По покрытию</option>
          <option value="CHANGE">По изменениям</option>
          <option value="RANDOM">Стабильный случайный порядок</option>
        </select>
        <button type="submit" disabled={running || !analysisId}>
          {running ? "Выполняется расчёт..." : "Рассчитать"}
        </button>
      </form>
      <div className="panel ranking">
        {tests.map((test, index) => (
          <article className="rank-row" key={test.id}>
            <span className="rank">#{index + 1}</span>
            <div>
              <strong>{test.className}.{test.methodName}</strong>
              <small>Приоритет {test.priority.toFixed(3)}</small>
            </div>
            <code>
              {test.factors.map(factor =>
                `${factor.name}:${factor.value === null ? "н/д" : factor.value.toFixed(2)}`
              ).join(" ")}
            </code>
          </article>
        ))}
        {tests.length === 0 && <p className="empty">Нажмите «Рассчитать», чтобы получить порядок тестов.</p>}
      </div>
    </section>
  );
}
