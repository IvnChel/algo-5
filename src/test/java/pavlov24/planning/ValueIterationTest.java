package pavlov24.planning;

import pavlov24.core.Action;
import pavlov24.core.Maze;
import pavlov24.core.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValueIterationTest {
    @Test
    void convergesOnCorridorAndProducesOptimalRoute() {
        Maze maze = new Maze(new String[]{"#####", "#S.G#", "#####"});
        ValueIterationResult result = new ValueIteration(maze, 0.95, 1e-9, 100).solve();

        assertTrue(result.converged());
        assertEquals(0.0, result.values()[maze.idOf(maze.goal())], 1e-12);
        assertEquals(2, result.pathLength());
        assertArrayEquals(new Position[]{maze.start(), new Position(2, 1), maze.goal()}, result.path());
        assertEquals(Action.RIGHT, result.policy()[maze.idOf(maze.start())]);
        assertTrue(result.sweeps() > 0);
        assertTrue(result.updates() > 0);
    }

    @Test
    void reportsNoGreedyPathWhenGoalIsDisconnected() {
        Maze maze = new Maze(new String[]{"#######", "#S#..G#", "#######"});
        ValueIterationResult result = new ValueIteration(maze, 0.95, 1e-8, 1_000).solve();

        assertTrue(result.converged());
        assertEquals(-1, result.pathLength());
        assertArrayEquals(new Position[0], result.path());
    }

    @Test
    void validatesConfiguration() {
        Maze maze = new Maze(new String[]{"#####", "#S.G#", "#####"});
        assertThrows(IllegalArgumentException.class, () -> new ValueIteration(null, 0.9, 1e-5, 10));
        assertThrows(IllegalArgumentException.class, () -> new ValueIteration(maze, -0.1, 1e-5, 10));
        assertThrows(IllegalArgumentException.class, () -> new ValueIteration(maze, 1.0, 1e-5, 10));
        assertThrows(IllegalArgumentException.class, () -> new ValueIteration(maze, 0.9, 0.0, 10));
        assertThrows(IllegalArgumentException.class, () -> new ValueIteration(maze, 0.9, 1e-5, 0));
    }

    @Test
    void resultDefensivelyCopiesArrays() {
        double[] values = {1.0, 2.0};
        Action[] policy = {Action.UP, Action.DOWN};
        Position[] path = {new Position(0, 0), new Position(0, 1)};
        ValueIterationResult result = new ValueIterationResult(values, policy, path, 2, 4, true);
        values[0] = 99;
        policy[0] = Action.LEFT;
        path[0] = new Position(9, 9);

        double[] returnedValues = result.values();
        returnedValues[1] = 88;
        assertArrayEquals(new double[]{1.0, 2.0}, result.values());
        assertArrayEquals(new Action[]{Action.UP, Action.DOWN}, result.policy());
        assertArrayEquals(new Position[]{new Position(0, 0), new Position(0, 1)}, result.path());
    }
}
