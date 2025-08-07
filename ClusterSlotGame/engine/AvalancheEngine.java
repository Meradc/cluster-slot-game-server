package engine;

import model.Symbol;
import model.Point;

import java.util.List;
import java.util.Set;

public class AvalancheEngine {

    public void destroy(Symbol[][] grid, List<Set<Point>> clusters) {
        for (Set<Point> cluster : clusters) {
            for (Point p : cluster) {
                grid[p.r][p.c] = null;
                for (int[] dir : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                    int nr = p.r + dir[0];
                    int nc = p.c + dir[1];
                    if (inBounds(grid, nr, nc) && grid[nr][nc] == Symbol.BLOCKER) {
                        grid[nr][nc] = null;
                    }
                }
            }
        }
    }

    public void apply(Symbol[][] grid) {
        int rows = grid.length;
        int cols = grid[0].length;

        for (int c = 0; c < cols; c++) {
            int empty = rows - 1;
            for (int r = rows - 1; r >= 0; r--) {
                if (grid[r][c] != null) {
                    grid[empty][c] = grid[r][c];
                    if (empty != r) grid[r][c] = null;
                    empty--;
                }
            }
        }
    }

    private boolean inBounds(Symbol[][] grid, int r, int c) {
        return r >= 0 && r < grid.length && c >= 0 && c < grid[0].length;
    }
}
