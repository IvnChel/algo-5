package pavlov24;

import pavlov24.core.Maze;
import pavlov24.core.MazeGenerator;
import pavlov24.graph.BfsResult;
import pavlov24.graph.BreadthFirstSearch;
import pavlov24.graph.MazeGraphAdapter;
import pavlov24.planning.QLearningAgent;
import pavlov24.planning.QLearningResult;
import pavlov24.planning.ValueIteration;
import pavlov24.planning.ValueIterationResult;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    public static void main(String[] args) {
        Maze maze = MazeGenerator.generate(10, 10, 777);
        MazeGraphAdapter mazeGraph = new MazeGraphAdapter(maze);
        int startId = mazeGraph.idOf(maze.start());
        int goalId = mazeGraph.idOf(maze.goal());
        BfsResult result = BreadthFirstSearch.findPath(mazeGraph.graph(), startId, goalId);

        System.out.println("Число вершин графа: " + mazeGraph.graph().vertexCount());
        if (!result.found()) {
            System.out.println("Путь до цели не найден.");
            return;
        }

        System.out.println("BFS: длина пути = " + result.pathLength()
                + ", извлечено вершин = " + result.visitedVertices());

        ValueIterationResult planning = new ValueIteration(maze, 0.95, 1e-6, 10_000).solve();
        System.out.println("Value Iteration: проходов = " + planning.sweeps()
                + ", обновлений = " + planning.updates()
                + ", сходимость = " + planning.converged()
                + ", длина маршрута = " + planning.pathLength());

        QLearningAgent agent = new QLearningAgent(
                maze, maze.states(), maze.start(),
                0.5, 0.95, 1.0, 0.995, 0.05, 777L);
        QLearningResult learning = agent.train(2_000, 300);
        System.out.println("Q-learning: успешных эпизодов = " + learning.successfulEpisodes()
                + " / " + learning.episodes()
                + ", шагов обучения = " + learning.totalSteps()
                + ", длина жадного маршрута = " + learning.pathLength()
                + ", epsilon = " + String.format(java.util.Locale.ROOT, "%.3f", agent.epsilon()));
    }
}
