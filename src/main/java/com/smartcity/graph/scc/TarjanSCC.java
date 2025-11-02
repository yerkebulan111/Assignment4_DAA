package com.smartcity.graph.scc;

import com.smartcity.graph.*;
import java.util.*;

/**
 * Tarjan's algorithm for finding Strongly Connected Components
 * Time Complexity: O(V + E), Space Complexity: O(V)
 */
public class TarjanSCC {
    private Graph graph;
    private Metrics metrics;
    private int[] ids;
    private int[] low;
    private boolean[] onStack;
    private Stack<Integer> stack;
    private int id;
    private int sccCount;
    private List<List<Integer>> sccs;
    private int[] sccId;

    public TarjanSCC(Graph graph) {
        this.graph = graph;
        this.metrics = new MetricsImpl();
        this.sccs = new ArrayList<>();
    }

    /**
     * Finds all SCCs using Tarjan's algorithm
     */
    public List<List<Integer>> findSCCs() {
        int n = graph.getVertexCount();
        ids = new int[n];
        low = new int[n];
        onStack = new boolean[n];
        sccId = new int[n];
        stack = new Stack<>();

        Arrays.fill(ids, -1);
        Arrays.fill(sccId, -1);
        id = 0;
        sccCount = 0;
        sccs.clear();

        metrics.startTimer();

        for (int i = 0; i < n; i++) {
            if (ids[i] == -1) {
                dfs(i);
            }
        }

        metrics.stopTimer();

        return sccs;
    }

    private void dfs(int u) {
        metrics.incrementCounter("dfs_visits");

        ids[u] = low[u] = id++;
        stack.push(u);
        onStack[u] = true;

        for (Graph.Edge edge : graph.getNeighbors(u)) {
            int v = edge.to;
            metrics.incrementCounter("edges_explored");

            if (ids[v] == -1) {
                dfs(v);
            }

            if (onStack[v]) {
                low[u] = Math.min(low[u], low[v]);
            }
        }

        // Found SCC root
        if (ids[u] == low[u]) {
            List<Integer> scc = new ArrayList<>();

            while (true) {
                int v = stack.pop();
                onStack[v] = false;
                sccId[v] = sccCount;
                scc.add(v);

                if (v == u) break;
            }

            sccs.add(scc);
            sccCount++;
        }
    }

    public int getSCCId(int vertex) {
        return sccId[vertex];
    }

    public int getSCCCount() {
        return sccCount;
    }

    public Metrics getMetrics() {
        return metrics;
    }
}