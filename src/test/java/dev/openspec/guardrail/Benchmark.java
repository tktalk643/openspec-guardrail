package dev.openspec.guardrail;

import dev.openspec.guardrail.Model.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Runs the labelled cases and renders a Markdown report. */
final class Benchmark {
    static String run(List<Rule> rules) throws IOException {
        Map<String, int[]> score = new LinkedHashMap<>(); // TP, FP, TN, FN
        StringBuilder detail = new StringBuilder("| Case | Rule | Expected | Actual | Result |\n|---|---|---|---|---|\n");
        for (String row : Files.readAllLines(Path.of("src/test/resources/cases.tsv"))) {
            String[] f = row.split("\t", -1);
            Rule rule = rules.stream().filter(r -> r.id().equals(f[1])).findFirst().orElseThrow();
            Change change = new Change(f[0], "test", Map.of(f[3], f[4].replace("\\n", "\n")), f[5],
                f[6].isEmpty() ? List.of() : List.of(f[6]));
            boolean expected = f[2].equals("1");
            boolean actual = !Evaluators.ALL.get(rule.evaluator()).apply(rule, change).isEmpty();
            score.computeIfAbsent(f[1], k -> new int[4])[actual ? (expected ? 0 : 1) : (expected ? 3 : 2)]++;
            detail.append("| %s | %s | %s | %s | %s |%n".formatted(f[0], f[1], label(expected), label(actual),
                expected == actual ? "pass" : expected ? "**missed**" : "**false alarm**"));
        }
        StringBuilder table = new StringBuilder("| Rule | TP | FP | TN | FN | Accuracy |\n|---|---|---|---|---|---|\n");
        List<String> names = new ArrayList<>(), values = new ArrayList<>();
        score.forEach((id, s) -> {
            long pct = Math.round(100.0 * (s[0] + s[2]) / (s[0] + s[1] + s[2] + s[3]));
            table.append("| %s | %d | %d | %d | %d | %d%% |%n".formatted(id, s[0], s[1], s[2], s[3], pct));
            names.add("\"" + id + "\"");
            values.add(String.valueOf(pct));
        });
        return "# Test results\n\nSmall hand-written cases, including known weak spots. Not a measure of real-world accuracy.\n\n"
            + table + "\n```mermaid\nxychart-beta\n  title \"Accuracy by rule (%)\"\n  x-axis [" + String.join(", ", names)
            + "]\n  y-axis \"Accuracy\" 0 --> 100\n  bar [" + String.join(", ", values) + "]\n```\n\n" + detail;
    }

    private static String label(boolean violation) { return violation ? "violation" : "clean"; }
}
