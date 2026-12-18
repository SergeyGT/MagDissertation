import { BrowserRouter, NavLink, Route, Routes } from "react-router-dom";
import { DashboardPage } from "../features/dashboard/DashboardPage";
import { ProjectsPage } from "../features/projects/ProjectsPage";
import { PrioritizationPage } from "../features/prioritization/PrioritizationPage";
import { ChangesPage } from "../features/changes/ChangesPage";
import { GraphPage } from "../features/dependency-graph/GraphPage";
import { ExecutionsPage } from "../features/executions/ExecutionsPage";
import { ExperimentsPage } from "../features/experiments/ExperimentsPage";
import { LoginPage } from "../features/auth/LoginPage";
import { RepositoryAnalysisPage } from "../features/repository-analysis/RepositoryAnalysisPage";

export function App() {
  const isAuthenticated = !!localStorage.getItem("platformCredentials");
  if (!isAuthenticated) {
    return (
      <BrowserRouter>
        <Routes>
          <Route path="*" element={<LoginPage />} />
        </Routes>
      </BrowserRouter>
    );
  }
  return (
    <BrowserRouter>
      <div className="app-shell">
        <aside className="sidebar">
          <div className="brand">Test <span>Prioritization</span></div>
          <nav>
            <NavLink to="/">Панель управления</NavLink>
            <NavLink to="/projects">Проекты</NavLink>
            <NavLink to="/repository-analysis">Анализ репозитория</NavLink>
            <NavLink to="/prioritization">Приоритизация тестов</NavLink>
            <NavLink to="/changes">Изменения</NavLink>
            <NavLink to="/graph">Граф зависимостей</NavLink>
            <NavLink to="/executions">Запуск тестов</NavLink>
            <NavLink to="/experiments">Эксперименты</NavLink>
          </nav>
        </aside>
        <main>
          <Routes>
            <Route path="/" element={<DashboardPage />} />
            <Route path="/projects" element={<ProjectsPage />} />
            <Route path="/repository-analysis" element={<RepositoryAnalysisPage />} />
            <Route path="/prioritization" element={<PrioritizationPage />} />
            <Route path="/changes" element={<ChangesPage />} />
            <Route path="/graph" element={<GraphPage />} />
            <Route path="/executions" element={<ExecutionsPage />} />
            <Route path="/experiments" element={<ExperimentsPage />} />
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  );
}
