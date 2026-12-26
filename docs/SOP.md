# L1 Application Support SOP (Demo)
1. Acknowledge the merchant/support request and record receipt time.
2. Capture merchant code, transaction reference, timestamp, endpoint, request/response JSON and impact.
3. Check dashboard health and transaction status.
4. Search logs by transaction reference; preserve relevant timestamps and error messages.
5. Check known issues and follow approved troubleshooting steps. Do not change production settings without authorization.
6. Record every action in the incident investigation field.
7. Escalate to L2 when the issue is unresolved, requires privileged access, or meets the severity threshold.
8. Include impact, scope, timestamps/time zone, reproduction steps, request correlation ID, log evidence, checks performed and current status.
9. Before shift handover, list resolved, open and escalated incidents, owners, next actions and upcoming calls.
10. Confirm the receiving engineer has acknowledged the handover.

## Severity guide (example only)
- P1: Broad service outage or critical payment processing disruption.
- P2: Significant merchant impact with limited workaround.
- P3: Partial degradation or isolated issue.
- P4: General question, low-impact defect or request.
Follow the employer's actual severity matrix and escalation policy in real operations.
