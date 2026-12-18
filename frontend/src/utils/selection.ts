export function getSelectedProjectId(): string {
  return sessionStorage.getItem("selectedProjectId") ?? "";
}

export function setSelectedProjectId(projectId: string): void {
  if (projectId) {
    sessionStorage.setItem("selectedProjectId", projectId);
  } else {
    sessionStorage.removeItem("selectedProjectId");
  }
}

export function getSelectedAnalysisId(): string {
  return sessionStorage.getItem("selectedAnalysisId") ?? "";
}

export function setSelectedAnalysisId(analysisId: string): void {
  if (analysisId) {
    sessionStorage.setItem("selectedAnalysisId", analysisId);
  } else {
    sessionStorage.removeItem("selectedAnalysisId");
  }
}
