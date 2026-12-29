# OpenSpec Guardrail (proof of concept)

Java 17 and Spring Boot implementation of the pattern in *OpenSpec Guardrail: Continuous Compliance-as-Code for Spec-Driven AI Development*.

## Run
    mvn test
    mvn spring-boot:run
    curl -X POST localhost:8080/api/evaluate/ARCHIVE -H 'Content-Type: application/json' -d @examples/violating-change.json
    curl -X POST localhost:8080/api/actions/check -H 'Content-Type: application/json' -d '{"tool":"shell","args":"rm x","actor":"agent"}'
    curl localhost:8080/api/audit

## Paper to code
| Paper | Code |
|---|---|
| Versioned policy catalogue | `catalogue.yaml`, `Catalogue` |
| Evidence-backed findings | `Model.Finding`, `Evaluators` |
| Apply, archive and CI gates | `GuardrailService.evaluate` |
| Action gateway (ALLOW/DENY/REQUIRE_APPROVAL) | `GuardrailService.decide` |
| Append-only evidence store | JSONL file in `.guardrail/` |

## Limits
- Evaluators match text, not ASTs, and are easy to bypass. The action gate is not a sandbox.
- The caller submits file contents; there is no git diff or OpenSpec CLI integration.
- Not included: propose gate, exception tickets, finding status lifecycle, temp-file path confinement, authentication.
- CI builds and tests this project; it does not yet gate pull requests against the catalogue.
- Evaluators run in-process (the paper suggests isolating them).
