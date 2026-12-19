package pavlov24.core;

import java.util.Arrays;
import java.util.Random;

public class MazeGenerator {

    public static Maze generate(int logicalRows, int logicalColumns, long seed) {
        if (logicalRows <= 0 || logicalColumns <= 0 || (logicalRows == 1 && logicalColumns == 1)) {
            throw new IllegalArgumentException("Maze must contain at least two logical cells");
        }

        int height = 2 * logicalRows + 1;
        int width = 2 * logicalColumns + 1;
        char[][] grid = new char[height][width];

        for (int i = 0; i < height; i++) {
            Arrays.fill(grid[i], '#');
        }

        boolean[][] visited = new boolean[height][width];
        int[] stack = new int[logicalRows * logicalColumns];
        int stackSize = 0;
        Random random = new Random(seed);
        visited[0][0] = true;
        grid[0][0] = '#';

        stack[stackSize++] = 0;

        while (stackSize > 0) {
            int currentId = stack[stackSize - 1];
            int currentRow = currentId / logicalColumns;
            int currentColumn = currentId % logicalColumns;
            int[] candidates = new int[4];
            int candidatesCount = 0;
            for (Action action : Action.values()) {
                int nr = currentRow + action.dy();
                int nc = currentColumn + action.dx();

                if (nr >= 0 && nr < logicalRows
                        && nc >= 0
                        && nc < logicalColumns
                        && !visited[nr][nc]
                ) {
                    candidates[candidatesCount++] = nr * logicalColumns + nc;
                }
            }

            if (candidatesCount == 0) {
                stackSize--;
                continue;
            }

            int nextId = candidates[random.nextInt(candidatesCount)];
            int nextRow = nextId / logicalColumns;
            int nextColumn = nextId % logicalColumns;
            visited[nextRow][nextColumn] = true;
            int currentGridRow = 2 * currentRow + 1;
            int currentGridColumn = 2 * currentColumn + 1;
            int nextGridRow = 2 * nextRow + 1;
            int nextGridColumn = 2 * nextColumn + 1;
            grid[(currentGridRow + nextGridRow) / 2][(currentGridColumn + nextGridColumn) / 2] = '.';
            grid[nextGridRow][nextGridColumn] = '.';
            stack[stackSize++] = nextId;
        }

        grid[1][1] = 'S';
        grid[height - 2][width - 2] = 'G';
        String[] rows = new String[height];
        for (int r = 0; r < height; r++) {
            rows[r] = new String(grid[r]);
        }
        return new Maze(rows);
    }

}
