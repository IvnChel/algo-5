package pavlov24.graph;

/** Общий контракт графа для алгоритмов, которым нужны вершины и их соседи. */
public interface Graph {

    /** Возвращает число вершин. */
    int vertexCount();

    /** Добавляет ребро с заданным весом. */
    void addEdge(int from, int to, long weight);

    /** Проверяет наличие ребра из from в to. */
    boolean containsEdge(int from, int to);

    /** Передаёт алгоритму исходящие рёбра вершины, не раскрывая внутренние узлы. */
    void forEachOutgoing(int from, EdgeConsumer consumer);
}
