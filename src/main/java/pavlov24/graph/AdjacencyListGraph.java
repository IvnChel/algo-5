package pavlov24.graph;

/** Граф на списках смежности; для лабиринта используется неориентированный вариант. */
public final class AdjacencyListGraph implements Graph {

    private final AdjacencyListNode[] heads;
    private final boolean directed;

    public AdjacencyListGraph(int vertexCount, boolean directed) {
        if (vertexCount < 0) throw new IllegalArgumentException("Число вершин не может быть отрицательным");
        this.heads = new AdjacencyListNode[vertexCount];
        this.directed = directed;
    }

    @Override
    public int vertexCount() { return heads.length; }

    @Override
    public void addEdge(int from, int to, long weight) {
        checkVertex(from);
        checkVertex(to);
        heads[from] = new AdjacencyListNode(to, weight, heads[from]);
        if (!directed) heads[to] = new AdjacencyListNode(from, weight, heads[to]);
    }

    @Override
    public boolean containsEdge(int from, int to) {
        checkVertex(from);
        checkVertex(to);
        for (AdjacencyListNode node = heads[from]; node != null; node = node.getNext()) {
            if (node.getTo() == to) return true;
        }
        return false;
    }

    @Override
    public void forEachOutgoing(int from, EdgeConsumer consumer) {
        checkVertex(from);
        if (consumer == null) throw new IllegalArgumentException("Обработчик рёбер не должен быть null");
        for (AdjacencyListNode node = heads[from]; node != null; node = node.getNext()) {
            consumer.accept(node.getTo(), node.getWeight());
        }
    }

    private void checkVertex(int vertex) {
        if (vertex < 0 || vertex >= heads.length) {
            throw new IndexOutOfBoundsException("Номер вершины вне диапазона: " + vertex);
        }
    }
}
