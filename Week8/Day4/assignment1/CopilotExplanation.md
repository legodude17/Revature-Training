# How AGENTS.md and SPEC.md Were Used

The AI assistant for this assignment was Claude Code (not GitHub Copilot).

## The two files

- **SPEC.md** defined *what* to build: the student fields, four endpoints, rules RULE-001 to RULE-007 and the HTTP status codes.
- **AGENTS.md** defined *how* to build it: Java 17, Spring Boot, three layers, constructor injection, no database, testing rules and restrictions.

## Steps

1. **Summarize:** The assistant read both files and summarized the architecture and business rules before writing any code.
2. **Implement:** It created the model, repository, service and controller, plus the files needed to run the application. Validation and status codes follow SPEC.md.
3. **Test:** It wrote JUnit 5 and MockMvc integration tests with rule IDs in the display names. Expected values came from SPEC.md, boundaries were tested on both sides, and storage was compared before and after each rejected request.

## Result

38 tests ran and all passed. No production code was changed while writing the tests.

## Where SPEC.md was silent

The implementation makes these choices:

- A missing age returns 400 (not tested).
- A name made only of spaces returns 400 (not tested).
- A valid email has the form `something@domain.tld`, with no spaces.
- An ID sent by the client is ignored.
- A decimal age such as 60.5 is rejected.
