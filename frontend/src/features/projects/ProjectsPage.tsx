import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { FormEvent, useState } from "react";
import { apiClient } from "../../services/api/client";
import type { Project } from "../../types/project";

export function ProjectsPage() {
  const queryClient = useQueryClient();
  const [name, setName] = useState("");
  const [repositoryUrl, setRepositoryUrl] = useState("");
  const projects = useQuery({
    queryKey: ["projects"],
    queryFn: async () => (await apiClient.get<{ content: Project[] }>("/projects")).data.content
  });
  const createProject = useMutation({
    mutationFn: (payload: { name: string; repositoryUrl: string }) =>
      apiClient.post<Project>("/projects", payload),
    onSuccess: () => {
      setName("");
      setRepositoryUrl("");
      void queryClient.invalidateQueries({ queryKey: ["projects"] });
    }
  });

  function submit(event: FormEvent) {
    event.preventDefault();
    createProject.mutate({ name, repositoryUrl });
  }

  return (
    <section className="page">
      <header className="page-header">
        <div>
          <p className="eyebrow">Подключённые репозитории</p>
          <h1>Проекты</h1>
        </div>
      </header>
      <form className="panel form" onSubmit={submit}>
        <input aria-label="Название проекта" placeholder="Название проекта" value={name} onChange={event => setName(event.target.value)} required />
        <input aria-label="Адрес репозитория" placeholder="URL Git-репозитория" value={repositoryUrl} onChange={event => setRepositoryUrl(event.target.value)} />
        <button type="submit" disabled={createProject.isPending}>
          {createProject.isPending ? "Сохранение..." : "Добавить"}
        </button>
      </form>
      <div className="panel">
        {projects.isLoading && <p>Загружаем проекты...</p>}
        {projects.isError && <p>Не удалось загрузить список проектов.</p>}
        {projects.data?.map(project => (
          <article className="project-row" key={project.id}>
            <strong>{project.name}</strong>
            <code>{project.repositoryUrl || "Репозиторий не указан"}</code>
          </article>
        ))}
      </div>
    </section>
  );
}
