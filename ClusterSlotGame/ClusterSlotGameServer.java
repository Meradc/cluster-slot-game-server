import engine.*;
import model.Point;
import model.Symbol;
import ui.GridPrinter;
import ui.JsonResponseBuilder;
import java.util.List;
import java.util.Set;
import java.util.*;

public class ClusterSlotGameServer {

    // Spelkonstanter
    private static final int ROWS = 8;
    private static final int COLS = 8;
    private static final int BET = 10;
    private static final int MIN_CLUSTER_SIZE = 6;
    private static final double BLOCKER_PROB = 0.10;
    private static final double WR_PROB = 0.11;

    private static final Map<Symbol, int[]> PAYOUT_TABLE = Map.of(
            Symbol.H1, new int[]{5, 6, 7, 8, 10},
            Symbol.H2, new int[]{4, 5, 6, 7, 9},
            Symbol.H3, new int[]{4, 5, 6, 7, 9},
            Symbol.H4, new int[]{3, 4, 5, 6, 7},
            Symbol.L5, new int[]{1, 2, 3, 4, 5},
            Symbol.L6, new int[]{1, 2, 3, 4, 5},
            Symbol.L7, new int[]{1, 2, 3, 4, 5},
            Symbol.L8, new int[]{1, 2, 3, 4, 5}
    );

    private static final Map<Symbol, Integer> BASE_WEIGHTS = Map.of(
            Symbol.H1, 100,
            Symbol.H2, 100,
            Symbol.H3, 100,
            Symbol.H4, 100,
            Symbol.L5, 100,
            Symbol.L6, 100,
            Symbol.L7, 100,
            Symbol.L8, 100,
            Symbol.WR, 100,
            Symbol.BLOCKER, 100
    );

    private static final Map<Symbol, Integer> REFILL_WEIGHTS = Map.of(
            Symbol.H1, 100,
            Symbol.H2, 100,
            Symbol.H3, 100,
            Symbol.H4, 100,
            Symbol.L5, 100,
            Symbol.L6, 100,
            Symbol.L7, 100,
            Symbol.L8, 100,
            Symbol.WR, 100
    );

    private static final Random random = new Random();

    public static void main(String[] args) {
        simulateGameRound();
        runRTPAnalysis(100000);
    }

    public static void simulateGameRound() {
        GridGenerator generator = new GridGenerator(ROWS, COLS);
        ClusterFinder finder = new ClusterFinder(MIN_CLUSTER_SIZE);
        AvalancheEngine avalanche = new AvalancheEngine();
        PayoutCalculator payoutCalc = new PayoutCalculator(PAYOUT_TABLE);
        GambleEngine gamble = new GambleEngine();
        GridPrinter printer = new GridPrinter();
        JsonResponseBuilder jsonBuilder = new JsonResponseBuilder();

        Symbol[][] grid = generator.generateGrid(BASE_WEIGHTS, BLOCKER_PROB, WR_PROB);
        double totalWin = 0;

        System.out.println("=== INITIAL GRID ===");
        printer.print(grid);

        int round = 1;
        while (true) {
            List<Set<Point>> clusters = finder.findClusters(grid);
            if (clusters.isEmpty()) break;

            System.out.printf("\n=== ROUND %d ===\n", round++);
            System.out.printf("Found %d winning cluster(s)\n", clusters.size());

            double roundWin = 0;
            for (int i = 0; i < clusters.size(); i++) {
                Set<Point> cluster = clusters.get(i);
                Symbol symbol = finder.getClusterSymbol(grid, cluster);
                int payout = payoutCalc.getPayout(symbol, cluster.size());
                roundWin += payout;
                System.out.printf("Cluster %d: %d %s symbols (%d credits)\n", i + 1, cluster.size(), symbol, payout);
            }

            totalWin += roundWin;

            avalanche.destroy(grid, clusters);
            System.out.println("\nAfter destruction:");
            printer.print(grid);

            avalanche.apply(grid);
            System.out.println("\nAfter avalanche:");
            printer.print(grid);

            generator.refill(grid, REFILL_WEIGHTS);
            System.out.println("\nAfter refill:");
            printer.print(grid);
        }

        if (totalWin > 0) {
            System.out.printf("\nTotal win before gamble: %.0f credits\n", totalWin);
            boolean gambleSuccess = gamble.gamble();
            double finalWin = gambleSuccess ? totalWin * 2 : 0;
            System.out.println("Gamble result: " + (gambleSuccess ? "WON" : "LOST"));
            System.out.printf("Final win: %.0f credits\n", finalWin);

            Map<String, Object> json = jsonBuilder.build(grid, totalWin, finalWin, gambleSuccess);
            System.out.println("\nJSON Response:");
            System.out.println(jsonBuilder.toJson(json));
        } else {
            System.out.println("\nNo wins this round.");
        }
    }

    public static void runRTPAnalysis(int rounds) {
        double totalWin = 0;
        int winRounds = 0;
        int maxWin = 0;

        System.out.printf("\nRunning RTP analysis with %,d rounds...\n", rounds);

        for (int i = 0; i < rounds; i++) {
            if (i > 0 && i % (rounds / 10) == 0) {
                System.out.printf("%d%% completed...\n", (i * 100) / rounds);
            }

            double win = simulateRTP();
            totalWin += win;
            if (win > 0) winRounds++;
            if (win > maxWin) maxWin = (int) win;
        }

        double rtp = (totalWin / (rounds * BET)) * 100;
        System.out.println("\nRTP Analysis Results:");
        System.out.printf("Total bets: %,d credits\n", rounds * BET);
        System.out.printf("Total wins: %,d credits\n", (int) totalWin);
        System.out.printf("RTP: %.2f%%\n", rtp);
        System.out.printf("Win frequency: %.1f%%\n", (winRounds * 100.0 / rounds));
        System.out.printf("Max win in single round: %d credits\n", maxWin);
    }

    public static double simulateRTP() {
        GridGenerator generator = new GridGenerator(ROWS, COLS);
        ClusterFinder finder = new ClusterFinder(MIN_CLUSTER_SIZE);
        AvalancheEngine avalanche = new AvalancheEngine();
        PayoutCalculator payoutCalc = new PayoutCalculator(PAYOUT_TABLE);
        GambleEngine gamble = new GambleEngine();

        Symbol[][] grid = generator.generateGrid(BASE_WEIGHTS, BLOCKER_PROB, WR_PROB);
        double totalWin = 0;

        while (true) {
            List<Set<Point>> clusters = finder.findClusters(grid);
            if (clusters.isEmpty()) break;

            for (Set<Point> cluster : clusters) {
                Symbol symbol = finder.getClusterSymbol(grid, cluster);
                totalWin += payoutCalc.getPayout(symbol, cluster.size());
            }

            avalanche.destroy(grid, clusters);
            avalanche.apply(grid);
            generator.refill(grid, REFILL_WEIGHTS);
        }

        if (totalWin > 0 && gamble.gamble()) {
            totalWin *= 2;
        }

        return totalWin;
    }
}
