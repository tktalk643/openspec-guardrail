package dev.openspec.guardrail;

import dev.openspec.guardrail.Model.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
public class Catalogue {
    public final String revision;
    public final List<Rule> rules = new ArrayList<>();
    public final Map<String, Object> actions;

    @SuppressWarnings("unchecked")
    public Catalogue() throws IOException {
        byte[] raw = new ClassPathResource("catalogue.yaml").getInputStream().readAllBytes();
        revision = DigestUtils.md5DigestAsHex(raw);
        Map<String, Object> root = new Yaml().load(new String(raw, StandardCharsets.UTF_8));
        for (var r : (List<Map<String, Object>>) root.get("rules")) {
            Map<Phase, Reaction> reactions = new EnumMap<>(Phase.class);
            ((Map<String, String>) r.get("reactions"))
                .forEach((k, v) -> reactions.put(Phase.valueOf(k), Reaction.valueOf(v)));
            rules.add(new Rule((String) r.get("id"), (Integer) r.get("version"), (String) r.get("severity"),
                (String) r.get("evaluator"), (String) r.get("title"), reactions,
                (Map<String, Object>) r.get("config")));
        }
        actions = (Map<String, Object>) root.get("actions");
    }
}
