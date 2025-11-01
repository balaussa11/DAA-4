package graph.topo;

import graph.util.Graph;
import graph.util.Metrics;
import java.util.*;

/**
 * Реализация топологической сортировки DAG с использованием алгоритма Кана.
 * Считает операции push/pop через Metrics.
 */
public class KahnTopoSort {
    private Metrics metrics;

    /**
     * Конструктор.
     * @param m объект Metrics для подсчета операций
     */
    public KahnTopoSort(Metrics m) {
        this.metrics = m;
    }

    /**
     * Топологическая сортировка DAG.
     * @param dag граф без циклов
     * @return список вершин в топологическом порядке
     */
    public List<Integer> sort(Graph dag) {
        Map<Integer, Integer> inDegree = new HashMap<>();
        for (int u = 0; u < dag.size(); u++) inDegree.put(u, 0);
        for (int u = 0; u < dag.size(); u++)
            for (Graph.Edge e : dag.getEdges(u))
                inDegree.put(e.to, inDegree.get(e.to) + 1);

        Deque<Integer> queue = new ArrayDeque<>();
        for (int u : inDegree.keySet())
            if (inDegree.get(u) == 0) {
                queue.add(u);
                metrics.incrementPush();
            }

        List<Integer> topo = new ArrayList<>();
        while (!queue.isEmpty()) {
            int u = queue.poll();
            metrics.incrementPop();
            topo.add(u);

            for (Graph.Edge e : dag.getEdges(u)) {
                inDegree.put(e.to, inDegree.get(e.to) - 1);
                if (inDegree.get(e.to) == 0) {
                    queue.add(e.to);
                    metrics.incrementPush();
                }
            }
        }
        return topo;
    }

    /**
     * Преобразует порядок SCC-компонент в порядок исходных вершин графа.
     * @param topoComponents порядок компонентов
     * @param sccs список SCC
     * @return порядок всех вершин исходного графа
     */
    public static List<Integer> expandOrderToVertices(List<Integer> topoComponents, List<List<Integer>> sccs) {
        List<Integer> vertexOrder = new ArrayList<>();
        for (int compId : topoComponents)
            vertexOrder.addAll(sccs.get(compId));
        return vertexOrder;
    }
}

