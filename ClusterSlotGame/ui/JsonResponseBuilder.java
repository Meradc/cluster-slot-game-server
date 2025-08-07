package ui;

import model.Symbol;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class JsonResponseBuilder {
    public Map<String, Object> build(Symbol[][] grid, double totalWin, double finalWin, boolean gambleSuccess) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("finalWin", finalWin);
        response.put("totalWinBeforeGamble", totalWin);
        response.put("gambleResult", gambleSuccess ? "WON" : "LOST");
        response.put("grid", formatGrid(grid));
        response.put("timestamp", LocalDateTime.now().toString());
        return response;
    }

    private List<List<String>> formatGrid(Symbol[][] grid) {
        return Arrays.stream(grid)
                .map(row -> Arrays.stream(row)
                        .map(s -> s == null ? "EMPTY" : s.name())
                        .collect(Collectors.toList()))
                .collect(Collectors.toList());
    }

    public String toJson(Map<String, Object> data) {
        return data.entrySet().stream()
                .map(e -> String.format("\"%s\":%s",
                        e.getKey(),
                        e.getValue() instanceof String ? "\"" + e.getValue() + "\"" : e.getValue()))
                .collect(Collectors.joining(",", "{", "}"));
    }
}
