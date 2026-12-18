import { useQuery } from "@tanstack/react-query";
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { apiClient } from "../../services/api/client";

interface ExperimentResult {
  strategy: string;
  apfd: number | null;
  precision: number | null;
  recall: number | null;
}

interface Experiment {
  id: string;
  name: string;
}

export function DashboardPage() {
  const experiments = useQuery({
    queryKey: ["experiments"],
    queryFn: async () => (await apiClient.get<Experiment[]>("/experiments")).data
  });
  const results = useQuery({
    queryKey: ["latest-experiment-results", experiments.data?.[0]?.id],
    enabled: !!experiments.data?.[0]?.id,
    queryFn: async () =>
      (await apiClient.get<ExperimentResult[]>(
        `/experiments/${experiments.data![0].id}/results`
      )).data
  });

  const chartData = (results.data ?? []).map(result => ({
    name: result.strategy,
    apfd: result.apfd ?? 0
  }));

  return (
    <section className="page">
      <header className="page-header">
        <div>
          <p className="eyebrow">Обзор проекта</p>
          <h1>Панель управления</h1>
        </div>
      </header>
      <div className="cards">
        <article><span>Проекты</span><strong>--</strong></article>
        <article><span>Анализы</span><strong>--</strong></article>
        <article><span>Найденные тесты</span><strong>--</strong></article>
        <article><span>Эксперименты</span><strong>--</strong></article>
      </div>
      <article className="panel">
        <h2>Сравнение алгоритмов <small>результаты экспериментов</small></h2>
        <div className="chart">
          <ResponsiveContainer width="100%" height={300}>
            <BarChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#263248" />
              <XAxis dataKey="name" stroke="#98a4b8" />
              <YAxis stroke="#98a4b8" />
              <Tooltip />
              <Bar dataKey="apfd" fill="#6ee7d8" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </article>
    </section>
  );
}
