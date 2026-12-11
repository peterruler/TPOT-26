# Turing Machine - Power (Exponentiation) TPOT-26

A colored console Turing Machine that demonstrates exponentiation (base^exponent) via tape operations. Maximum exponent = 5.

## Tech Stack
- **Language:** Java 1.8+ (source/target compatibility)
- **Build:** Maven 3.6+
- **IDE:** IntelliJ IDEA (import `pom.xml` as Maven project)
- **Testing:** JUnit Jupiter 5.12.x
- **JSON:** Jackson Databind 2.19.x

## Project Structure
```
TPOT-26/
├── pom.xml                          # Maven build configuration
├── src/
│   ├── main/
│   │   ├── java/TPOT_26/power/      # Production code
│   │   │   ├── App.java             # Main entry point with animated UI
│   │   │   ├── Machine.java         # Turing Machine engine
│   │   │   ├── Tape.java            # Tape implementation
│   │   │   ├── Rules.java           # JSON rule loader
│   │   │   └── View.java            # Animated console renderer
│   │   └── resources/rules/
│   │       └── rules_power.json     # TM transition rules
│   └── test/
│       └── java/TPOT_26/peterruler/
│           ├── PowerTest.java       # JUnit 5 tests
│           └── TMHelper.java        # Test helper
└── start.sh / start_mac.sh          # Launch scripts
```

## Algorithm
The Turing Machine computes `base^exponent` (any base >= 0, exponent 0..5) using a 3-tape approach:
- **Tape 1:** Input `0^base 1 0^exponent` (unary encoding)
- **Tape 2:** Working copy of the previous result
- **Tape 3:** Result accumulator

1. Write a single `0` on tape 3 (result = 1)
2. For every exponent digit on tape 1 (marked `x` once used), multiply the result by the base:
   move tape 3 to tape 2, then append tape 2 to tape 3 once per base digit
3. When no exponent digit is left, halt in `qf`; the result is the number of zeros on tape 3

The result is produced by the transition rules alone - `Machine.power()` just runs the machine.
The tape has 1000 cells, so results above roughly 498 (e.g. `4^5`) end with a tape-overflow error.

## Build & Test Commands
```bash
# Build and run tests
mvn clean verify

# Run only tests
mvn test

# Run the application (interactive)
mvn exec:java
# or ./start.sh

# Package as executable JAR
mvn package
java -jar target/App.jar
```

## IDE Setup (IntelliJ)
1. Open IntelliJ → `File → Open` → select `pom.xml` in the project root
2. Wait for Maven import to complete
3. Run via: `App.java → right-click → Run 'App.main()'`

## Test Coverage
- Tape initialization (exponent 0..5, invalid input)
- Full TM execution for 2^0 through 2^5 and further bases (0, 1, 3, 4, 5, 7, 10)
- Tape contents after the run (tape 1 marked, tape 2 blank, tape 3 one block of zeros)
- State transition verification, step-by-step vs. run
- Edge cases (exponent=0, base=0)
- Tape visibility and boundary tests

## Example Output
```
2^3  --  Turing-Maschine M_pow

  Zustand: [qf]   Schritt: 105   Ergebnis (Band 3): 8
────────────────────────────────────────────────────────────────────────
Band 1 [Eingabe]   Kopf-Pos: +6
   _  _  _  _  _  _  _  _  _  0  0  1  x  x  x  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _
                                                ^
Band 2 [Kopie]     Kopf-Pos: +0
   _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  _
                                                ^
Band 3 [Ergebnis]  Kopf-Pos: +0
   _  _  _  _  _  _  _  _  _  _  _  _  _  _  _  0  0  0  0  0  0  0  0  _  _  _  _  _  _  _  _
                                                ^
────────────────────────────────────────────────────────────────────────
  FERTIG!  Resultat: 8

  2^3 = 8  (105 Schritte)
```
