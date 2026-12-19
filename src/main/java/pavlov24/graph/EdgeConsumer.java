package pavlov24.graph;

/** Callback для обработки одного исходящего ребра: конечная вершина и вес. */
@FunctionalInterface
public interface EdgeConsumer {

    void accept(int to, long weight);
}
