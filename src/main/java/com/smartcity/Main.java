package com.smartcity;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.smartcity.graph.*;
import com.smartcity.graph.scc.*;
import com.smartcity.graph.topo.*;
import com.smartcity.graph.dagsp.*;
import java.io.FileReader;
import java.util.List;

/**
 * Main program for Smart City/Campus Scheduling
 */
public class Main {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java Main <json-file>");
            System.out.println("Example: java Main data/tasks.json");
            return;
        }

        String filename = args[0];

        try {
            Graph graph = loadGraphFromJson(filename);

            System.out.println("=".repeat(70));
            System.out.println("SMART CITY/CAMPUS SCHEDULING - Assignment 4");
            System.out.println("=".repeat(70));
            System.out.println("\nInput: " + filename);
            System.out.println("Vertices: " + graph.getVertexCount());
            System.out.println("Edges: " + graph.getEdgeCount());
            System.out.println();

            // STEP 1: Find SCCs
            System.out.println("=".repeat(70));
            System.out.println("STEP 1: STRONGLY CONNECTED COMPONENTS");
            System.out.println("=".repeat(70));

            TarjanSCC sccFinder = new TarjanSCC(graph);
            List<List<Integer>> sccs = sccFinder.findSCCs();

            System.out.println("Found " + sccFinder.getSCCCount() + " SCCs:");
            for (int i = 0; i < sccs.size(); i++) {
                System.out.println("  SCC " + i + " (size " + sccs.get(i).size() + "): " + sccs.get(i));
            }
            System.out.println("\nMetrics:");
            System.out.println(sccFinder.getMetrics().getReport());

            // STEP 2: Build Condensation Graph
            System.out.println("=".repeat(70));
            System.out.println("STEP 2: CONDENSATION GRAPH");
            System.out.println("=".repeat(70));

            CondensationGraph condensationBuilder = new CondensationGraph(graph, sccFinder);
            Graph condensation = condensationBuilder.build();

            System.out.println("Condensation graph (DAG):");
            System.out.println("  Vertices: " + condensation.getVertexCount());
            System.out.println("  Edges: " + condensation.getEdgeCount());
            System.out.println();

            // STEP 3: Topological Sort
            System.out.println("=".repeat(70));
            System.out.println("STEP 3: TOPOLOGICAL SORT");
            System.out.println("=".repeat(70));

            KahnTopologicalSort topoSort = new KahnTopologicalSort(condensation);
            List<Integer> topoOrder = topoSort.sort();

            if (topoOrder == null) {
                System.out.println("ERROR: Graph has cycle!");
            } else {
                System.out.println("Topological order of SCCs: " + topoOrder);
                System.out.println("\nTask execution order:");
                for (int sccId : topoOrder) {
                    System.out.println("  SCC " + sccId + ": " + sccs.get(sccId));
                }
                System.out.println("\nMetrics:");
                System.out.println(topoSort.getMetrics().getReport());
            }

            // STEP 4: Shortest Paths
            System.out.println("=".repeat(70));
            System.out.println("STEP 4: SHORTEST PATHS IN DAG");
            System.out.println("=".repeat(70));

            if (topoOrder != null && !topoOrder.isEmpty()) {
                int source = topoOrder.get(0);
                DAGShortestPath shortestPath = new DAGShortestPath(condensation, source);

                if (shortestPath.compute()) {
                    System.out.println("Shortest paths from SCC " + source + ":");
                    int[] distances = shortestPath.getAllDistances();
                    for (int v = 0; v < distances.length; v++) {
                        if (distances[v] == Integer.MAX_VALUE) {
                            System.out.println("  To SCC " + v + ": UNREACHABLE");
                        } else {
                            System.out.println("  To SCC " + v + ": distance=" + distances[v] +
                                    ", path=" + shortestPath.getPath(v));
                        }
                    }
                    System.out.println("\nMetrics:");
                    System.out.println(shortestPath.getMetrics().getReport());
                }
            }

            // STEP 5: Longest Path (Critical Path)
            System.out.println("=".repeat(70));
            System.out.println("STEP 5: LONGEST PATH (CRITICAL PATH)");
            System.out.println("=".repeat(70));

            DAGLongestPath longestPath = new DAGLongestPath(condensation);
            if (longestPath.compute()) {
                System.out.println("Critical path: " + longestPath.getCriticalPath());
                System.out.println("Critical path length: " + longestPath.getCriticalPathLength());
                System.out.println("\nLongest distances:");
                int[] distances = longestPath.getAllDistances();
                for (int v = 0; v < distances.length; v++) {
                    System.out.println("  To SCC " + v + ": distance=" + distances[v] +
                            ", path=" + longestPath.getPath(v));
                }
                System.out.println("\nMetrics:");
                System.out.println(longestPath.getMetrics().getReport());
            }

            System.out.println("=".repeat(70));
            System.out.println("ANALYSIS COMPLETE");
            System.out.println("=".repeat(70));

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Graph loadGraphFromJson(String filename) throws Exception {
        Gson gson = new Gson();
        JsonObject json = gson.fromJson(new FileReader(filename), JsonObject.class);

        int n = json.get("n").getAsInt();
        boolean directed = json.get("directed").getAsBoolean();

        Graph graph = new Graph(n, directed);

        json.getAsJsonArray("edges").forEach(edgeElement -> {
            JsonObject edge = edgeElement.getAsJsonObject();
            int u = edge.get("u").getAsInt();
            int v = edge.get("v").getAsInt();
            int w = edge.get("w").getAsInt();
            graph.addEdge(u, v, w);
        });

        return graph;
    }
}
