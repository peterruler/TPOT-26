# Project Guidelines — Turing Machine Power (TPOT-26)

## Tech Stack
- **Language:** Java 1.8+ (source/target compatibility)
- **Build:** Maven 3.6+ / latest stable
- **IDE:** IntelliJ IDEA (import `pom.xml` as Maven project)
- **Testing:** JUnit Jupiter 5.12.x
- **JSON:** Jackson Databind 2.19.x

## Code Style
- Package: `TPOT_26.power` for production, `TPOT_26.peterruler` for tests
- Class names: PascalCase; Methods/fields: camelCase
- Indentation: 4 spaces (Java standard)
- Never use legacy JUnit 3 (`junit.framework.TestCase`) — always JUnit Jupiter
- Null safety: always check for null JsonNode before field access
- No magic numbers: extract constants like `MAX_SIZE_TAPE` to class-level final

## TM Algorithm Notes
- Three tapes, unary input on tape 1: `0^base 1 0^exponent` (head starts on first cell, tape cells default to `_` blank)
- Any base >= 0, exponent range 0..5 (`Tape.MAX_EXPONENT`); `0^0 = 1`
- Transition rules: `src/main/resources/rules/rules_power.json`
- Algorithm: result = 1, then multiply result by base once per exponent digit (each processed digit is marked `x` on tape 1)
- Multiply subroutine: move tape3 to tape2 (clearing tape3), then append tape2 to tape3 once per base zero; tape2 is erased during its last rewind
- States: `q0` skip base + write result 1, `q1` next exponent digit (blank = done), `q2` move tape3 to tape2, `q3` rewind tape2/tape3, `q4` rewind tape1 to base start, `q5` append tape2 to tape3, `q6` rewind tape2 (erase if base exhausted), `q7` rewind tape3, `qf` final
- Result = count of `"0"` characters on tape 3 after reaching `qf` (`Machine.getResult()`)
- `Machine` (step engine) is shared by `App` and the tests — do not duplicate the run loop
- `Rules.getRule()` matches patterns, first match wins (order in JSON matters):
  - `_` matches ANY single character (including blank)
  - `.` matches only NON-BLANK characters
  - other chars (`0`, `1`, `x`) match exactly
- Writes are literal (there is no "keep" symbol): a rule may only use the `_` wildcard on a tape whose cell is known to be blank at that point, otherwise it erases the cell. That is why heads wait on a blank cell (position -1) while another tape is scanned
- **Always** guard rule lookups: `getRule` can return null (machine becomes "stuck")
- Tape is 1000 cells, start at the middle; overflow in `init` returns false, during run throws `ArrayIndexOutOfBoundsException` (results above ~498 do not fit, e.g. `4^5`)

## Implementation Notes
- `Machine.power()` runs the real TM to completion and returns the zero count of tape 3 — never compute the result in Java
- Tests (`TMHelper`, `PowerTest`) read all results from the rule-driven `Machine`, so a wrong rule turns the tests red

## UI (View / App)
- Modes: step (Enter per step, `q` aborts) and run (animated, slow for first 60 steps then fast)
- `View.renderFrame` redraws in place (ANSI cursor home + erase line), highlights head cell and rewritten cells, shows 15 cells either side of the head, relative head position, state, step counter and result

## Build & Test Commands
```bash
# Build and run tests
mvn clean verify

# Run only tests
mvn test

# Run the application
mvn exec:java  # or ./start.sh

# Package as executable JAR
mvn package
java -jar target/App.jar
```

## IDE Setup (IntelliJ)
1. Open IntelliJ → `File → Open` → select `pom.xml` in the project root
2. Wait for Maven import to complete (check `Maven` tool window)
3. Run via: `App.java → right-click → Run 'App.main()'`

## Bug Fix History
- **v1.0:** Initial implementation with Java-computed results for test reliability; TM rules handle visualization
- **v1.1:** Rules rewritten (old rules always left a single zero on tape 3 while `Machine.power()` hid it by computing in Java). `Machine.power()` and the tests now use the real TM; any base is supported

## Dependency Notes
- **Removed:** Jansi (unnecessary — raw ANSI codes used instead)
- **Updated:** All plugins to latest stable versions
- **JUnit 5.12** and **Jackson 2.19** are the latest compatible versions