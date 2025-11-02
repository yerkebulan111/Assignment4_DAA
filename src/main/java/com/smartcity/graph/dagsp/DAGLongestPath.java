package com.smartcity.graph.dagsp;

import com.smartcity.graph.*;
import com.smartcity.graph.topo.KahnTopologicalSort;
import java.util.*;

/**
 * Longest path (critical path) in DAG
 * Time complexity: O(V + E), Space complexity: O(V)
 */
public class DAGLongestPath {
    private Graph graph;
    private Metrics metrics;
    private int[] dist;
    private int[] parent;
    private int criticalPathEnd;
    private int criticalPathLength;

    public DAGLongestPath(Graph graph) {
        this.graph = graph;
        this.metrics = new MetricsImpl();
    }

    /**
     * Computes longest paths and finds critical path
     */
    public boolean compute() {
        int n = graph.getVertexCount();

        // Get topological order
        KahnTopologicalSort topoSort = new KahnTopologicalSort(graph);
        List<Integer> topoOrder = topoSort.sort();

        if (topoOrder == null) {
            return false;
        }


        dist = new int[n];
        parent = new int[n];
        Arrays.fill(dist, 0);
        Arrays.fill(parent, -1);

        metrics.startTimer();

        // Process in topological order (maximize instead of minimize)
        for (int u : topoOrder) {
            for (Graph.Edge edge : graph.getNeighbors(u)) {
                int v = edge.to;
                metrics.incrementCounter("relaxations");

                if (dist[u] + edge.weight > dist[v]) {
                    dist[v] = dist[u] + edge.weight;
                    parent[v] = u;
                }
            }
        }

        //To find critical path (maximum distance)
        criticalPathLength = 0;
        criticalPathEnd = -1;
        for (int i = 0; i < n; i++) {
            if (dist[i] > criticalPathLength) {
                criticalPathLength = dist[i];
                criticalPathEnd = i;
            }
        }

        metrics.stopTimer();

        return true;
    }

    public int getDistance(int v) {
        return dist[v];
    }

    public List<Integer> getCriticalPath() {
        if (criticalPathEnd == -1) {
            return new ArrayList<>();
        }

        List<Integer> path = new ArrayList<>();
        for (int v = criticalPathEnd; v != -1; v = parent[v]) {
            path.add(v);
        }
        Collections.reverse(path);
        return path;
    }

    public int getCriticalPathLength() {
        return criticalPathLength;
    }

    public List<Integer> getPath(int target) {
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