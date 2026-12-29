package dev.openspec.guardrail;

import dev.openspec.guardrail.Model.*;
import java.util.*;
import java.util.function.BiFunction;
import java.util.regex.Pattern;

/** Pure, deterministic checks. Text matching stands in for AST analysis. */
final class Evaluators {
    static final Map<String, BiFunction<Rule, Change, List<Evidence>>> ALL = Map.of(
        "logging", Evaluators::logging, "authz", Evaluators::authz, "modelRisk", Evaluators::modelRisk,
        "egress", Evaluators::egress, "testLinkage", Evaluators::testLinkage);

    private static final Pattern LOG = Pattern.compile("(?i)\\blog(ger)?\\.(info|warn|error)\\s*\\((.*)");
    private static final Pattern MAPPING = Pattern.compile("@(Get|Post|Put|Delete|Patch)Mapping");
    private static final Pattern URL = Pattern.compile("https?://([A-Za-z0-9.-]+)");
    private static final Pattern SCENARIO = Pattern.compile("#### Scenario: (.+?) \\(critical\\)");

    private static List<Evidence> scan(Change c, BiFunction<String, String, String> check) {
        List<Evidence> out = new ArrayList<>();
        c.files().forEach((path, body) -> {
            String[] lines = body.split("\\R");
            for (int i = 0; i < lines.length; i++) {
                String detail = check.apply(path, lines[i]);
                if (detail != null) out.add(new Evidence("file-range", path, i + 1, detail));
            }
        });
        return out;
    }

    static List<Evidence> logging(Rule r, Change c) {
        Pattern bad = Pattern.compile((String) r.config().get("forbidden"));
        String helper = (String) r.config().get("helper");
        return scan(c, (path, line) -> {
            var m = LOG.matcher(line);
            if (!m.find()) return null;
            String args = m.group(3)
                .replaceAll("\"(\\\\.|[^\"\\\\])*\"", "")
                .replaceAll(helper + "\\.\\w+\\((?:[^()]|\\([^()]*\\))*\\)", "");
            return bad.matcher(args).find() ? "Sensitive value logged without " + helper : null;
        });
    }

    static List<Evidence> authz(Rule r, Change c) {
        String annotation = (String) r.config().get("annotation");
        String scope = (String) r.config().get("path");
        // File-level check: one annotation covers the whole file.
        return scan(c, (path, line) -> path.contains(scope) && MAPPING.matcher(line).find()
            && !c.files().get(path).contains(annotation) ? "Endpoint lacks " + annotation : null);
    }

    static List<Evidence> modelRisk(Rule r, Change c) {
        List<?> approved = (List<?>) r.config().get("approvedModels");
        boolean documented = c.design().contains("## Model Risk Impact")
            && approved.stream().anyMatch(m -> c.design().contains((String) m));
        return c.files().keySet().stream()
            .filter(p -> p.contains((String) r.config().get("path")) && !documented)
            .map(p -> new Evidence("file-range", p, 1, "design.md needs Model Risk Impact and an approved model"))
            .toList();
    }

    static List<Evidence> egress(Rule r, Change c) {
        List<?> allow = (List<?>) r.config().get("allow");
        return scan(c, (path, line) -> {
            if (!path.startsWith("src/main/")) return null;
            var m = URL.matcher(line);
            while (m.find())
                if (!allow.contains(m.group(1)) || !c.design().contains(m.group(1)))
                    return "Undeclared or unapproved host: " + m.group(1);
            return null;
        });
    }

    static List<Evidence> testLinkage(Rule r, Change c) {
        var tests = c.testNames().stream().map(Evaluators::slug).toList();
        return scan(c, (path, line) -> {
            var m = SCENARIO.matcher(line);
            return path.endsWith("spec.md") && m.find()
                && tests.stream().noneMatch(t -> t.contains(slug(m.group(1))))
                ? "No test for scenario: " + m.group(1) : null;
        });
    }

    private static String slug(String s) { return s.toLowerCase().replaceAll("[^a-z0-9]", ""); }
}
