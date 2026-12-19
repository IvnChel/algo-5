package pavlov24.graph;

import pavlov24.core.Maze;
import pavlov24.core.Position;

/** Строит графовую модель лабиринта и преобразует координаты в номера вершин. */
public final class MazeGraphAdapter {

    private final Maze maze;
    private final Graph graph;

    /** Создаёт неориентированное ребро веса 1 между каждой парой соседних проходов. */
    public MazeGraphAdapter(Maze maze) {
        if (maze == null) throw new IllegalArgumentException("Лабиринт не должен быть null");
        this.maze = maze;
        this.graph = new AdjacencyListGraph(maze.stateCount(), false);

        for (Position state : maze.states()) {
            int from = maze.idOf(state);
            // Добавляем каждую пару по положительным направлениям координат только один раз.
            if (maze.isOpen(state.x() + 1, state.y())) {
                graph.addEdge(from, maze.idOf(new Position(state.x() + 1, state.y())), 1);
            }
            if (maze.isOpen(state.x(), state.y() + 1)) {
                graph.addEdge(from, maze.idOf(new Position(state.x(), state.y() + 1)), 1);
            }
        }
    }

    /** Возвращает граф для BFS и других графовых алгоритмов. */
    public Graph graph() { return graph; }

    /** Возвращает номер вершины, соответствующий координатам состояния. */
    public int idOf(Position position) { return maze.idOf(position); }

    /** Возвращает состояние, соответствующее номеру вершины. */
    public Position positionOf(int vertex) { return maze.stateAt(vertex); }

    /** Переводит путь из номеров вершин обратно в координаты лабиринта. */
    public Position[] positionsForPath(int[] path) {
        if (path == null) throw new IllegalArgumentException("Путь не должен быть null");
        Position[] positions = new Position[path.length];
        for (int i = 0; i < path.length; i++) positions[i] = positionOf(path[i]);
        return positions;
    }

    /** Возвращает длину пути по массиву предков, или -1, если цель не достигнута. */
    public int pathLength(int[] parent, Position target) {
        if (parent == null) throw new IllegalArgumentException("Массив предков не должен быть null");
        if (target == null) throw new IllegalArgumentException("Цель не должна быть null");
        int targetId = idOf(target);
        int startId = idOf(maze.start());
        if (targetId < 0 || targetId >= parent.length) return -1;
        if (targetId != startId && parent[targetId] == -1) return -1;

        int length = 0;
        for (int vertex = targetId; vertex != -1; vertex = parent[vertex]) {
            if (vertex < 0 || vertex >= parent.length || length > parent.length) return -1;
            length++;
        }
        return length - 1;
    }
}
