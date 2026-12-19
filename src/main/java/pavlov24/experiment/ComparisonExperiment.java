package pavlov24.experiment;

import pavlov24.core.Maze;
import pavlov24.core.MazeGenerator;
import pavlov24.graph.BfsResult;
import pavlov24.graph.BreadthFirstSearch;
import pavlov24.graph.MazeGraphAdapter;
import pavlov24.planning.QLearningAgent;
import pavlov24.planning.QLearningResult;
import pavlov24.planning.ValueIteration;
import pavlov24.planning.ValueIterationResult;

import java.util.Locale;

/**
 * Запускает BFS, Value Iteration и Q-learning на лабиринтах с разными seed
 * и печатает markdown-таблицы для README.
 *
 * <p>Метрики:
 * <ul>
 *   <li>длина пути — число шагов от старта до цели в найденном маршруте (-1, если пути нет);</li>
 *   <li>шаги обучения — извлечённые вершины BFS / обновления состояний в Value Iteration /
 *       шаги агента в среде при Q-learning;</li>
 *   <li>доля успешных эпизодов — для Q-learning эпизоды обучения, дошедшие до цели;
 *       у BFS и Value Iteration эпизодов нет, поэтому это 100%, если путь найден.</li>
 * </ul>
 */
public final class ComparisonExperiment {

    private static final int ROWS = 10;
    private static final int COLUMNS = 10;
    private static final long[] SEEDS = {1, 2, 3, 4, 5, 6, 7, 8};

    private static final double GAMMA = 0.95;
    private static final double VI_TOLERANCE = 1e-6;
    private static final int VI_MAX_SWEEPS = 10_000;

    private static final double ALPHA = 0.5;
    private static final double EPSILON = 1.0;
    private static final double EPSILON_DECAY = 0.995;
    private static final double MIN_EPSILON = 0.05;
    private static final int EPISODES = 2_000;
    private static final int MAX_STEPS_PER_EPISODE = 300;

    private ComparisonExperiment() { }

    private record Row(long seed, String algorithm, int pathLength, long steps, double successRate) { }

    public static void main(String[] args) {
        Row[][] rows = new Row[SEEDS.length][];
        for (int i = 0; i < SEEDS.length; i++) rows[i] = runSeed(SEEDS[i]);

        System.out.printf(Locale.ROOT,
                "Лабиринт %dx%d логических клеток, Q-learning: %d эпизодов, не более %d шагов в эпизоде%n%n",
                ROWS, COLUMNS, EPISODES, MAX_STEPS_PER_EPISODE);
        printPerSeed(rows);
        System.out.println();
        printAverages(rows);
    }

    private static Row[] runSeed(long seed) {
        Maze maze = MazeGenerator.generate(ROWS, COLUMNS, seed);

        MazeGraphAdapter graph = new MazeGraphAdapter(maze);
        BfsResult bfs = BreadthFirstSearch.findPath(
                graph.graph(), graph.idOf(maze.start()), graph.idOf(maze.goal()));

        ValueIterationResult vi = new ValueIteration(maze, GAMMA, VI_TOLERANCE, VI_MAX_SWEEPS).solve();

        QLearningAgent agent = new QLearningAgent(
                maze, maze.states(), maze.start(),
                ALPHA, GAMMA, EPSILON, EPSILON_DECAY, MIN_EPSILON, seed);
        QLearningResult q = agent.train(EPISODES, MAX_STEPS_PER_EPISODE);

        return new Row[]{
                new Row(seed, "BFS", bfs.pathLength(), bfs.visitedVertices(), bfs.found() ? 1.0 : 0.0),
                new Row(seed, "Value Iteration", vi.pathLength(), vi.updates(), vi.pathLength() >= 0 ? 1.0 : 0.0),
                new Row(seed, "Q-learning", q.pathLength(), q.totalSteps(),
                        (double) q.successfulEpisodes() / q.episodes())
        };
    }

    private static void printPerSeed(Row[][] rows) {
        System.out.println("| Seed | Алгоритм | Длина пути | Шаги обучения | Доля успешных эпизодов |");
        System.out.println("|---|---|---|---|---|");
        for (Row[] seedRows : rows) {
            for (Row r : seedRows) {
                System.out.printf(Locale.ROOT, "| %d | %s | %s | %d | %.1f%% |%n",
                        r.seed(), r.algorithm(), pathText(r.pathLength()), r.steps(), r.successRate() * 100);
            }
        }
    }

    private static void printAverages(Row[][] rows) {
        System.out.println("| Алгоритм | Средняя длина пути | Средние шаги обучения | Средняя доля успешных эпизодов | Путь найден |");
        System.out.println("|---|---|---|---|---|");
        int algorithms = rows[0].length;
        for (int a = 0; a < algorithms; a++) {
            double pathSum = 0;
            double stepsSum = 0;
            double rateSum = 0;
            int found = 0;
            for (Row[] seedRows : rows) {
                Row r = seedRows[a];
                stepsSum += r.steps();
                rateSum += r.successRate();
                if (r.pathLength() >= 0) {
                    pathSum += r.pathLength();
                    found++;
                }
            }
            int n = rows.length;
            System.out.printf(Locale.ROOT, "| %s | %s | %.0f | %.1f%% | %d/%d |%n",
                    rows[0][a].algorithm(),
                    found == 0 ? "-" : String.format(Locale.ROOT, "%.1f", pathSum / found),
                    stepsSum / n, rateSum / n * 100, found, n);
        }
    }

    private static String pathText(int length) {
        return length < 0 ? "не найден" : String.valueOf(length);
    }
}
