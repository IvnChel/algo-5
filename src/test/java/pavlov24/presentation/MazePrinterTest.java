package pavlov24.presentation;

import pavlov24.core.Maze;
import pavlov24.core.Position;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class MazePrinterTest {
    private final Maze maze = new Maze(new String[]{"#####", "#S.G#", "#####"});

    @Test
    void printsMazeWithAndWithoutHighlightedPath() {
        String plain = capture(() -> MazePrinter.print(maze));
        String withPath = capture(() -> MazePrinter.printWithPath(maze,
                new Position[]{maze.start(), new Position(2, 1), maze.goal()}));

        assertFalse(plain.contains("⭐"));
        assertTrue(withPath.contains("⭐"));
    }

    @Test
    void rejectsNullMazeAndInvalidPath() {
        assertThrows(IllegalArgumentException.class, () -> MazePrinter.print(null));
        assertThrows(IllegalArgumentException.class, () -> MazePrinter.printWithPath(maze, null));
        assertThrows(IllegalArgumentException.class,
                () -> MazePrinter.printWithPath(maze, new Position[]{new Position(0, 0)}));
        assertThrows(IllegalArgumentException.class,
                () -> MazePrinter.printWithPath(maze, new Position[]{null}));
    }

    private static String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(output);
            action.run();
        } finally {
            System.setOut(original);
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }
}
