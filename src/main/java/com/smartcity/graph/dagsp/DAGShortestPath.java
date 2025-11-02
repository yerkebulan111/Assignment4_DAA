package com.smartcity.graph.dagsp;

import com.smartcity.graph.*;
import com.smartcity.graph.topo.KahnTopologicalSort;
import java.util.*;

/**
 * Shortest path in DAG using topological ordering
 * Time complexity: O(V + E), Space complexity: O(V)
 */
public class DAGShortestPath {
    private Graph graph;
    private Metrics metrics;
    private int source;
    private int[] dist;
    private int[] parent;

    public DAGShortestPath(Graph graph, int source) {
        this.graph = graph;
        this.source = source;
        this.metrics = new MetricsImpl();
    }

    /**
     * Computes shortest paths from source
     */
    public boolean compute() {
        int n = graph.getVertexCount();

        // get topological order
        KahnTopologicalSort topoSort = new KahnTopologicalSort(graph);
        List<Integer> topoOrder = topoSort.sort();

        if (topoOrder == null) {
            return false; // Not a DAG
        }

        //to initialize distances
        dist = new int[n];
        parent = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        dist[source] = 0;

        metrics.startTimer();

        // Process in topological order
        for (int u : topoOrder) {
            if (dist[u] != Integer.MAX_VALUE) {
                for (Graph.Edge edge : graph.getNeighbors(u)) {
                    int v = edge.to;
                    metrics.incrementCounter("relaxations");

                    if (dist[u] + edge.weight < dist[v]) {
                        dist[v] = dist[u] + edge.weight;
                        parent[v] = u;
                    }
                }
            }
        }

        metrics.stopTimer();

        return true;
    }

    public int getDistance(int v) {
        return dist[v];
    }

    public List<Integer> getPath(int target) {
        if (dist[target] == Integer.MAX_VALUE) {
            return null;
        }

        List<Integer> path = new ArrayList<>();
        for (int v = target; v != -1; v = parent[v]) {
            path.add(v);
        }
        Collections.reverse(path);
        return path;
    }

    public int[] getAllDistances() {
        return dist;
    }

    public Metrics getMetrics() {
        return metrics;
    }
}
