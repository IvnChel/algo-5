package pavlov24.planning;

import pavlov24.core.Action;
import pavlov24.core.Environment;
import pavlov24.core.Position;
import pavlov24.core.Transition;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Табличный Q-learning для среды с конечным набором состояний и действий.
 *
 * <p>Агенту заранее известен список возможных состояний, чтобы выделить таблицы,
 * но не нужна модель переходов: результат действия он получает только вызовом
 * {@link Environment#step(Position, Action)}. Для лабиринта строка таблицы
 * соответствует клетке, а столбец — одному значению {@link Action}.</p>
 *
 * <p>Основная таблица хранит оценку ожидаемого возврата {@code Q(s,a)}. После
 * наблюдаемого перехода {@code s --a/reward--> s'} обновляется только выбранная
 * ячейка по формуле {@code Q(s,a) += alpha * (reward + gamma * max Q(s',*) - Q(s,a))}.
 * Если переход завершает эпизод, будущая оценка равна нулю.</p>
 *
 * <p>Действие выбирается ε-жадно: с вероятностью epsilon агент исследует среду,
 * а иначе выбирает действие с максимальной оценкой. При равных оценках выбор
 * случайный. После каждого эпизода epsilon умножается на epsilonDecay, но не
 * становится меньше minEpsilon. Переданный seed делает случайные выборы
 * воспроизводимыми.</p>
 *
 * <p>Повторные вызовы {@link #train(int, int)} продолжают обучение: значения Q,
 * счётчики посещений, epsilon и состояние генератора случайных чисел сохраняются.</p>
 */
public final class QLearningAgent {
    /** Порядок столбцов в таблицах совпадает с порядком значений enum Action. */
    private static final Action[] ACTIONS = Action.values();

    /** Среда сообщает награду, следующее состояние и факт завершения эпизода. */
    private final Environment environment;
    /** Перечень состояний, для которых выделены строки таблиц Q и visits. */
    private final Position[] states;
    /** Состояние, с которого начинается каждый эпизод обучения. */
    private final Position start;
    /** Быстрый перевод состояния из среды в номер строки таблицы. */
    private final Map<Position, Integer> stateIds;
    /** Скорость обучения α: насколько сильно новое наблюдение меняет Q(s,a). */
    private final double alpha;
    /** Коэффициент дисконтирования γ: вес будущих наград относительно текущей. */
    private final double gamma;
    /** Множитель, уменьшающий исследование после каждого эпизода. */
    private final double epsilonDecay;
    /** Нижний предел epsilon, сохраняющий небольшую долю исследования. */
    private final double minEpsilon;
    /** Генератор случайных чисел для ε-жадного выбора действий. */
    private final Random random;
    /** Таблица ожидаемых возвратов: qValues[stateId][action.ordinal()]. */
    private final double[][] qValues;
    /** Число выполнений каждой пары «состояние — действие». */
    private final int[][] visits;
    /** Текущая вероятность исследовательского, случайного действия. */
    private double epsilon;

    /**
     * Создаёт агента с нулевыми оценками Q и счётчиками посещений.
     *
     * @param environment среда, которая выполняет действие и возвращает переход
     * @param states все состояния, в которые может перейти среда
     * @param start начальное состояние каждого эпизода
     * @param alpha скорость обновления Q, от 0 до 1
     * @param gamma вес будущей оценки, от 0 до 1
     * @param epsilon начальная вероятность случайного исследования
     * @param epsilonDecay множитель epsilon после каждого эпизода
     * @param minEpsilon нижняя граница вероятности исследования
     * @param seed начальное значение генератора случайных чисел
     */
    public QLearningAgent(Environment environment, Position[] states, Position start,
                         double alpha, double gamma, double epsilon,
                         double epsilonDecay, double minEpsilon, long seed) {
        if (environment == null) throw new IllegalArgumentException("Среда не должна быть null");
        if (states == null || states.length == 0) {
            throw new IllegalArgumentException("Нужен непустой список состояний");
        }
        if (start == null) throw new IllegalArgumentException("Начальное состояние не должно быть null");
        requireRange("alpha", alpha, 0.0, 1.0);
        requireRange("gamma", gamma, 0.0, 1.0);
        requireRange("epsilon", epsilon, 0.0, 1.0);
        requireRange("epsilonDecay", epsilonDecay, 0.0, 1.0);
        requireRange("minEpsilon", minEpsilon, 0.0, 1.0);
        if (minEpsilon > epsilon) {
            throw new IllegalArgumentException("minEpsilon не может быть больше начального epsilon");
        }

        this.environment = environment;
        this.states = states.clone();
        this.start = start;
        this.alpha = alpha;
        this.gamma = gamma;
        this.epsilon = epsilon;
        this.epsilonDecay = epsilonDecay;
        this.minEpsilon = minEpsilon;
        this.random = new Random(seed);
        this.stateIds = new HashMap<>();
        for (int id = 0; id < this.states.length; id++) {
            Position state = this.states[id];
            if (state == null) throw new IllegalArgumentException("Состояние не должно быть null");
            if (stateIds.put(state, id) != null) {
                throw new IllegalArgumentException("Список содержит повторяющиеся состояния: " + state);
            }
        }
        if (!stateIds.containsKey(start)) {
            throw new IllegalArgumentException("Начального состояния нет в списке состояний");
        }
        this.qValues = new double[states.length][ACTIONS.length];
        this.visits = new int[states.length][ACTIONS.length];
    }

    /**
     * Продолжает обучение на заданном числе эпизодов. В начале каждого эпизода
     * агент возвращается в {@code start}; таблицы Q при этом не обнуляются.
     * Эпизод заканчивается при терминальном переходе или по достижении лимита
     * шагов. Во втором случае эпизод считается неуспешным, но обучение продолжается.
     *
     * @param episodes сколько новых эпизодов провести
     * @param maxStepsPerEpisode защита от бесконечного эпизода в среде без цели
     * @return снимок таблиц, статистики эпизодов и жадного маршрута после обучения
     */
    public QLearningResult train(int episodes, int maxStepsPerEpisode) {
        if (episodes <= 0) throw new IllegalArgumentException("Число эпизодов должно быть положительным");
        if (maxStepsPerEpisode <= 0) {
            throw new IllegalArgumentException("Лимит шагов эпизода должен быть положительным");
        }

        double[] episodeReturns = new double[episodes];
        int successfulEpisodes = 0;
        long totalSteps = 0;

        for (int episode = 0; episode < episodes; episode++) {
            Position state = start;
            double episodeReturn = 0.0;

            // Ограничение шагов гарантирует завершение даже при неудачных действиях.
            for (int step = 0; step < maxStepsPerEpisode && !environment.isTerminal(state); step++) {
                int stateId = idOf(state);
                int actionId = chooseAction(stateId);
                Transition transition = environment.step(state, ACTIONS[actionId]);
                if (transition == null || transition.nextState() == null) {
                    throw new IllegalStateException("Среда вернула пустой переход");
                }
                int nextId = idOf(transition.nextState());
                // У терминального состояния нет будущего эпизода и будущей награды.
                double futureValue = transition.terminal() ? 0.0 : max(qValues[nextId]);
                double target = transition.reward() + gamma * futureValue;

                // TD-обновление: исправляем оценку только выбранной пары (s, a).
                qValues[stateId][actionId] += alpha * (target - qValues[stateId][actionId]);
                visits[stateId][actionId]++;
                episodeReturn += transition.reward();
                totalSteps++;
                state = transition.nextState();

                if (transition.terminal()) {
                    successfulEpisodes++;
                    break;
                }
            }

            // Возврат — сумма фактически полученных наград в этом эпизоде.
            episodeReturns[episode] = episodeReturn;
            // Уменьшаем исследование, но оставляем minEpsilon для дальнейших проб.
            epsilon = Math.max(minEpsilon, epsilon * epsilonDecay);
        }

        return new QLearningResult(qValues, visits, episodeReturns, successfulEpisodes,
                totalSteps, greedyPath());
    }

    /**
     * Возвращает текущую вероятность случайного действия. Полезно наблюдать,
     * как исследование постепенно уступает использованию выученных оценок.
     * @return текущее epsilon после последнего завершённого эпизода
     */
    public double epsilon() {
        return epsilon;
    }

    /** Выбирает случайное действие для исследования или одно из лучших по Q. */
    private int chooseAction(int stateId) {
        // Исследование: пробуем действие, не обязательно лучшее по текущей таблице.
        if (random.nextDouble() < epsilon) return random.nextInt(ACTIONS.length);

        // Использование: выбираем максимум, но случайно разрешаем ничьи.
        double bestValue = max(qValues[stateId]);
        int[] ties = new int[ACTIONS.length];
        int tieCount = 0;
        for (int action = 0; action < ACTIONS.length; action++) {
            if (Double.compare(qValues[stateId][action], bestValue) == 0) {
                ties[tieCount++] = action;
            }
        }
        return ties[random.nextInt(tieCount)];
    }

    /**
     * Проходит по жадной политике после обучения и останавливается при цели
     * или повторном состоянии, чтобы не зациклиться.
     */
    private Position[] greedyPath() {
        Position[] path = new Position[states.length + 1];
        Set<Position> seen = new HashSet<>();
        Position state = start;
        int length = 0;

        while (!environment.isTerminal(state) && length < path.length) {
            if (!seen.add(state)) return new Position[0];
            path[length++] = state;
            // Для демонстрации результата обучение выключено: всегда выбирается argmax Q.
            int actionId = bestAction(idOf(state));
            Transition transition = environment.step(state, ACTIONS[actionId]);
            if (transition == null || transition.nextState() == null) return new Position[0];
            state = transition.nextState();
        }
        if (!environment.isTerminal(state)) return new Position[0];
        path[length++] = state;
        Position[] result = new Position[length];
        System.arraycopy(path, 0, result, 0, length);
        return result;
    }

    /** Возвращает первое действие с максимальным Q; при равенстве важен порядок enum. */
    private int bestAction(int stateId) {
        double bestValue = max(qValues[stateId]);
        for (int action = 0; action < ACTIONS.length; action++) {
            if (Double.compare(qValues[stateId][action], bestValue) == 0) return action;
        }
        throw new IllegalStateException("Не удалось выбрать действие");
    }

    /** Находит индекс состояния в таблицах либо сообщает об ошибке модели среды. */
    private int idOf(Position state) {
        Integer id = stateIds.get(state);
        if (id == null) throw new IllegalStateException("Среда перешла в неизвестное состояние: " + state);
        return id;
    }

    /** Вычисляет максимум среди оценок всех действий в одном состоянии. */
    private static double max(double[] values) {
        double result = Double.NEGATIVE_INFINITY;
        for (double value : values) result = Math.max(result, value);
        return result;
    }

    /** Проверяет параметр алгоритма на конечность и принадлежность закрытому диапазону. */
    private static void requireRange(String name, double value, double min, double max) {
        if (!Double.isFinite(value) || value < min || value > max) {
            throw new IllegalArgumentException(name + " должен быть в диапазоне [" + min + ", " + max + "]");
        }
    }
}
