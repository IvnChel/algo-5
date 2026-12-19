package pavlov24.core;

public enum Action {

    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    private final int dx;
    private final int dy;


    Action(int dx, int dy) {
        this.dy = dy;
        this.dx = dx;
    }

    public int dx() {
        return dx;
    }

    public int dy() {
        return dy;
    }

}
