package pavlov24.core;

public record Transition(Position nextState, double reward, boolean terminal) {
}
