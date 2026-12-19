package pavlov24.presentation;

import pavlov24.core.Maze;
import pavlov24.core.Position;

/** Печатает лабиринт эмодзи-символами и выделяет найденный маршрут. */
public final class MazePrinter {
    private MazePrinter() { }

    /** Выводит лабиринт без выделенного маршрута. */
    public static void print(Maze maze) {
        if (maze == null) throw new IllegalArgumentException("Лабиринт не должен быть null");
        render(maze, new boolean[maze.rowCount()][maze.columnCount()]);
    }

    /** Выводит лабиринт; клетки кратчайшего пути обозначаются звёздочками. */
    public static void printWithPath(Maze maze, Position[] path) {
        if (maze == null) throw new IllegalArgumentException("Лабиринт не должен быть null");
        if (path == null) throw new IllegalArgumentException("Путь не должен быть null");

        boolean[][] onPath = new boolean[maze.rowCount()][maze.columnCount()];
        for (Position position : path) {
            if (position == null || !maze.isOpen(position.x(), position.y())) {
                throw new IllegalArgumentException("Путь содержит координату вне прохода лабиринта");
            }
            onPath[position.y()][position.x()] = true;
        }

        render(maze, onPath);
    }

    private static void render(Maze maze, boolean[][] onPath) {
        if (maze == null) throw new IllegalArgumentException("Лабиринт не должен быть null");
        String[] rows = maze.toRows();
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                char cell = rows[y].charAt(x);
                if (cell == '.' && onPath[y][x]) {
                    System.out.print("⭐");
                    continue;
                }
                switch (cell) {
                    case '#' -> System.out.print("\uD83D\uDFEB");
                    case 'S' -> System.out.print("\uD83D\uDD37");
                    case 'G' -> System.out.print("\uD83D\uDCCD");
                    case '.' -> System.out.print("⬜️");
                    default -> throw new IllegalStateException("Неизвестный символ лабиринта: " + cell);
                }
            }
            System.out.println();
        }
    }
}
