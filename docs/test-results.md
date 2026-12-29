# Test results

Small hand-written cases, including known weak spots. Not a measure of real-world accuracy.

| Rule | TP | FP | TN | FN | Accuracy |
|---|---|---|---|---|---|
| LOG-001 | 2 | 1 | 2 | 1 | 67% |
| AUTH-001 | 1 | 0 | 1 | 1 | 67% |
| RISK-001 | 1 | 0 | 1 | 1 | 67% |
| NET-001 | 1 | 1 | 1 | 1 | 50% |
| TEST-001 | 2 | 0 | 1 | 0 | 100% |

```mermaid
xychart-beta
  title "Accuracy by rule (%)"
  x-axis ["LOG-001", "AUTH-001", "RISK-001", "NET-001", "TEST-001"]
  y-axis "Accuracy" 0 --> 100
  bar [67, 67, 67, 50, 100]
```

| Case | Rule | Expected | Actual | Result |
|---|---|---|---|---|
| L1 | LOG-001 | violation | violation | pass |
| L2 | LOG-001 | violation | violation | pass |
| L3 | LOG-001 | clean | clean | pass |
| L4 | LOG-001 | clean | clean | pass |
| L5 | LOG-001 | clean | violation | **false alarm** |
| L6 | LOG-001 | violation | clean | **missed** |
| A1 | AUTH-001 | violation | violation | pass |
| A2 | AUTH-001 | clean | clean | pass |
| A3 | AUTH-001 | violation | clean | **missed** |
| R1 | RISK-001 | violation | violation | pass |
| R2 | RISK-001 | clean | clean | pass |
| R3 | RISK-001 | violation | clean | **missed** |
| N1 | NET-001 | violation | violation | pass |
| N2 | NET-001 | clean | clean | pass |
| N3 | NET-001 | clean | violation | **false alarm** |
| N4 | NET-001 | violation | clean | **missed** |
| T1 | TEST-001 | violation | violation | pass |
| T2 | TEST-001 | clean | clean | pass |
| T3 | TEST-001 | violation | violation | pass |
