package com.smartcity.graph.topo;

import com.smartcity.graph.*;
import java.util.*;

/**
 * Kahn's algorithm for topological sorting
 * Time complexity: O(V + E), Space complexity: O(V)
 */
public class KahnTopologicalSort {
    private Graph graph;
    private Metrics metrics;

    public KahnTopologicalSort(Graph graph) {
        this.graph = graph;
        this.metrics = new MetricsImpl();
    }

    /**
     * returns topological order, or null if graph has cycle
     */
    public List<Integer> sort() {
        int n = graph.getVertexCount();
        int[] inDegree = new int[n];

        metrics.startTimer();

        // calculate in-degrees
        for (int u = 0; u < n; u++) {
            for (Graph.Edge edge : graph.getNeighbors(u)) {
                inDegree[edge.to]++;
            }
        }

        // queue vertices with in-degree 0
        Queue<Integer> queue = new LinkedList<>();
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                queue.offer(i);
                metrics.incrementCounter("queue_pushes");
            }
        }

        List<Integer> topologicalOrder = new ArrayList<>();

        while (!queue.isEmpty()) {
            int u = queue.poll();
            metrics.incrementCounter("queue_pops");
            topologicalOrder.add(u);

            for (Graph.Edge edge : graph.getNeighbors(u)) {
                int v = edge.to;
                inDegree[v]--;

                if (inDegree[v] == 0) {
                    queue.offer(v);
                    metrics.incrementCounter("queue_pushes");
                }
            }
        }

        metrics.stopTimer();

        return topologicalOrder.size() == n ? topologicalOrder : null;
    }

    public Metrics getMetrics() {
        return metrics;
    }
}