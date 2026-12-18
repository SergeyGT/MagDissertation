# ER-диаграмма

```text
Project 1 ──< Analysis 1 ──< CodeChange
   │              │
   │              ├──< CodeComponent
   │              ├──< GraphNode 1 ──< GraphEdge >── 1 GraphNode
   │              ├──< TestCase 1 ──< TestCoverage
   │              ├──< TestExecution 1 ──< TestExecutionResult
   │              └──< Experiment 1 ──< ExperimentResult
   │
   └──< TestCase

PrioritizationResult 1 ──< PrioritizationFactor
```

GraphNode и GraphEdge хранятся отдельными таблицами. Связи покрытий теста и компонентов
реализованы через TestCoverage. Факторы ранжирования привязываются к результату
приоритизации и тестовому случаю.
