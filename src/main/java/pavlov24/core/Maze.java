package pavlov24.core;

public class Maze implements Environment {

    private final String[] rows;
    private final int[][] idAt;
    private final Position[] stateAt;
    private final Position start;
    private final Position goal;

    public Maze(String[] rows) {
        if (rows == null || rows.length == 0 || rows[0].isEmpty()) {
            throw new IllegalArgumentException("Maze must be not empty");
        }

        int width = rows[0].length();
        this.rows = rows.clone();
        this.idAt = new int[rows.length][width];
        Position foundStart = null;
        Position foundGoal = null;
        int openCount = 0;

        for (int r = 0; r < rows.length; r++) {
            if (rows[r].length() != width) {
                throw new IllegalArgumentException("Maze must be rectangular");
            }

            for (int c = 0; c < width; c++) {
                char cell = rows[r].charAt(c);
                idAt[r][c] = -1;
                if (cell == '#') continue;
                if (cell != '.' && cell != 'S' && cell != 'G') {
                    throw new IllegalArgumentException("Unknown cell: " + cell);
                }

                idAt[r][c] = openCount++;
                if (cell == 'S') {
                    if (foundStart != null) {
                        throw new IllegalArgumentException("Multiple starts");
                    }
                    foundStart = new Position(c, r);
                }
                if (cell == 'G') {
                    if (foundGoal != null) {
                        throw new IllegalArgumentException("Multiple goals");
                    }
                    foundGoal = new Position(c, r);
                }
            }
        }

        if (foundStart == null) {
            throw new IllegalArgumentException("Maze need start");
        }
        if (foundGoal == null) {
            throw new IllegalArgumentException("Maze need goal");
        }

        stateAt = new Position[openCount];
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < width; c++) {
                if (idAt[r][c] >= 0) {
                    stateAt[idAt[r][c]] = new Position(c, r);
                }
            }
        }

        this.start = foundStart;
        this.goal = foundGoal;
    }

    public int rowCount() {
        return rows.length;
    }

    public int columnCount() {
        return rows[0].length();
    }

    public int stateCount() {
        return stateAt.length;
    }

    public Position start() {
        return start;
    }

    public Position goal() {
        return goal;
    }

    public Position stateAt(int id) {
        return stateAt[id];
    }

    public int idOf(Position position) {
        return idAt[position.y()][position.x()];
    }

    @Override
    public boolean isTerminal(Position state) {
        return state.equals(goal);
    }

    public String[] toRows() {
        return rows.clone();
    }

    public boolean isOpen(int x, int y) {
        return x > 0  && x < columnCount() && y > 0 && y < rowCount()
                && idAt[y][x] >= 0;
    }

    /**
     * Применяет действие. Удар в стену оставляет агента на месте и даёт обычную
     * пошаговую награду -1; вход в цель завершает эпизод и даёт +100.
     */

    @Override
    public Transition step(Position state, Action action) {
        if (isTerminal(state)) {
            return new Transition(state, 0.0, true);
        }

        int y = state.y() + action.dy();
        int x = state.x() + action.dx();
        Position next = isOpen(x, y) ? new Position(x, y) : state;
        boolean isTerminal = isTerminal(next);
        return new Transition(next, isTerminal ? 100 : -1, isTerminal);
    }


    public Position[] states() {
        return stateAt.clone();
    }
}
