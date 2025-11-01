package graph.dagsp;

import graph.util.Graph;
import graph.util.Metrics;
import java.util.*;

/**
 * Алгоритмы нахождения кратчайших и длиннейших путей в DAG.
 * Использует топологическую сортировку для обхода вершин.
 * Подсчет релаксаций хранится в Metrics.
 */
public class DagShortestPaths {
    private Graph g;
    private Metrics metrics;
    private int[] dist;  // расстояния до вершин
    private int[] prev;  // предыдущая вершина в оптимальном пути

    public DagShortestPaths(Graph g, Metrics m) {
        this.g = g;
        this.metrics = m;
    }

    /**
     * Кратчайший путь от source до всех вершин DAG.
     * @param source стартовая вершина
     */
    public void shortestPath(int source) {
        int n = g.size();
        dist = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        prev = new int[n];
        Arrays.fill(prev, -1);
        dist[source] = 0;

        List<Integer> topo = topoSort();
        for (int u : topo) {
            if (dist[u] == Integer.MAX_VALUE) continue;
            for (Graph.Edge e : g.getEdges(u)) {
                int v = e.to, w = e.weight;
                if (dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    prev[v] = u;
                    metrics.incrementRelaxations();
                }
            }
        }
    }

    /**
     * Длиннейший путь от source до всех вершин DAG.
     * @param source стартовая вершина
     */
    public void longestPath(int source) {
        int n = g.size();
        dist = new int[n];
        Arrays.fill(dist, Integer.MIN_VALUE);
        prev = new int[n];
        Arrays.fill(prev, -1);
        dist[source] = 0;

        List<Integer> topo = topoSort();
        for (int u : topo) {
            if (dist[u] == Integer.MIN_VALUE) continue;
            for (Graph.Edge e : g.getEdges(u)) {
                int v = e.to, w = e.weight;
                if (dist[u] + w > dist[v]) {
                    dist[v] = dist[u] + w;
                    prev[v] = u;
                    metrics.incrementRelaxations();
                }
            }
        }
    }

    /** Восстанавливает оптимальный путь до target. */
    public List<Integer> getPath(int target) {
        List<Integer> path = new ArrayList<>();
        for (int at = target; at != -1; at = prev[at])
            path.add(at);
        Collections.reverse(path);
        return path;
    }

    /** Возвращает массив расстояний до всех вершин. */
    public int[] getDist() { return dist; }

    /** Топологическая сортировка DAG через DFS. */
    private List<Integer> topoSort() {
        boolean[] visited = new boolean[g.size()];
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < g.size(); i++)
            if (!visited[i]) dfs(i, visited, order);
        Collections.reverse(order);
        return order;
    }

    /** DFS для топологической сортировки. */
    private void dfs(int u, boolean[] visited, List<Integer> order) {
        visited[u] = true;
        for (Graph.Edge e : g.getEdges(u))
            if (!visited[e.to]) dfs(e.to, visited, order);
        order.add(u);
    }
}
