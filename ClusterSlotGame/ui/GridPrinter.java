package ui;

import model.Symbol;

public class GridPrinter {
    public void print(Symbol[][] grid) {
        for (Symbol[] row : grid) {
            for (Symbol cell : row) {
                System.out.printf("%-6s", cell == null ? "EMPTY" : cell.name());
            }
            System.out.println();
        }
    }
}
