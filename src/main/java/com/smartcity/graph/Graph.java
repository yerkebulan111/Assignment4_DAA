package com.smartcity.graph;

import java.util.*;

/**
 * Directed graph with weighted edges using adjacency list
 */
public class Graph {
    private int n;
    private List<List<Edge>> adjList;
    private boolean directed;

    public static class Edge {
        public int to;
        public int weight;

        public Edge(int to, int weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    public Graph(int n, boolean directed) {
        this.n = n;
        this.directed = directed;
        this.adjList = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adjList.add(new ArrayList<>());
        }
    }

    public void addEdge(int u, int v, int weight) {
        adjList.get(u).add(new Edge(v, weight));
        if (!directed) {
            adjList.get(v).add(new Edge(u, weight));
        }
    }

    public int getVertexCount() {
        return n;
    }

    public List<Edge> getNeighbors(int v) {
        return adjList.get(v);
    }

    public int getEdgeCount() {
        int count = 0;
        for (List<Edge> edges : adjList) {
            count += edges.size();
        }
        return directed ? count : count / 2;
    }

    public Graph reverse() {
        Graph reversed = new Graph(n, directed);
        for (int u = 0; u < n; u++) {
            for (Edge e : adjList.get(u)) {
                reversed.addEdge(e.to, u, e.weight);
            }
        }
        return reversed;
    }
}
