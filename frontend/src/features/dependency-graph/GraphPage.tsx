import { useMutation, useQuery } from "@tanstack/react-query";
import { Background, Controls, MiniMap, ReactFlow } from "@xyflow/react";
import "@xyflow/react/dist/style.css";
import { useMemo, useState } from "react";
import { apiClient } from "../../services/api/client";
import { AnalysisSelector } from "../../components/common/AnalysisSelector";
import {
  getSelectedAnalysisId,
  getSelectedProjectId,
  setSelectedAnalysisId,
  setSelectedProjectId
} from "../../utils/selection";

interface GraphResponse {
  nodes: Array<{ id: string; type: string; name: string; sourcePath: string; changed: boolean }>;
  edges: Array<{ source: string; target: string; type: string }>;
}

export function GraphPage() {
  const [projectId, setProjectId] = useState(getSelectedProjectId());
  const [analysisId, setAnalysisId] = useState(getSelectedAnalysisId());
  const graph = useQuery({
    queryKey: ["graph", analysisId],
    enabled: !!analysisId,
    queryFn: async () =>
      (await apiClient.get<GraphResponse>(`/analysis/${analysisId}/dependencies`)).data
  });
  const buildGraph = useMutation({
    mutationFn: () =>
      apiClient.post<GraphResponse>(`/analysis/${analysisId}/dependencies/build`).then(response => response.data)
  });

  const nodes = useMemo(() => (graph.data?.nodes ?? []).slice(0, 80).map((node, index) => ({
    id: node.id,
    position: { x: (index % 8) * 170, y: Math.floor(index / 8) * 110 },
    data: { label: node.name.split(".").at(-1) ?? node.name },
    style: {
      border: node.changed ? "2px solid #39775a" : "1px solid #ccd5dc",
      background: node.type === "TEST" ? "#edf5f1" : "#fff",
      color: "#263238",
      fontSize: 12
    }
  })), [graph.data]);

  const edges = useMemo(() => (graph.data?.edges ?? []).slice(0, 120).map(edge => ({
    id: `${edge.source}-${edge.target}-${edge.type}`,
    source: edge.source,
    target: edge.target,
    label: edge.type,
    animated: edge.type === "COVERS"
  })), [graph.data]);

  return (
    <section className="page">
      <header className="page-header">
        <p className="eyebrow">Связи компонентов</p>
        <h1>Граф зависимостей</h1>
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
      <div className="panel form">
        <button
          type="button"
          disabled={!analysisId || buildGraph.isPending}
          onClick={() => buildGraph.mutate()}
        >
          {buildGraph.isPending ? "Построение..." : "Построить граф"}
        </button>
      </div>
      <div className="panel graph-canvas">
        {graph.isLoading && <p>Загружаем граф...</p>}
        {graph.isError && <p>Граф ещё не построен или анализ не найден.</p>}
        {(graph.data || buildGraph.data) && (
          <ReactFlow
            nodes={nodes}
            edges={edges}
            fitView
          >
            <Controls />
            <MiniMap />
            <Background />
          </ReactFlow>
        )}
      </div>
    </section>
  );
}
