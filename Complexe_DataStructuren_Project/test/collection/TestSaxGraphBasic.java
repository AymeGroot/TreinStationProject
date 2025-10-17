package collection;

import nl.saxion.cds.collection.SaxGraph;
import nl.saxion.cds.collection.SaxList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TestSaxGraphBasic {
    private SaxGraph<String> simpleTestGraph;

    @BeforeEach
    void createSimpleGraph() {
        simpleTestGraph = new SaxGraph<>();
        simpleTestGraph.addEdgeBidirectional("A", "E", 1);
        simpleTestGraph.addEdgeBidirectional("A", "C", 1);
        simpleTestGraph.addEdgeBidirectional("A", "B", 1);
        simpleTestGraph.addEdgeBidirectional("B", "F", 1);
        simpleTestGraph.addEdgeBidirectional("B", "D", 1);
        simpleTestGraph.addEdgeBidirectional("C", "G", 1);
        simpleTestGraph.addEdgeBidirectional("F", "E", 1);
    }

    @Test
    void testGraphSize() {
        assertEquals(7, simpleTestGraph.getSize());
    }

    @Test
    void testEdgeCount() {
        SaxList<SaxGraph<String>.DirectedEdge> edges = simpleTestGraph.getEdges();
        assertEquals(14, edges.getSize());
    }

    @Test
    void testGetEdgesFromNode() {
        SaxList<SaxGraph<String>.DirectedEdge> edgesFromA = simpleTestGraph.getEdges("A");
        assertEquals(3, edgesFromA.getSize());
    }

    @Test
    void testBidirectionalEdges() {
        SaxList<SaxGraph<String>.DirectedEdge> edgesFromE = simpleTestGraph.getEdges("E");
        boolean found = false;
        for (int i = 0; i < edgesFromE.getSize(); i++) {
            SaxGraph<String>.DirectedEdge edge = edgesFromE.getElementAt(i);
            if (edge.to().equals("A")) {
                found = true;
                break;
            }
        }
        assertTrue(found, "Edge van E naar A moet bestaan");
    }

    @Test
    void testDepthFirstTraversalFromA() {
        SaxList<SaxGraph<String>.DirectedEdge> dfsTree = simpleTestGraph.depthFirstTraversal("A");
        assertTrue(dfsTree.getSize() >= 6, "Er moeten minstens 6 edges bezocht zijn");
    }

    @Test
    void testAddEdgeAndGetTotalWeight() {
        simpleTestGraph.addEdge("G", "D", 2.5);
        double totalWeight = simpleTestGraph.getTotalWeight();
        assertEquals(16.5, totalWeight, 0.001);
    }
}