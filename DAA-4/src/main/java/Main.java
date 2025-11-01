import graph.util.Graph;
import graph.util.IOUtils;
import graph.util.Metrics;
import graph.scc.TarjanSCC;
import graph.topo.KahnTopoSort;
import graph.dagsp.DagShortestPaths;

import java.util.List;

/**
 * Основной класс для демонстрации работы алгоритмов:
 * SCC (Tarjan), Topological Sort (Kahn) и
 * DAG Shortest / Longest Paths.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        // Загружаем граф из JSON
        Graph g = IOUtils.loadGraphFromJson("data/small-1.json");
        int source = g.getSource(); // исходная вершина
        Metrics metrics = new Metrics();

        // =====================
        // SCC + Condensation
        // =====================
        metrics.startTimer();
        TarjanSCC scc = new TarjanSCC(g, metrics);
        scc.getSCCs();
        metrics.stopTimer();

        System.out.println("=== SCC ===");
        scc.printSCCs();
        System.out.println("SCC DFS visits: " + metrics.getDFSVisits() +
                ", edges: " + metrics.getDFSEdges());
        System.out.println("SCC time (ns): " + metrics.getElapsedTime());

        // Создаем конденсационный DAG
        Graph condensed = scc.buildCondensationDAG();

        // =====================
        // Topological sort
        // =====================
        metrics.reset();
        metrics.startTimer();
        KahnTopoSort topo = new KahnTopoSort(metrics);
        List<Integer> topoComponents = topo.sort(condensed);
        metrics.stopTimer();

        List<Integer> vertexOrder = KahnTopoSort.expandOrderToVertices(topoComponents, scc.getSccsList());
        System.out.println("\n=== Topological order of SCC components ===");
        System.out.println(topoComponents);
        System.out.println("Derived order of original tasks: " + vertexOrder);
        System.out.println("Kahn pushes: " + metrics.getKahnPushes() +
                ", pops: " + metrics.getKahnPops());
        System.out.println("Topo time (ns): " + metrics.getElapsedTime());

        // =====================
        // DAG Shortest / Longest paths
        // =====================
        metrics.reset();
        DagShortestPaths sp = new DagShortestPaths(condensed, metrics);

        // --- Shortest paths ---
        metrics.startTimer();
        sp.shortestPath(source);
        metrics.stopTimer();

        System.out.println("\n=== Shortest paths from source " + source + " ===");
        int[] dist = sp.getDist();
        for (int v = 0; v < condensed.size(); v++) {
            System.out.println("To node " + v + ": distance = " + dist[v] +
                    ", path = " + sp.getPath(v));
        }
        System.out.println("DAG-SP relaxations: " + metrics.getRelaxations());
        System.out.println("DAG-SP time (ns): " + metrics.getElapsedTime());

        // --- Longest path (critical) ---
        metrics.reset();
        metrics.startTimer();
        sp.longestPath(source);
        metrics.stopTimer();

        dist = sp.getDist();
        int maxDist = Integer.MIN_VALUE, target = -1;
        for (int v = 0; v < condensed.size(); v++) {
            if (dist[v] > maxDist) { maxDist = dist[v]; target = v; }
        }

        System.out.println("\n=== Critical path (longest) from source " + source + " ===");
        System.out.println("Path: " + sp.getPath(target));
        System.out.println("Length: " + maxDist);
        System.out.println("DAG-SP relaxations: " + metrics.getRelaxations());
        System.out.println("DAG-SP time (ns): " + metrics.getElapsedTime());
    }
}
