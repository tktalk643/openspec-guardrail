package dev.openspec.guardrail;

import dev.openspec.guardrail.Model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "guardrail.store=target/test-log.jsonl")
class GuardrailTest {
    @Autowired GuardrailService service;

    private Change change(String code) {
        return new Change("c1", "abc", Map.of("src/main/java/OrderService.java", code), "", List.of());
    }

    @Test void blocksUnredactedOrderLoggingAtArchiveButAdvisesAtApply() {
        Change c = change("log.info(\"id {}\", orderId);");
        assertFalse(service.evaluate(c, Phase.ARCHIVE).allowed());
        Report apply = service.evaluate(c, Phase.APPLY);
        assertTrue(apply.allowed());
        assertEquals("LOG-001", apply.findings().get(0).ruleId());
    }

    @Test void allowsRedactedLogging() {
        assertTrue(service.evaluate(change("log.info(\"order {}\", Redact.mask(orderId));"), Phase.CI).allowed());
    }

    @Test void gatesActions() {
        assertEquals(Verdict.DENY, service.decide(new Action("shell", "edit prod.yaml", "agent")).verdict());
        assertEquals(Verdict.REQUIRE_APPROVAL, service.decide(new Action("shell", "rm tmp.txt", "agent")).verdict());
        assertEquals(Verdict.ALLOW, service.decide(new Action("shell", "ls", "agent")).verdict());
    }
}
