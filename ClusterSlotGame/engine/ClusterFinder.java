package engine;

import model.Symbol;
import model.Point;

import java.util.*;

public class ClusterFinder {
    private final int minClusterSize;

    public ClusterFinder(int minClusterSize) {
        this.minClusterSize = minClusterSize;
    }

    public List<Set<Point>> findClusters(Symbol[][] grid) {
        int rows = grid.length;
        int cols = grid[0].length;
        boolean[][] visited = new boolean[rows][cols];
        List<Set<Point>> clusters = new ArrayList<>();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!visited[r][c] && grid[r][c] != null && grid[r][c] != Symbol.BLOCKER) {
                    Set<Point> cluster = new HashSet<>();
                    dfs(grid, r, c, grid[r][c], visited, cluster);
                    if (cluster.size() >= minClusterSize) {
                        cluster.forEach(p -> visited[p.r][p.c] = true);
                        clusters.add(cluster);
                    }
                }
            }
        }

        return clusters;
    }

    private void dfs(Symbol[][] grid, int r, int c, Symbol target, boolean[][] visited, Set<Point> cluster) {
        int rows = grid.length;
        int cols = grid[0].length;

        if (r < 0 || r >= rows || c < 0 || c >= cols || visited[r][c]) return;
        Symbol current = grid[r][c];
        if (current == null || current == Symbol.BLOCKER) return;
        if (current != target && current != Symbol.WR && target != Symbol.WR) return;

        visited[r][c] = true;
        cluster.add(new Point(r, c));

        dfs(grid, r + 1, c, target, visited, cluster);
        dfs(grid, r - 1, c, target, visited, cluster);
        dfs(grid, r, c + 1, target, visited, cluster);
        dfs(grid, r, c - 1, target, visited, cluster);
    }

    public Symbol getClusterSymbol(Symbol[][] grid, Set<Point> cluster) {
        for (Point p : cluster) {
            Symbol s = grid[p.r][p.c];
            if (s != Symbol.WR) return s;
        }
        return Symbol.WR;
    }
}
