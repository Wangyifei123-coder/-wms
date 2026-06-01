---
name: "self-review"
description: "Automatically reviews code changes after completing a task. Invoke this skill IMMEDIATELY after finishing any coding task, before reporting results to the user."
---

# Self-Review

After completing any coding task (bug fix, feature implementation, refactoring, etc.), you MUST perform a self-review before presenting results to the user. This acts as a final quality gate.

## When to Invoke

Invoke this skill automatically after:
- Completing any code modification (edit, create, delete files)
- Fixing bugs
- Implementing features
- Refactoring code
- Any task that involves code changes

Do NOT invoke when:
- Only reading/searching code (no changes made)
- Answering informational questions
- Creating plans without implementation

## Review Checklist

Perform the following checks in order:

### 1. Compilation & Diagnostics

Run `GetDiagnostics` on every file that was modified. Fix ALL errors before proceeding. If there are warnings, note them but only fix if they indicate a real issue.

### 2. Logical Correctness

For each change made, verify:
- Does the logic match the original requirement?
- Are there edge cases that could break (null values, empty lists, boundary conditions)?
- Are all conditional branches handled correctly?
- Do method return types match what callers expect?

### 3. Data Flow Integrity

- If a value is set in one place, verify it's consumed correctly in another
- Check that method parameter names match their usage in SQL/XML annotations
- Verify that enum values used in code match what's stored in the database

### 4. Consistency Check

- Are naming conventions consistent with the rest of the codebase?
- Are imports clean (no unused imports, no missing imports)?
- Do new methods follow the same patterns as existing similar methods?
- Is error handling consistent with surrounding code?

### 5. Transaction & Concurrency

- Do database write operations have `@Transactional(rollbackFor = Exception.class)` when needed?
- Are there potential race conditions in read-then-write patterns?
- Could partial failures leave the system in an inconsistent state?

### 6. Security & Permissions

- Do new endpoints have appropriate `@RequiresPermissions` annotations?
- Is user input validated before use?
- Are there any SQL injection risks in dynamic queries?

## Review Output Format

After completing the review, present a brief summary:

```
## Self-Review Result

✅ Compilation: [PASS/FAIL - details]
✅ Logic: [PASS/FAIL - details]
✅ Consistency: [PASS/FAIL - details]
✅ Transactions: [PASS/FAIL - details]
✅ Security: [PASS/FAIL - details]

Issues found: [count]
- [issue 1 if any]
- [issue 2 if any]

Fixes applied: [count]
- [fix 1 if any]
- [fix 2 if any]
```

If any issues are found during review, fix them immediately and re-run the review until all checks pass.

## Important Notes

- Be thorough but efficient. Don't over-engineer the review.
- Focus on the ACTUAL changes made, not the entire codebase.
- If you find issues in code you didn't modify, note them but don't fix them unless the user asks.
- The review should catch 80% of common mistakes with minimal overhead.
