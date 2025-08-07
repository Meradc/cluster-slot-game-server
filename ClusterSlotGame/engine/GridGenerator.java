package engine;

import model.Symbol;

import java.util.Map;
import java.util.Random;

public class GridGenerator {
    private static final Random random = new Random();
    private final int rows, cols;

    public GridGenerator(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
    }

    public Symbol[][] generateGrid(Map<Symbol, Integer> baseWeights, double blockerProb, double wrProb) {
        Symbol[][] grid = new Symbol[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                double rand = random.nextDouble();
                if (rand < blockerProb) grid[r][c] = Symbol.BLOCKER;
                else if (rand < blockerProb + wrProb) grid[r][c] = Symbol.WR;
                else grid[r][c] = getWeightedSymbol(baseWeights);
            }
        }
        return grid;
    }

    public void refill(Symbol[][] grid, Map<Symbol, Integer> refillWeights) {
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[0].length; c++) {
                if (grid[r][c] == null) {
                    grid[r][c] = getWeightedSymbol(refillWeights);
                }
            }
        }
    }

    private Symbol getWeightedSymbol(Map<Symbol, Integer> weights) {
        int total = weights.values().stream().mapToInt(i -> i).sum();
        int rand = random.nextInt(total);
        int sum = 0;
        for (Map.Entry<Symbol, Integer> entry : weights.entrySet()) {
            sum += entry.getValue();
            if (rand < sum) return entry.getKey();
        }
        return Symbol.L5;
    }
}
