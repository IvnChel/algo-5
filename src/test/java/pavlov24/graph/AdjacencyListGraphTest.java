package pavlov24.graph;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdjacencyListGraphTest {
    @Test
    void directedGraphStoresWeightedOutgoingEdges() {
        Graph graph = new AdjacencyListGraph(3, true);
        graph.addEdge(0, 2, 17L);

        assertTrue(graph.containsEdge(0, 2));
        assertFalse(graph.containsEdge(2, 0));
        assertEquals(List.of("2:17"), outgoing(graph, 0));
        assertTrue(outgoing(graph, 2).isEmpty());
    }

    @Test
    void undirectedGraphAddsReverseEdgeAndAllowsParallelEdges() {
        Graph graph = new AdjacencyListGraph(2, false);
        graph.addEdge(0, 1, 4L);
        graph.addEdge(0, 1, 9L);

        assertTrue(graph.containsEdge(1, 0));
        assertEquals(List.of("1:9", "1:4"), outgoing(graph, 0));
        assertEquals(List.of("0:9", "0:4"), outgoing(graph, 1));
    }

    @Test
    void validatesVerticesCapacityAndConsumer() {
        assertThrows(IllegalArgumentException.class, () -> new AdjacencyListGraph(-1, false));
        Graph graph = new AdjacencyListGraph(2, true);
        assertThrows(IndexOutOfBoundsException.class, () -> graph.addEdge(-1, 0, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> graph.addEdge(0, 2, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> graph.containsEdge(0, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> graph.forEachOutgoing(2, (to, weight) -> { }));
        assertThrows(IllegalArgumentException.class, () -> graph.forEachOutgoing(0, null));
    }

    @Test
    void integerQueueIsFifoAndDetectsEmptyAndOverflow() {
        IntQueue queue = new IntQueue(2);
        assertTrue(queue.isEmpty());
        assertThrows(IllegalStateException.class, queue::remove);
        queue.add(7);
        queue.add(3);
        assertThrows(IllegalStateException.class, () -> queue.add(1));
        assertEquals(7, queue.remove());
        assertEquals(3, queue.remove());
        assertTrue(queue.isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new IntQueue(-1));
    }

    private static List<String> outgoing(Graph graph, int vertex) {
        List<String> edges = new ArrayList<>();
        graph.forEachOutgoing(vertex, (to, weight) -> edges.add(to + ":" + weight));
        return edges;
    }
}
