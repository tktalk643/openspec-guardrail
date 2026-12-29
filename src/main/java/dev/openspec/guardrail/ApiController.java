package dev.openspec.guardrail;

import dev.openspec.guardrail.Model.*;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final GuardrailService service;
    public ApiController(GuardrailService service) { this.service = service; }

    @PostMapping("/evaluate/{phase}")
    Report evaluate(@PathVariable Phase phase, @RequestBody Change change) { return service.evaluate(change, phase); }

    @PostMapping("/actions/check")
    Decision check(@RequestBody Action action) { return service.decide(action); }

    @GetMapping("/audit")
    List<String> audit() throws IOException { return service.audit(); }
}
