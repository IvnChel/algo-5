package pavlov24.planning;

import pavlov24.core.Action;
import pavlov24.core.Position;

/**
 * Неизменяемый снимок, который {@link QLearningAgent} возвращает после обучения.
 *
 * <p>Здесь собраны и выученные оценки действий, и статистика опыта: счётчик
 * посещений пары «состояние — действие», суммарная награда каждого эпизода,
 * количество успешных эпизодов и число всех взаимодействий со средой. Жадный
 * маршрут строится после обучения выбором лучшего действия по таблице Q.</p>
 *
 * <p>Массивы копируются при создании результата и при каждом публичном чтении.
 * Поэтому изменение полученной студентом матрицы не меняет снимок и не затрагивает
 * внутреннее состояние обученного агента.</p>
 */
public final class QLearningResult {
    /** Выученные значения Q[stateId][action.ordinal()]. */
    private final double[][] qValues;
    /** Число раз, которое выбиралось каждое действие в каждом состоянии. */
    private final int[][] visits;
    /** Суммарная награда отдельно для каждого эпизода этого вызова train. */
    private final double[] episodeReturns;
    /** Сколько эпизодов завершилось переходом в терминальное состояние. */
    private final int successfulEpisodes;
    /** Сколько раз агент выполнил действие и получил переход от среды. */
    private final long totalSteps;
    /** Маршрут при жадном использовании Q; пустой массив означает цикл/срыв. */
    private final Position[] greedyPath;

    /** Создаёт снимок, отделяя его массивы от массивов агента. */
    QLearningResult(double[][] qValues, int[][] visits, double[] episodeReturns,
                    int successfulEpisodes, long totalSteps, Position[] greedyPath) {
        // Снимок не хранит ссылки на изменяемые массивы агента.
        this.qValues = copy(qValues);
        this.visits = copy(visits);
        this.episodeReturns = episodeReturns.clone();
        this.successfulEpisodes = successfulEpisodes;
        this.totalSteps = totalSteps;
        this.greedyPath = greedyPath.clone();
    }

    /**
     * Возвращает копию Q(s,a): первая координата — ID состояния,
     * вторая — {@link Action#ordinal()}.
     */
    public double[][] qValues() {
        return copy(qValues);
    }

    /** Возвращает копию счётчиков выполнений каждой пары «состояние — действие». */
    public int[][] visits() {
        return copy(visits);
    }

    /** Возвращает копию суммарных наград; индекс массива — номер эпизода. */
    public double[] episodeReturns() {
        return episodeReturns.clone();
    }

    /** Число эпизодов, результаты которых содержит этот снимок. */
    public int episodes() {
        return episodeReturns.length;
    }

    /** Число эпизодов, завершившихся достижением цели. */
    public int successfulEpisodes() {
        return successfulEpisodes;
    }

    /** Число переходов среды, наблюдавшихся за время обучения. */
    public long totalSteps() {
        return totalSteps;
    }

    /**
     * Возвращает копию маршрута, полученного жадным выбором действий по Q.
     * Пустой массив означает, что политика зациклилась или не достигла терминального состояния.
     */
    public Position[] greedyPath() {
        return greedyPath.clone();
    }

    /** Возвращает число переходов в маршруте или -1, если маршрута к цели нет. */
    public int pathLength() {
        return greedyPath.length == 0 ? -1 : greedyPath.length - 1;
    }

    /** Копирует матрицу оценок построчно. */
    private static double[][] copy(double[][] source) {
        double[][] result = new double[source.length][];
        for (int i = 0; i < source.length; i++) result[i] = source[i].clone();
        return result;
    }

    /** Копирует матрицу счётчиков построчно. */
    private static int[][] copy(int[][] source) {
        int[][] result = new int[source.length][];
        for (int i = 0; i < source.length; i++) result[i] = source[i].clone();
        return result;
    }
}
