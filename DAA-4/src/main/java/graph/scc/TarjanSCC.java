package graph.scc;

import graph.util.Graph;
import graph.util.Metrics;
import java.util.*;

/**
 * Реализация алгоритма Тарджана для поиска сильно связанных компонент (SCC) в графе.
 * Подсчитывает DFS визиты и ребра через Metrics.
 */
public class TarjanSCC {
    private Graph graph;          // Исходный граф
    private Metrics metrics;      // Метрики (DFS визиты, подсчет ребер)
    private int index = 0;        // Индекс текущей вершины для Tarjan
    private int[] indices, lowlink;
    private boolean[] onStack;
    private Deque<Integer> stack = new ArrayDeque<>();
    private List<List<Integer>> sccs = new ArrayList<>();

    /**
     * Конструктор TarjanSCC.
     * @param g граф
     * @param m метрики для подсчета операций
     */
    public TarjanSCC(Graph g, Metrics m) {
        this.graph = g;
        this.metrics = m;
        int n = g.size();
        indices = new int[n];
        Arrays.fill(indices, -1);
        lowlink = new int[n];
        onStack = new boolean[n];
    }

    /**
     * Получение всех SCC графа.
     * @return список SCC, каждая SCC — список вершин
     */
    public List<List<Integer>> getSCCs() {
        for (int v = 0; v < graph.size(); v++) {
            if (indices[v] == -1) dfs(v);
        }
        return sccs;
    }

    /** DFS обход для Tarjan SCC */
    private void dfs(int v) {
        metrics.incrementDFSVisit();
        indices[v] = index;
        lowlink[v] = index++;
        stack.push(v);
        onStack[v] = true;

        for (Graph.Edge e : graph.getEdges(v)) {
            metrics.addDFSEdges(1);
            int w = e.to;
            if (indices[w] == -1) {
                dfs(w);
                lowlink[v] = Math.min(lowlink[v], lowlink[w]);
            } else if (onStack[w]) {
                lowlink[v] = Math.min(lowlink[v], indices[w]);
            }
        }

        // Найдена SCC
        if (lowlink[v] == indices[v]) {
            List<Integer> component = new ArrayList<>();
            int w;
            do {
                w = stack.pop();
                onStack[w] = false;
                component.add(w);
            } while (w != v);
            sccs.add(component);
        }
    }

    /** Печать SCC для отладки */
    public void printSCCs() {
        int count = 1;
        for (List<Integer> component : sccs) {
            System.out.println("SCC " + count + ": " + component + " Size: " + component.size());
            count++;
        }
    }

    /**
     * Создание конденсационного DAG из SCC.
     * @return DAG компонент
     */
    public Graph buildCondensationDAG() {
        int nComponents = sccs.size();
        Graph dag = new Graph(nComponents, true);
        Map<Integer, Integer> vertexToSCC = new HashMap<>();
        for (int i = 0; i < sccs.size(); i++)
            for (int v : sccs.get(i))
                vertexToSCC.put(v, i);

        for (int u = 0; u < graph.size(); u++)
            for (Graph.Edge e : graph.getEdges(u)) {
                int compU = vertexToSCC.get(u);
                int compV = vertexToSCC.get(e.to);
                if (compU != compV) dag.addEdge(compU, compV, e.weight);
            }
        return dag;
    }

    /** Получить список SCC */
    public List<List<Integer>> getSccsList() { return sccs; }
}
