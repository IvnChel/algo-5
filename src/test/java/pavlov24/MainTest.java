package pavlov24;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    @Test
    void runsBfsValueIterationAndQLearningDemonstration() {
        PrintStream original = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(output);
            Main.main(new String[0]);
        } finally {
            System.setOut(original);
        }

        String text = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("BFS:"));
        assertTrue(text.contains("Value Iteration:"));
        assertTrue(text.contains("Q-learning:"));
    }
}
