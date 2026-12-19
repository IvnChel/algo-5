package pavlov24.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MazeGeneratorTest {
    @Test
    void sameSeedProducesSameMazeAndRequestedDimensions() {
        Maze first = MazeGenerator.generate(4, 6, 12345L);
        Maze second = MazeGenerator.generate(4, 6, 12345L);

        assertArrayEquals(first.toRows(), second.toRows());
        assertEquals(9, first.rowCount());
        assertEquals(13, first.columnCount());
        assertEquals(2 * 4 * 6 - 1, first.stateCount());
        assertTrue(first.isTerminal(first.goal()));
    }

    @Test
    void supportsOneDimensionalMazeWithAtLeastTwoLogicalCells() {
        Maze horizontal = MazeGenerator.generate(1, 2, 7L);
        Maze vertical = MazeGenerator.generate(2, 1, 7L);

        assertEquals(3, horizontal.stateCount());
        assertEquals(3, vertical.stateCount());
    }

    @Test
    void rejectsInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () -> MazeGenerator.generate(0, 2, 1L));
        assertThrows(IllegalArgumentException.class, () -> MazeGenerator.generate(2, 0, 1L));
        assertThrows(IllegalArgumentException.class, () -> MazeGenerator.generate(1, 1, 1L));
    }
}
