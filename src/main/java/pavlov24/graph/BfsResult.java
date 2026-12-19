package pavlov24.graph;

/** Кратчайший путь, найденные расстояния от старта и статистика обхода BFS. */
public record BfsResult(int[] path, int[] distances, int visitedVertices) {
    public BfsResult {
        path = path.clone();
        distances = distances.clone();
    }

    @Override
    public int[] path() { return path.clone(); }

    @Override
    public int[] distances() { return distances.clone(); }

    /** Возвращает true, если BFS нашёл путь до цели. */
    public boolean found() { return path.length > 0; }

    /** Число рёбер в пути; для недостижимой цели возвращает -1. */
    public int pathLength() { return found() ? path.length - 1 : -1; }
}
