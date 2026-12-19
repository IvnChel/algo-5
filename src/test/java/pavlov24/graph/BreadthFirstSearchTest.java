package pavlov24.graph;

import pavlov24.core.Maze;
import pavlov24.core.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BreadthFirstSearchTest {
    @Test
    void findsShortestPathAndDistancesInUnweightedGraph() {
        Graph graph = new AdjacencyListGraph(5, false);
        graph.addEdge(0, 1, 100);
        graph.addEdge(1, 4, 100);
        graph.addEdge(0, 2, 1);
        graph.addEdge(2, 3, 1);
        graph.addEdge(3, 4, 1);

        BfsResult result = BreadthFirstSearch.findPath(graph, 0, 4);

        assertTrue(result.found());
        assertEquals(2, result.pathLength());
        assertArrayEquals(new int[]{0, 1, 4}, result.path());
        assertArrayEquals(new int[]{0, 1, 1, 2, 2}, result.distances());
        assertEquals(5, result.visitedVertices());
    }

    @Test
    void handlesUnreachableGoalAndStartEqualToGoal() {
        Graph graph = new AdjacencyListGraph(3, false);
        graph.addEdge(0, 1, 1);

        BfsResult unreachable = BreadthFirstSearch.findPath(graph, 0, 2);
        BfsResult same = BreadthFirstSearch.findPath(graph, 1, 1);

        assertFalse(unreachable.found());
        assertEquals(-1, unreachable.pathLength());
        assertArrayEquals(new int[0], unreachable.path());
        assertArrayEquals(new int[]{0, 1, -1}, unreachable.distances());
        assertEquals(2, unreachable.visitedVertices());
        assertArrayEquals(new int[]{1}, same.path());
        assertEquals(0, same.pathLength());
        assertEquals(1, same.visitedVertices());
    }

    @Test
    void validatesGraphAndEndpoints() {
        Graph graph = new AdjacencyListGraph(2, false);
        assertThrows(IllegalArgumentException.class, () -> BreadthFirstSearch.findPath(null, 0, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> BreadthFirstSearch.findPath(graph, -1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> BreadthFirstSearch.findPath(graph, 0, 2));
    }

    @Test
    void resultDefensivelyCopiesItsArrays() {
        int[] path = {1, 2};
        int[] distances = {0, 1, 2};
        BfsResult result = new BfsResult(path, distances, 3);
        path[0] = 99;
        distances[0] = 99;
        int[] returnedPath = result.path();
        returnedPath[0] = 88;

        assertArrayEquals(new int[]{1, 2}, result.path());
        assertArrayEquals(new int[]{0, 1, 2}, result.distances());
    }

    @Test
    void mazeAdapterBuildsGraphAndConvertsPaths() {
        Maze maze = new Maze(new String[]{"#####", "#S.G#", "#####"});
        MazeGraphAdapter adapter = new MazeGraphAdapter(maze);
        int start = adapter.idOf(maze.start());
        int goal = adapter.idOf(maze.goal());
        BfsResult result = BreadthFirstSearch.findPath(adapter.graph(), start, goal);

        assertEquals(3, adapter.graph().vertexCount());
        assertEquals(2, result.pathLength());
        assertEquals(2, adapter.pathLength(new int[]{-1, 0, 1}, maze.goal()));
        assertEquals(0, adapter.pathLength(new int[]{-1, 0, 1}, maze.start()));
        assertEquals(-1, adapter.pathLength(new int[]{-1, -1, -1}, maze.goal()));
        assertArrayEquals(new Position[]{maze.start(), new Position(2, 1), maze.goal()},
                adapter.positionsForPath(result.path()));
        assertEquals(maze.start(), adapter.positionOf(start));
        assertThrows(IllegalArgumentException.class, () -> new MazeGraphAdapter(null));
        assertThrows(IllegalArgumentException.class, () -> adapter.positionsForPath(null));
    }
}
