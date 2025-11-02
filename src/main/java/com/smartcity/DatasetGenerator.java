package com.smartcity;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class DatasetGenerator {

    private static class GraphData {
        boolean directed = true;
        int n;
        List<Edge> edges = new ArrayList<>();
        int source = 0;
        String weight_model = "edge";
    }

    private static class Edge {
        int u, v, w;
        Edge(int u, int v, int w) {
            this.u = u;
            this.v = v;
            this.w = w;
        }
    }

    public static void main(String[] args) {
        try {
            generateSmallDAG();
            generateSmallCycle();
            generateSmallMixed();

            generateMediumMultiSCC();
            generateMediumDense();
            generateMediumSparse();

            generateLargePerformance();
            generateLargeComplex();
            generateLargeSparse();

            System.out.println("✓ All 9 datasets generated successfully in data/ folder");

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void generateSmallDAG() throws IOException {
        GraphData g = new GraphData();
        g.n = 8;
        g.edges.add(new Edge(0, 1, 2));
        g.edges.add(new Edge(1, 2, 3));
        g.edges.add(new Edge(2, 3, 1));
        g.edges.add(new Edge(3, 4, 4));
        g.edges.add(new Edge(4, 5, 2));
        g.edges.add(new Edge(5, 6, 3));
        g.edges.add(new Edge(6, 7, 1));
        save(g, "data/small_dag.json");
        System.out.println("Generated: small_dag.json (8 vertices, 7 edges, pure DAG)");
    }

    private static void generateSmallCycle() throws IOException {
        GraphData g = new GraphData();
        g.n = 6;
        g.edges.add(new Edge(0, 1, 3));
        g.edges.add(new Edge(1, 2, 2));
        g.edges.add(new Edge(2, 0, 4));
        g.edges.add(new Edge(3, 4, 1));
        g.edges.add(new Edge(4, 3, 2));
        g.edges.add(new Edge(2, 5, 1));
        save(g, "data/small_cycle.json");
        System.out.println("Generated: small_cycle.json (6 vertices, 6 edges, 2 cycles)");
    }

    private static void generateSmallMixed() throws IOException {
        GraphData g = new GraphData();
        g.n = 10;
        g.edges.add(new Edge(0, 1, 2));
        g.edges.add(new Edge(1, 0, 2));
        g.edges.add(new Edge(1, 2, 3));
        g.edges.add(new Edge(2, 3, 1));
        g.edges.add(new Edge(4, 5, 2));
        g.edges.add(new Edge(5, 6, 3));
        g.edges.add(new Edge(6, 4, 1));
        g.edges.add(new Edge(3, 4, 2));
        g.edges.add(new Edge(6, 7, 1));
        g.edges.add(new Edge(7, 8, 2));
        save(g, "data/small_mixed.json");
        System.out.println("Generated: small_mixed.json (10 vertices, 10 edges, mixed)");
    }

    private static void generateMediumMultiSCC() throws IOException {
        GraphData g = new GraphData();
        g.n = 15;
        Random rand = new Random(42);

        // SCC 1: 0-1-2
        g.edges.add(new Edge(0, 1, rand.nextInt(5) + 1));
        g.edges.add(new Edge(1, 2, rand.nextInt(5) + 1));
        g.edges.add(new Edge(2, 0, rand.nextInt(5) + 1));

        // SCC 2: 3-4-5
        g.edges.add(new Edge(3, 4, rand.nextInt(5) + 1));
        g.edges.add(new Edge(4, 5, rand.nextInt(5) + 1));
        g.edges.add(new Edge(5, 3, rand.nextInt(5) + 1));

        // SCC 3: 6-7
        g.edges.add(new Edge(6, 7, rand.nextInt(5) + 1));
        g.edges.add(new Edge(7, 6, rand.nextInt(5) + 1));

        // SCC 4: 8-9-10
        g.edges.add(new Edge(8, 9, rand.nextInt(5) + 1));
        g.edges.add(new Edge(9, 10, rand.nextInt(5) + 1));
        g.edges.add(new Edge(10, 8, rand.nextInt(5) + 1));

        // Connect SCCs
        g.edges.add(new Edge(2, 3, rand.nextInt(5) + 1));
        g.edges.add(new Edge(5, 6, rand.nextInt(5) + 1));
        g.edges.add(new Edge(7, 8, rand.nextInt(5) + 1));
        g.edges.add(new Edge(10, 11, rand.nextInt(5) + 1));
        g.edges.add(new Edge(11, 12, rand.nextInt(5) + 1));
        g.edges.add(new Edge(12, 13, rand.nextInt(5) + 1));
        g.edges.add(new Edge(13, 14, rand.nextInt(5) + 1));

        save(g, "data/medium_multi_scc.json");
        System.out.println("Generated: medium_multi_scc.json (15 vertices, 18 edges, 4 SCCs)");
    }

    private static void generateMediumDense() throws IOException {
        GraphData g = new GraphData();
        g.n = 12;
        Random rand = new Random(123);

        for (int i = 0; i < g.n; i++) {
            for (int j = 0; j < 2 + rand.nextInt(2); j++) {
                int target = (i + j + 1) % g.n;
                if (target != i) {
                    g.edges.add(new Edge(i, target, rand.nextInt(10) + 1));
                }
            }
        }

        save(g, "data/medium_dense.json");
        System.out.println("Generated: medium_dense.json (12 vertices, ~30 edges, dense)");
    }

    private static void generateMediumSparse() throws IOException {
        GraphData g = new GraphData();
        g.n = 18;
        Random rand = new Random(456);

        for (int i = 0; i < g.n - 1; i++) {
            g.edges.add(new Edge(i, i + 1, rand.nextInt(10) + 1));
        }

        for (int i = 0; i < 5; i++) {
            int u = rand.nextInt(g.n);
            int v = rand.nextInt(g.n);
            if (u != v) {
                g.edges.add(new Edge(u, v, rand.nextInt(10) + 1));
            }
        }

        save(g, "data/medium_sparse.json");
        System.out.println("Generated: medium_sparse.json (18 vertices, ~22 edges, sparse)");
    }

    private static void generateLargePerformance() throws IOException {
        GraphData g = new GraphData();
        g.n = 40;
        Random rand = new Random(789);

        for (int i = 0; i < 20; i++) {
            g.edges.add(new Edge(i, i + 1, rand.nextInt(15) + 1));
            if (i % 3 == 0 && i + 5 < 20) {
                g.edges.add(new Edge(i, i + 5, rand.nextInt(15) + 1));
            }
        }

        for (int i = 20; i < 35; i++) {
            g.edges.add(new Edge(i, i + 1, rand.nextInt(15) + 1));
        }
        g.edges.add(new Edge(35, 20, rand.nextInt(15) + 1));
        g.edges.add(new Edge(19, 20, rand.nextInt(15) + 1));

        for (int i = 0; i < 20; i++) {
            int u = rand.nextInt(40);
            int v = rand.nextInt(40);
            if (u != v) {
                g.edges.add(new Edge(u, v, rand.nextInt(15) + 1));
            }
        }

        save(g, "data/large_performance.json");
        System.out.println("Generated: large_performance.json (40 vertices, ~60 edges)");
    }

    private static void generateLargeComplex() throws IOException {
        GraphData g = new GraphData();
        g.n = 50;
        Random rand = new Random(321);

        int vertex = 0;
        for (int scc = 0; scc < 10; scc++) {
            int sccSize = 3 + rand.nextInt(3);
            int start = vertex;

            for (int i = 0; i < sccSize; i++) {
                int next = start + (i + 1) % sccSize;
                g.edges.add(new Edge(start + i, next, rand.nextInt(10) + 1));
            }

            vertex += sccSize;
        }

        for (int i = 0; i < 15; i++) {
            int u = rand.nextInt(vertex);
            int v = rand.nextInt(vertex);
            if (u != v) {
                g.edges.add(new Edge(u, v, rand.nextInt(10) + 1));
            }
        }

        save(g, "data/large_complex.json");
        System.out.println("Generated: large_complex.json (50 vertices, ~45 edges, 10 SCCs)");
    }

    private static void generateLargeSparse() throws IOException {
        GraphData g = new GraphData();
        g.n = 45;
        Random rand = new Random(654);

        for (int i = 0; i < g.n - 1; i++) {
            g.edges.add(new Edge(i, i + 1, rand.nextInt(20) + 1));
        }

        for (int i = 0; i < g.n; i += 5) {
            if (i + 10 < g.n) {
                g.edges.add(new Edge(i, i + 10, rand.nextInt(20) + 1));
            }
        }

        save(g, "data/large_sparse.json");
        System.out.println("Generated: large_sparse.json (45 vertices, ~52 edges, sparse)");
    }

    private static void save(GraphData graph, String filename) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(filename)) {
            gson.toJson(graph, writer);
        }
    }
}