# ADR-0001: Core component bootstrap order

| Field | Value |
|---|---|
| Decision ID | ADR-0001 |
| Status | **ACCEPTED** |
| Date | 2026-11-16 |
| Decision owner | Marlon Sayson, technical/architecture owner (project profile §5) |
| Approval | APR-0002 (PROP-0001 P5) |
| Risk tier | 3: architecture and build order of the core components (COMMON_STANDARDS §28) |
| Resolves | ISS-002 (project profile §12) |
| Supersedes | none |
| Affected | Framework 3.57 (EATM creation), 3.60 (IAM creation), 3.70 (module plug-in creation); skills `cas-audit-trail-iam`, `cas-module-plugins-variants`, `cas-backend-architecture` |

## Context
The framework (v2.93) describes the bootstrap order of the core components in three places, and they disagree:

- **3.57** (EATM creation): skeleton → audit trail → journal module.
- **3.60** (IAM creation): access control comes before the journal module, and is the audit trail's "first consumer".
- **3.70** (plug-in creation): doors → access control → audit trail → loader.

3.57 and 3.60 agree that the audit trail comes before access control, since access control consumes the audit trail. 3.70 puts access control first. COMMON_STANDARDS §2 says a same-level conflict must not be resolved by guessing, so this needs a recorded decision.

## Decision
Build the core components in this order:

1. **Walking skeleton**: application shell, configuration, transaction template, logging facade.
2. **Audit-trail writer (EATM)**: `AuditEventWriter` as the only way to write audit events (3.56).
3. **Access control (IAM)**: the permission engine as the only authorization check (3.61). From its first commit, it records its own changes through the audit-trail writer.
4. **Journal module**: the first business module, consuming both of the above.
5. **Module loader**: the plug-in loader (3.71). It registers modules built against the core.

This order **follows 3.57 and 3.60 and overrides the order in 3.70**.

## Rationale
- **Access control has to be audited from the start.** Under 3.61, every access change (role grant, permission change, break-glass use) is an audited event. If access control came first, it would either run without an audit trail or need audit wiring added later. That's a retrofit, and it leaves a period where the audit trail can't reconstruct who had which access. Building the audit trail first means no access change is ever made without being recorded.
- **"First consumer" (3.60) only makes sense if the producer exists first.**
- **The audit trail doesn't depend on access control to write.** It needs an actor identity, which in the skeleton is the bootstrap/system identity. That identity is replaced by real IAM identities once step 3 lands, and the change of identity is itself an audited event.
- **The loader comes last** because it registers modules that are built against both cores (3.71). Before any module exists, it has nothing to load.

## Alternatives considered
| Alternative | Why not chosen |
|---|---|
| 3.70's order: access control → audit trail | Leaves access changes unaudited until the audit trail exists; conflicts with 3.61 |
| Build both together in one step | Hides the dependency direction and makes the acceptance gates of 3.57 and 3.60 hard to evidence separately |

## Consequences
- The acceptance gate for the audit trail (3.57) runs before the access-control gate (3.60).
- Until step 3 lands, audit events use a documented bootstrap identity. Using it after step 3 is a defect.
- Section 3.70 of the framework still shows the old order. A follow-up framework erratum should either align 3.70 or cite this ADR; it's tracked in the project profile §12.
- Tier 4 work inside these steps, such as the permission model and SoD matrix, stays BLOCKED until the external CPA is named (APR-0001 condition).
