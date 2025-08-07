package engine;

import model.Symbol;

import java.util.Map;

public class PayoutCalculator {
    private final Map<Symbol, int[]> payoutTable;

    public PayoutCalculator(Map<Symbol, int[]> payoutTable) {
        this.payoutTable = payoutTable;
    }

    public int getPayout(Symbol symbol, int clusterSize) {
        if (!payoutTable.containsKey(symbol)) return 0;
        int[] payouts = payoutTable.get(symbol);
        int tier =
            clusterSize >= 21 ? 4 :
            clusterSize >= 17 ? 3 :
            clusterSize >= 13 ? 2 :
            clusterSize >= 9 ? 1 :
            clusterSize >= 5 ? 0 : -1;
        return tier == -1 ? 0 : payouts[tier];
    }
}
