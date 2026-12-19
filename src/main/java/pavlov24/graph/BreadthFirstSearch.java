package pavlov24.graph;

import java.util.Arrays;

/** Находит кратчайший по числу рёбер путь в невзвешенном графе обходом в ширину. */
public final class BreadthFirstSearch {
    private BreadthFirstSearch() { }

    /**
     * Ищет кратчайший путь от start до goal. Предка записываем при добавлении
     * вершины в очередь, поэтому каждая вершина ставится в очередь не больше раза.
     */
    public static BfsResult findPath(Graph graph, int start, int goal) {
        if (graph == null) throw new IllegalArgumentException("Граф не должен быть null");
        checkVertex(graph, start);
        checkVertex(graph, goal);

        int vertexCount = graph.vertexCount();
        int[] parent = new int[vertexCount];
        Arrays.fill(parent, -1);
        // distances[v] — число рёбер от старта; -1 означает, что BFS вершину не достиг.
        int[] distances = new int[vertexCount];
        Arrays.fill(distances, -1);
        boolean[] visited = new boolean[vertexCount];
        IntQueue queue = new IntQueue(vertexCount);
        visited[start] = true;
        distances[start] = 0;
        queue.add(start);
        int visitedVertices = 0;

        while (!queue.isEmpty()) {
            int current = queue.remove();
            visitedVertices++;
            if (current == goal) break;

            graph.forEachOutgoing(current, (next, weight) -> {
                if (!visited[next]) {
                    visited[next] = true;
                    parent[next] = current;
                    distances[next] = distances[current] + 1;
                    queue.add(next);
                }
            });
        }

        if (!visited[goal]) return new BfsResult(new int[0], distances, visitedVertices);
        return new BfsResult(reconstructPath(parent, start, goal), distances, visitedVertices);
    }

    private static int[] reconstructPath(int[] parent, int start, int goal) {
        int length = 1;
        for (int vertex = goal; vertex != start; vertex = parent[vertex]) length++;

        int[] path = new int[length];
        int vertex = goal;
        for (int i = length - 1; i >= 0; i--) {
            path[i] = vertex;
            if (vertex == start) break;
            vertex = parent[vertex];
        }
        return path;
    }

    private static void checkVertex(Graph graph, int vertex) {
        if (vertex < 0 || vertex >= graph.vertexCount()) {
            throw new IndexOutOfBoundsException("Номер вершины вне диапазона: " + vertex);
        }
    }
}
