# OpenSpec Guardrail (proof of concept)

Java 17 and Spring Boot implementation of the pattern in *OpenSpec Guardrail: Continuous Compliance-as-Code for Spec-Driven AI Development*.

## What is this about?
AI coding agents can produce code faster than people can review it for compliance. This project shows how compliance requirements can be written as versioned rules and checked automatically while a change is being developed, instead of only at pull request or release time.

## What does it do?
You send it a proposed change (file contents, design notes and test names). It checks the change against these rules:

| Rule | What it checks |
|---|---|
| LOG-001 | Order or trade data is not logged at INFO level or higher without redaction |
| AUTH-001 | Client endpoints use the access control annotation `@AbacAuthorized` |
| RISK-001 | Changes to risk code describe model risk and cite an approved model |
| NET-001 | New external hosts are declared in the design and are on the allow-list |
| TEST-001 | Every critical spec scenario has a matching test name |

Each violation is returned as a finding with the rule version, file and line. Depending on the rule and the stage (apply, archive or CI), a finding either advises or blocks.

It also provides an action check: before running a command, an agent can ask whether it is allowed, denied or needs approval. Findings and decisions are appended to a log you can query for audit.

## Scope
This is a demonstration, not a production compliance tool. Passing these checks does not mean code meets any regulation.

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
