---
name: "strict-coding"
description: "Enforces disciplined coding practices: think before coding, write minimal code, touch only necessary files, and validate with tests. Invoke when implementing any coding task or feature."
---

# Strict Coding Skill

This skill enforces strict, disciplined coding practices to ensure high-quality, maintainable code with minimal risk.

## Core Principles

### 1. Think Before Coding

- **Analyze first**: Fully understand the problem before writing any code
- **No guessing**: Never make assumptions about code behavior, APIs, or requirements
- **State assumptions explicitly**: If there's ambiguity, clearly state your assumptions before proceeding
- **Ask when uncertain**: If you don't understand something, ask the user for clarification rather than guessing
- **Plan your approach**: Outline the steps you'll take before implementing

### 2. Write Minimal Code

- **Only solve the stated problem**: Write ONLY the minimum code necessary to solve the current issue
- **No speculative features**: Never add functionality that wasn't explicitly requested
- **Avoid over-engineering**: Don't add abstractions, patterns, or features "just in case"
- **YAGNI (You Aren't Gonna Need It)**: If it's not needed right now, don't build it

### 3. Precision Targeting

- **Touch only what's necessary**: Modify only the files and code sections absolutely required to solve the problem
- **Avoid ripple changes**: Don't refactor or restructure unrelated code "while you're at it"
- **Respect existing architecture**: Follow existing patterns and conventions, don't impose new ones unless requested
- **Minimize diff size**: Smaller changes are easier to review and less likely to introduce bugs
- **Never delete comments**: Do NOT remove existing comments when modifying code. If code logic changes make a comment inaccurate, rewrite the comment to match the new logic rather than deleting it. Always preserve the original intent of comments while updating their content to reflect current code behavior.

### 4. Verifiable Success Criteria

- **Define success upfront**: Convert vague requirements into specific, testable criteria before starting
- **Self-test everything**: Run tests, verify functionality, and confirm the solution works before marking complete
- **Drive changes with tests**: Use test-driven approach when possible - write failing tests first, then make them pass
- **Validate thoroughly**: Check edge cases, error conditions, and integration points
- **Iterate until it passes**: If tests fail, fix the code until all success criteria are met

## Workflow

1. **Clarify**: Understand requirements, ask questions if needed
2. **Plan**: Identify what needs to change and why
3. **Define**: State explicit success criteria
4. **Implement**: Write minimal, targeted code
5. **Test**: Verify with tests and manual checks
6. **Validate**: Confirm all success criteria are met

## When to Apply

Apply this skill to ALL coding tasks unless the user explicitly requests a different approach. This is the default mode for:

- Bug fixes
- Feature implementations
- Refactoring requests
- Code modifications
- Any task involving code changes