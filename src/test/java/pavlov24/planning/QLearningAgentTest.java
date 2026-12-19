package pavlov24.planning;

import pavlov24.core.Action;
import pavlov24.core.Environment;
import pavlov24.core.Position;
import pavlov24.core.Transition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QLearningAgentTest {
    private static final Position START = new Position(0, 0);
    private static final Position GOAL = new Position(1, 0);
    private static final Position[] STATES = {START, GOAL};

    @Test
    void learnsToReachTerminalStateAndReturnsTrainingStatistics() {
        QLearningAgent agent = agent(new LineEnvironment(), 42L);
        QLearningResult result = agent.train(500, 8);

        assertEquals(500, result.episodes());
        assertTrue(result.successfulEpisodes() > 0);
        assertTrue(result.totalSteps() > 0);
        assertEquals(1, result.pathLength());
        assertArrayEquals(new Position[]{START, GOAL}, result.greedyPath());
        assertEquals(1.0, agent.epsilon(), 1e-12);
        assertTrue(result.qValues()[0][Action.RIGHT.ordinal()] > 0.0);
        assertTrue(result.visits()[0][Action.RIGHT.ordinal()] > 0);
    }

    @Test
    void seededRunsAreReproducible() {
        QLearningResult first = agent(new LineEnvironment(), 9981L).train(80, 6);
        QLearningResult second = agent(new LineEnvironment(), 9981L).train(80, 6);

        assertEquals(first.successfulEpisodes(), second.successfulEpisodes());
        assertEquals(first.totalSteps(), second.totalSteps());
        assertArrayEquals(first.episodeReturns(), second.episodeReturns());
        assertMatrixEquals(first.qValues(), second.qValues());
        assertMatrixEquals(first.visits(), second.visits());
    }

    @Test
    void stepLimitEndsEpisodesWhenGoalCannotBeReached() {
        Environment blocked = new Environment() {
            @Override
            public Transition step(Position state, Action action) {
                return new Transition(state, -1.0, false);
            }

            @Override
            public boolean isTerminal(Position state) {
                return false;
            }
        };
        QLearningResult result = agent(blocked, 5L).train(3, 4);

        assertEquals(0, result.successfulEpisodes());
        assertEquals(12, result.totalSteps());
        assertArrayEquals(new double[]{-4.0, -4.0, -4.0}, result.episodeReturns());
        assertEquals(-1, result.pathLength());
    }

    @Test
    void subsequentTrainingContinuesTheSameTablesAndDecaysEpsilonToFloor() {
        QLearningAgent agent = new QLearningAgent(
                new LineEnvironment(), STATES, START, 0.5, 0.9, 0.8, 0.5, 0.2, 11L);
        agent.train(1, 3);
        agent.train(10, 3);

        assertEquals(0.2, agent.epsilon(), 1e-12);
    }

    @Test
    void rejectsInvalidConfigurationAndUnknownEnvironmentState() {
        assertThrows(IllegalArgumentException.class,
                () -> new QLearningAgent(null, STATES, START, 0.5, 0.9, 1, 0.9, 0.1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new QLearningAgent(new LineEnvironment(), STATES, START, 1.1, 0.9, 1, 0.9, 0.1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new QLearningAgent(new LineEnvironment(), STATES, START, 0.5, 0.9, 0.1, 0.9, 0.2, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new QLearningAgent(new LineEnvironment(), new Position[]{START, START}, START,
                        0.5, 0.9, 1, 0.9, 0.1, 1));

        Environment unknownState = new Environment() {
            @Override
            public Transition step(Position state, Action action) {
                return new Transition(new Position(99, 99), 0.0, false);
            }

            @Override
            public boolean isTerminal(Position state) {
                return false;
            }
        };
        assertThrows(IllegalStateException.class, () -> agent(unknownState, 1L).train(1, 1));
    }

    @Test
    void resultArraysAreDefensiveCopies() {
        QLearningResult result = agent(new LineEnvironment(), 19L).train(100, 8);
        double[][] qValues = result.qValues();
        int[][] visits = result.visits();
        double[] returns = result.episodeReturns();
        Position[] path = result.greedyPath();
        double originalQ = result.qValues()[0][Action.RIGHT.ordinal()];

        qValues[0][Action.RIGHT.ordinal()] = 999;
        visits[0][Action.RIGHT.ordinal()] = 999;
        returns[0] = 999;
        path[0] = new Position(99, 99);

        assertEquals(originalQ, result.qValues()[0][Action.RIGHT.ordinal()]);
        assertNotEquals(999, result.visits()[0][Action.RIGHT.ordinal()]);
        assertNotEquals(999, result.episodeReturns()[0]);
        assertNotEquals(new Position(99, 99), result.greedyPath()[0]);
    }

    private static QLearningAgent agent(Environment environment, long seed) {
        return new QLearningAgent(environment, STATES, START,
                1.0, 0.9, 1.0, 1.0, 1.0, seed);
    }

    private static void assertMatrixEquals(double[][] expected, double[][] actual) {
        assertEquals(expected.length, actual.length);
        for (int i = 0; i < expected.length; i++) assertArrayEquals(expected[i], actual[i]);
    }

    private static void assertMatrixEquals(int[][] expected, int[][] actual) {
        assertEquals(expected.length, actual.length);
        for (int i = 0; i < expected.length; i++) assertArrayEquals(expected[i], actual[i]);
    }

    private static final class LineEnvironment implements Environment {
        @Override
        public Transition step(Position state, Action action) {
            if (isTerminal(state)) return new Transition(state, 0.0, true);
            if (state.equals(START) && action == Action.RIGHT) {
                return new Transition(GOAL, 10.0, true);
            }
            return new Transition(state, -1.0, false);
        }

        @Override
        public boolean isTerminal(Position state) {
            return GOAL.equals(state);
        }
    }
}
