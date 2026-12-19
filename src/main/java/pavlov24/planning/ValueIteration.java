package pavlov24.planning;

import pavlov24.core.Action;
import pavlov24.core.Maze;
import pavlov24.core.Position;
import pavlov24.core.Transition;

/**
 * Строит жадную политику по известной модели среды методом Value Iteration.
 * В отличие от Q-learning, для каждого действия здесь доступны переходы Maze.
 */
public final class ValueIteration {
    private final Maze maze;
    private final double gamma;
    private final double tolerance;
    private final int maxSweeps;

    public ValueIteration(Maze maze, double gamma, double tolerance, int maxSweeps) {
        if (maze == null) throw new IllegalArgumentException("Лабиринт не должен быть null");
        if (gamma < 0.0 || gamma >= 1.0) {
            throw new IllegalArgumentException("gamma должен быть в диапазоне [0, 1)");
        }
        if (tolerance <= 0.0) throw new IllegalArgumentException("Порог сходимости должен быть положительным");
        if (maxSweeps <= 0) throw new IllegalArgumentException("Число проходов должно быть положительным");
        this.maze = maze;
        this.gamma = gamma;
        this.tolerance = tolerance;
        this.maxSweeps = maxSweeps;
    }

    /** Вычисляет V(s) до сходимости, затем строит политику и проходит по ней от старта. */
    public ValueIterationResult solve() {
        int stateCount = maze.stateCount();
        int goalId = maze.idOf(maze.goal());
        // Начинаем с V(s)=0 для всех состояний. Ценность цели всегда остаётся нулевой.
        double[] values = new double[stateCount];
        // В этот массив записывается следующий полный слой значений.
        double[] nextValues = new double[stateCount];
        long updates = 0;
        int sweeps = 0;
        boolean converged = false;

        while (sweeps < maxSweeps) {
            // delta показывает максимальное изменение V за текущий проход.
            double delta = 0.0;
            sweeps++;

            for (int stateId = 0; stateId < stateCount; stateId++) {
                if (stateId == goalId) {
                    // После попадания в цель эпизод завершён: будущей награды нет.
                    nextValues[stateId] = 0.0;
                    continue;
                }

                Position state = maze.stateAt(stateId);
                double bestValue = Double.NEGATIVE_INFINITY;
                for (Action action : Action.values()) {
                    // Maze знает точную модель: следующее состояние и награду.
                    Transition transition = maze.step(state, action);
                    int nextId = maze.idOf(transition.nextState());
                    // Терминальный переход не продолжает bootstrap через V(goal).
                    double futureValue = transition.terminal() ? 0.0 : values[nextId];
                    // Bellman optimality update: пробуем действие и оставляем лучшее.
                    double candidate = transition.reward() + gamma * futureValue;
                    bestValue = Math.max(bestValue, candidate);
                }

                nextValues[stateId] = bestValue;
                delta = Math.max(delta, Math.abs(bestValue - values[stateId]));
                updates++;
            }

            // Меняем массивы местами только после полного прохода: все состояния
            // этого sweep используют один и тот же предыдущий набор values.
            double[] previousValues = values;
            values = nextValues;
            nextValues = previousValues;

            if (delta < tolerance) {
                converged = true;
                break;
            }
        }

        // Значения уже рассчитаны; теперь выбираем действие с лучшим Bellman target.
        Action[] policy = buildGreedyPolicy(values, goalId);
        // Применяем политику от S до G, отдельно защищаясь от возможного цикла.
        Position[] path = followPolicy(policy, goalId);
        return new ValueIterationResult(values, policy, path, sweeps, updates, converged);
    }

    /** Для каждого состояния выбирает argmax_a [r + gamma * V(s')]. */
    private Action[] buildGreedyPolicy(double[] values, int goalId) {
        Action[] policy = new Action[values.length];
        for (int stateId = 0; stateId < values.length; stateId++) {
            if (stateId == goalId) continue;

            Position state = maze.stateAt(stateId);
            double bestValue = Double.NEGATIVE_INFINITY;
            for (Action action : Action.values()) {
                Transition transition = maze.step(state, action);
                int nextId = maze.idOf(transition.nextState());
                double futureValue = transition.terminal() ? 0.0 : values[nextId];
                double candidate = transition.reward() + gamma * futureValue;
                // При равенстве остаётся первое действие в порядке enum Action.
                if (candidate > bestValue) {
                    bestValue = candidate;
                    policy[stateId] = action;
                }
            }
        }
        return policy;
    }

    /**
     * Восстанавливает маршрут по детерминированной политике. Повтор состояния
     * означает цикл; пустой массив сообщает, что политика пока не ведёт к цели.
     */
    private Position[] followPolicy(Action[] policy, int goalId) {
        Position[] path = new Position[maze.stateCount() + 1];
        boolean[] seen = new boolean[maze.stateCount()];
        int stateId = maze.idOf(maze.start());
        int length = 0;

        while (length < path.length) {
            if (seen[stateId]) return new Position[0];
            seen[stateId] = true;
            path[length++] = maze.stateAt(stateId);
            if (stateId == goalId) {
                Position[] result = new Position[length];
                System.arraycopy(path, 0, result, 0, length);
                return result;
            }

            Action action = policy[stateId];
            if (action == null) return new Position[0];
            Transition transition = maze.step(maze.stateAt(stateId), action);
            stateId = maze.idOf(transition.nextState());
        }
        return new Position[0];
    }
}
