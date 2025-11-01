package graph.util;

import java.util.*;

/**
 * Класс графа (ориентированного или неориентированного).
 * Хранит список смежности и источник для DAG-SP.
 */
public class Graph {
    private int n; // количество вершин
    private boolean directed;
    private List<List<Edge>> adj;
    private int source; // источник для DAG shortest/longest path

    public Graph(int n, boolean directed) {
        this.n = n;
        this.directed = directed;
        adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
    }

    /**
     * Добавляет ребро из u в v с весом w.
     * Для неориентированного графа добавляет обратное ребро.
     */
    public void addEdge(int u, int v, int w) {
        adj.get(u).add(new Edge(v, w));
        if (!directed) adj.get(v).add(new Edge(u, w));
    }

    public List<Edge> getEdges(int u) { return adj.get(u); }

    public int size() { return n; }

    public boolean isDirected() { return directed; }

    // -----------------------
    // Source для DAG shortest/longest path
    // -----------------------
    public void setSource(int s) { this.source = s; }
    public int getSource() { return source; }

    /**
     * Класс ребра графа: вершина назначения и вес.
     */
    public static class Edge {
        public int to;
        public int weight;

        public Edge(int to, int weight) { this.to = to; this.weight = weight; }
    }
}
