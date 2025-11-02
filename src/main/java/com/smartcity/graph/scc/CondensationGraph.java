package com.smartcity.graph.scc;

import com.smartcity.graph.Graph;
import java.util.*;

/**
 * condensation graph (DAG) from SCCs
 */
public class CondensationGraph {
    private Graph originalGraph;
    private TarjanSCC sccFinder;
    private Graph condensation;

    public CondensationGraph(Graph originalGraph, TarjanSCC sccFinder) {
        this.originalGraph = originalGraph;
        this.sccFinder = sccFinder;
    }

    /**
     * to build the condensation graph where each SCC becomes one vertex
     */
    public Graph build() {
        int sccCount = sccFinder.getSCCCount();
        condensation = new Graph(sccCount, true);

        Set<String> addedEdges = new HashSet<>();

        //to add edges between different SCCs
        for (int u = 0; u < originalGraph.getVertexCount(); u++) {
            int sccU = sccFinder.getSCCId(u);

            for (Graph.Edge edge : originalGraph.getNeighbors(u)) {
                int v = edge.to;
                int sccV = sccFinder.getSCCId(v);

                //to add edges between different SCCs
                if (sccU != sccV) {
                    String edgeKey = sccU + "->" + sccV;
                    if (!addedEdges.contains(edgeKey)) {
                        condensation.addEdge(sccU, sccV, edge.weight);
                        addedEdges.add(edgeKey);
                    }
                }
            }
        }

        return condensation;
    }

    public Graph getCondensation() {
        return condensation;
    }
}