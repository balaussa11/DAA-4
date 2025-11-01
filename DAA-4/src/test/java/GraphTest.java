import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import graph.util.Graph;
import graph.util.Metrics;
import graph.scc.TarjanSCC;
import graph.topo.KahnTopoSort;
import graph.dagsp.DagShortestPaths;

import java.util.List;
import java.util.Arrays;

public class GraphTest {

    // ------------------------
    // 1. Граф с циклом для SCC/Topo
    // ------------------------
    private Graph smallGraphWithCycle() {
        Graph g = new Graph(4, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 2);
        g.addEdge(2, 0, 3); // цикл 0-1-2
        g.addEdge(2, 3, 1); // DAG часть
        g.setSource(0);
        return g;
    }

    // ------------------------
    // 2. Чистый DAG для Shortest/Longest Path
    // ------------------------
    private Graph smallDAG() {
        Graph g = new Graph(4, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 2);
        g.addEdge(2, 3, 1);
        g.setSource(0);
        return g;
    }

    // ------------------------
    // 1. Тест SCC
    // ------------------------
    @Test
    public void testSCC() {
        Graph g = smallGraphWithCycle();
        Metrics metrics = new Metrics();
        TarjanSCC scc = new TarjanSCC(g, metrics);
        List<List<Integer>> components = scc.getSCCs();

        // Проверяем количество компонент
        assertEquals(2, components.size(), "Должно быть 2 SCC");

        // Проверяем, что цикл 0-1-2 объединён в одну SCC
        boolean hasCycleSCC = components.stream().anyMatch(c -> c.size() == 3);
        assertTrue(hasCycleSCC, "Должен быть SCC размером 3");
    }

    // ------------------------
    // 2. Тест Topological Sort на конденсированном DAG
    // ------------------------
    @Test
    public void testTopoSort() {
        Graph g = smallGraphWithCycle();
        Metrics metrics = new Metrics();
        TarjanSCC scc = new TarjanSCC(g, metrics);
        scc.getSCCs();
        Graph condensed = scc.buildCondensationDAG();

        KahnTopoSort topo = new KahnTopoSort(metrics);
        List<Integer> topoOrder = topo.sort(condensed);

        // Проверяем, что topoOrder содержит все компоненты
        assertEquals(condensed.size(), topoOrder.size(), "Topo должен содержать все компоненты");
    }

    // ------------------------
    // 3. Тест DAG Shortest Path
    // ------------------------
    @Test
    public void testShortestPath() {
        Graph g = smallDAG();
        Metrics metrics = new Metrics();
        DagShortestPaths sp = new DagShortestPaths(g, metrics);

        sp.shortestPath(0);
        int[] dist = sp.getDist();

        assertEquals(0, dist[0], "Расстояние до source = 0");
        assertEquals(1, dist[1], "Расстояние до 1 = 1");
        assertEquals(3, dist[2], "Расстояние до 2 = 3 (0->1->2)");
        assertEquals(4, dist[3], "Расстояние до 3 = 4 (0->1->2->3)");
    }

    // ------------------------
    // 4. Тест DAG Longest Path
    // ------------------------
    @Test
    public void testLongestPath() {
        Graph g = smallDAG();
        Metrics metrics = new Metrics();
        DagShortestPaths sp = new DagShortestPaths(g, metrics);

        sp.longestPath(0);
        int[] dist = sp.getDist();

        assertEquals(0, dist[0], "Longest path to 0 = 0");
        assertEquals(1, dist[1], "Longest path to 1 = 1");
        assertEquals(3, dist[2], "Longest path to 2 = 3 (0->1->2)");
        assertEquals(4, dist[3], "Longest path to 3 = 4 (0->1->2->3)");
    }
}
