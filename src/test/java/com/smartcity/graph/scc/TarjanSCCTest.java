package com.smartcity.graph.scc;

import com.smartcity.graph.Graph;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class TarjanSCCTest {

    @Test
    public void testSimpleDAG() {
        Graph graph = new Graph(3, true);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 2, 1);

        TarjanSCC scc = new TarjanSCC(graph);
        List<List<Integer>> sccs = scc.findSCCs();

        assertEquals(3, sccs.size());
    }

    @Test
    public void testSimpleCycle() {
        Graph graph = new Graph(3, true);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 2, 1);
        graph.addEdge(2, 0, 1);

        TarjanSCC scc = new TarjanSCC(graph);
        List<List<Integer>> sccs = scc.findSCCs();

        assertEquals(1, sccs.size());
        assertEquals(3, sccs.get(0).size());
    }

    @Test
    public void testMultipleSCCs() {
        Graph graph = new Graph(4, true);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 0, 1);
        graph.addEdge(2, 3, 1);
        graph.addEdge(3, 2, 1);
        graph.addEdge(1, 2, 1);

        TarjanSCC scc = new TarjanSCC(graph);
        List<List<Integer>> sccs = scc.findSCCs();

        assertEquals(2, sccs.size());
    }
}
