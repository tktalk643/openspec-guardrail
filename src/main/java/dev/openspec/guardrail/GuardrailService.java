package dev.openspec.guardrail;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.openspec.guardrail.Model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class GuardrailService {
    private final Catalogue catalogue;
    private final ObjectMapper mapper;
    private final Path store;

    public GuardrailService(Catalogue catalogue, ObjectMapper mapper,
            @Value("${guardrail.store:.guardrail/findings/log.jsonl}") String store) {
        this.catalogue = catalogue;
        this.mapper = mapper;
        this.store = Path.of(store);
    }

    public Report evaluate(Change change, Phase phase) {
        List<Finding> findings = new ArrayList<>();
        for (Rule rule : catalogue.rules) {
            List<Evidence> evidence;
            Reaction reaction = rule.reactions().get(phase);
            try {
                evidence = Evaluators.ALL.get(rule.evaluator()).apply(rule, change);
            } catch (RuntimeException e) { // fail closed
                evidence = List.of(new Evidence("external", "", 0, "Evaluator failed: " + e));
                reaction = Reaction.BLOCK;
            }
            for (Evidence e : evidence)
                findings.add(new Finding(rule.id(), rule.version(), rule.severity(), rule.title(), e, reaction,
                    change.changeId(), change.commitSha(), catalogue.revision, Instant.now()));
        }
        findings.forEach(f -> append(f));
        boolean allowed = findings.stream().noneMatch(f -> f.reaction() == Reaction.BLOCK);
        return new Report(allowed, catalogue.revision, findings);
    }

    public Decision decide(Action a) {
        String command = a.tool() + " " + a.args();
        Verdict verdict = matches("deny", command) ? Verdict.DENY
            : matches("approval", command) ? Verdict.REQUIRE_APPROVAL : Verdict.ALLOW;
        Decision d = new Decision(verdict, "Matched action policy: " + verdict, catalogue.revision, a.actor(),
            Instant.now().plusSeconds((Integer) catalogue.actions.get("ttlSeconds")));
        append(d);
        return d;
    }

    private boolean matches(String key, String command) {
        return ((List<?>) catalogue.actions.get(key)).stream()
            .anyMatch(p -> Pattern.compile((String) p).matcher(command).find());
    }

    public synchronized List<String> audit() throws IOException {
        return Files.exists(store) ? Files.readAllLines(store) : List.of();
    }

    private synchronized void append(Object record) {
        try {
            if (store.getParent() != null) Files.createDirectories(store.getParent());
            Files.writeString(store, mapper.writeValueAsString(record) + "\n",
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
