---
name: feature-test
description: Write and run feature-focused automated test code for implemented or changed product functionality. Use when the agent needs to add, update, or verify tests for a feature, service behavior, public API, business workflow, regression, validation rule, authorization rule, or state transition after implementation.
---

# Feature Test

Write executable tests for observable product behavior, then run the smallest relevant test command and report the result.

## Inspect

1. Read the feature request or acceptance criteria, changed product code, public interfaces, and nearby existing tests.
2. Detect the project's language, test runner, configured commands, setup files, fixture factories, mocks, and naming conventions from manifests and test configuration.
3. Identify the product-facing behavior to verify: successful workflow, validation and boundary behavior, authorization, state changes, persistence or API responses, and relevant failure paths.

Do not infer requirements that are absent from the implementation or supplied criteria. State any untestable behavior as a gap.

## Place tests

Place every new or updated test file under the repository-root `test/` directory. Never create a test file beside product or service code.

Mirror the product structure beneath `test/`. For example, test `src/products/order/create-order.ts` in `test/products/order/create-order.test.ts` (using the runner's established extension when different).

Reuse the product's actual names in test paths, suites, fixtures, and test descriptions. Name tests after the public function, API, service operation, or product workflow being verified; do not substitute a generic or translated name.

## Write feature tests

Use the project's existing test framework and helper patterns. Prioritize feature scenarios over tests coupled to private implementation details.

- Cover the main successful user or caller workflow first.
- Add only relevant validation, boundary, authorization, state-transition, error, and regression scenarios.
- Assert observable outputs, returned errors, persisted state, emitted events, or API responses.
- Reuse existing fixtures and mock only external boundaries such as network services, clocks, queues, or third-party clients.
- Keep each test independent and give it a product-derived, behavior-oriented name.

Change test code only. Do not modify product code, dependencies, package manifests, test configuration, or CI settings to make a test pass.

## Execute and report

Run the narrowest configured command that exercises the new or changed test. If the global test command does not discover `test/`, invoke the runner with the target test path directly without changing configuration.

Fix defects in the test code and rerun it. If a failure identifies a product defect, leave product code unchanged and report the failing assertion and reproduction command.

When no compatible runner or executable test setup exists, do not create a non-running placeholder test. Report the blocker, the product behavior that remains unverified, the minimal setup needed, and the command that could not run.

Report:

- test files created or updated and their corresponding product functionality;
- test scenarios covered and any meaningful gaps;
- commands run and PASS, FAIL, or BLOCKED results;
- failures, concise evidence, and next action without changing product code.