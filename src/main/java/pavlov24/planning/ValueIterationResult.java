package pavlov24.planning;

import pavlov24.core.Action;
import pavlov24.core.Position;

/** Ценности состояний, жадная политика, найденный маршрут и статистика сходимости. */
public record ValueIterationResult(
        double[] values,
        Action[] policy,
        Position[] path,
        int sweeps,
        long updates,
        boolean converged
) {
    public ValueIterationResult {
        values = values.clone();
        policy = policy.clone();
        path = path.clone();
    }

    @Override
    public double[] values() { return values.clone(); }

    @Override
    public Action[] policy() { return policy.clone(); }

    @Override
    public Position[] path() { return path.clone(); }

    /** Длина маршрута в рёбрах; если политика зациклилась, возвращает -1. */
    public int pathLength() { return path.length == 0 ? -1 : path.length - 1; }
}
