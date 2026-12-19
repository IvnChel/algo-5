package pavlov24.graph;

/** Узел внутреннего связанного списка смежности. */
final class AdjacencyListNode {

    private final int to;
    private final long weight;
    private final AdjacencyListNode next;

    AdjacencyListNode(int to, long weight, AdjacencyListNode next) {
        this.to = to;
        this.weight = weight;
        this.next = next;
    }

    int getTo() { return to; }
    long getWeight() { return weight; }
    AdjacencyListNode getNext() { return next; }
}
