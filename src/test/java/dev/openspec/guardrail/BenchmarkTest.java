package dev.openspec.guardrail;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BenchmarkTest {
    @Autowired Catalogue catalogue;

    @Test void writesReportAndLocksBaseline() throws Exception {
        String report = Benchmark.run(catalogue.rules);
        Files.createDirectories(Path.of("target"));
        Files.writeString(Path.of("target/test-results.md"), report);
        // Baseline: fails if detection behaviour changes.
        assertEquals(Files.readString(Path.of("docs/test-results.md")).replace("\r", ""), report.replace("\r", ""));
    }
}
