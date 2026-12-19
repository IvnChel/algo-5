package pavlov24.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MazeTest {
    private Maze corridor() {
        return new Maze(new String[]{"#####", "#S.G#", "#####"});
    }

    @Test
    void mapsOpenCellsToStatesAndPreservesInputRows() {
        String[] rows = {"#####", "#S.G#", "#####"};
        Maze maze = new Maze(rows);
        rows[1] = "#####";

        assertEquals(3, maze.rowCount());
        assertEquals(5, maze.columnCount());
        assertEquals(3, maze.stateCount());
        assertEquals(new Position(1, 1), maze.start());
        assertEquals(new Position(3, 1), maze.goal());
        assertEquals(0, maze.idOf(maze.start()));
        assertEquals(2, maze.idOf(maze.goal()));
        assertEquals(new Position(2, 1), maze.stateAt(1));
        assertEquals('#', maze.toRows()[1].charAt(0));
        assertEquals(-1, maze.idOf(new Position(0, 0)));
    }

    @Test
    void returnedCollectionsAreCopies() {
        Maze maze = corridor();
        String[] rows = maze.toRows();
        Position[] states = maze.states();
        rows[1] = "#####";
        states[0] = new Position(4, 2);

        assertEquals("#S.G#", maze.toRows()[1]);
        assertEquals(maze.start(), maze.stateAt(0));
    }

    @Test
    void identifiesOpenAndTerminalCells() {
        Maze maze = corridor();

        assertTrue(maze.isOpen(1, 1));
        assertFalse(maze.isOpen(0, 1));
        assertFalse(maze.isOpen(5, 1));
        assertFalse(maze.isOpen(1, 0));
        assertFalse(maze.isOpen(1, 3));
        assertFalse(maze.isTerminal(maze.start()));
        assertTrue(maze.isTerminal(maze.goal()));
    }

    @Test
    void actionsProduceExpectedTransitionsAndRewards() {
        Maze maze = corridor();
        Position start = maze.start();
        Position middle = new Position(2, 1);

        assertEquals(new Transition(start, -1.0, false), maze.step(start, Action.UP));
        assertEquals(new Transition(middle, -1.0, false), maze.step(start, Action.RIGHT));
        assertEquals(new Transition(maze.goal(), 100.0, true), maze.step(middle, Action.RIGHT));
        assertEquals(new Transition(maze.goal(), 0.0, true), maze.step(maze.goal(), Action.LEFT));
    }

    @Test
    void rejectsMalformedMazes() {
        assertThrows(IllegalArgumentException.class, () -> new Maze(null));
        assertThrows(IllegalArgumentException.class, () -> new Maze(new String[0]));
        assertThrows(IllegalArgumentException.class, () -> new Maze(new String[]{"", ""}));
        assertThrows(IllegalArgumentException.class, () -> new Maze(new String[]{"####", "#S.#"}));
        assertThrows(IllegalArgumentException.class, () -> new Maze(new String[]{"#####", "#S?G#"}));
        assertThrows(IllegalArgumentException.class, () -> new Maze(new String[]{"#####", "#S..#", "#...#"}));
        assertThrows(IllegalArgumentException.class, () -> new Maze(new String[]{"#####", "#S.G#", "#..G#"}));
    }

    @Test
    void exposesExpectedActionDeltasAndRecordValues() {
        assertEquals(new Position(2, 0), new Position(2, 0));
        assertEquals(0, Action.UP.dx());
        assertEquals(-1, Action.UP.dy());
        assertEquals(0, Action.DOWN.dx());
        assertEquals(1, Action.DOWN.dy());
        assertEquals(-1, Action.LEFT.dx());
        assertEquals(0, Action.LEFT.dy());
        assertEquals(1, Action.RIGHT.dx());
        assertEquals(0, Action.RIGHT.dy());
        assertEquals(new Transition(new Position(1, 2), 4.0, true),
                new Transition(new Position(1, 2), 4.0, true));
    }
}
