package dev.openspec.guardrail;

import java.time.Instant;
import java.util.*;

public interface Model {
    enum Phase { APPLY, ARCHIVE, CI }
    enum Reaction { RECORD, ADVISE, BLOCK }
    enum Verdict { ALLOW, DENY, REQUIRE_APPROVAL }

    record Change(String changeId, String commitSha, Map<String, String> files, String design, List<String> testNames) {
        public Change {
            if (changeId == null || files == null || files.isEmpty())
                throw new IllegalArgumentException("changeId and files are required");
            design = Objects.requireNonNullElse(design, "");
            testNames = Objects.requireNonNullElse(testNames, List.of());
        }
    }
    record Rule(String id, int version, String severity, String evaluator, String title,
                Map<Phase, Reaction> reactions, Map<String, Object> config) {}
    record Evidence(String kind, String path, int line, String detail) {}
    record Finding(String ruleId, int ruleVersion, String severity, String message, Evidence evidence,
                   Reaction reaction, String changeId, String commitSha, String policyRevision, Instant seenAt) {}
    record Report(boolean allowed, String policyRevision, List<Finding> findings) {}
    record Action(String tool, String args, String actor) {}
    record Decision(Verdict verdict, String reason, String policyRevision, String actor, Instant expiresAt) {}
}
