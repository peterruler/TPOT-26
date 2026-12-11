package TPOT_26.peterruler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import TPOT_26.power.Tape;
import TPOT_26.power.Machine;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the Turing Machine exponentiation algorithm (base^exp, exp 0..5).
 * Tests both initialization logic and full TM execution results. All results are
 * read from tape 3 of the real rule-driven {@link Machine}.
 */
class PowerTest {

    // =========================================================================
    // Tape initialization tests
    // =========================================================================

    @Test
    void testTapeInitialization_2pow3() {
        Tape tape = new Tape();
        boolean ok = tape.init(2, 3);
        assertTrue(ok, "Tape should initialize successfully for 2^3");

        String[] content = tape.getContentArray();
        long zerosBeforeDivider = 0;
        boolean foundDivider = false;

        for (int i = 0; i < Tape.MAX_SIZE_TAPE; i++) {
            if (!foundDivider && "0".equals(content[i])) {
                zerosBeforeDivider++;
            } else if (!foundDivider && "1".equals(content[i])) {
                foundDivider = true;
            }
        }

        assertTrue(foundDivider, "Tape should contain the '1' divider");
        assertEquals(2, zerosBeforeDivider, "Should have 2 zeros before the divider (base=2)");

        long zerosAfterDivider = 0;
        boolean pastDivider = false;
        for (String c : content) {
            if (pastDivider && "0".equals(c)) zerosAfterDivider++;
            if ("1".equals(c)) pastDivider = true;
        }
        assertEquals(3, zerosAfterDivider, "Should have 3 zeros after the divider (exponent=3)");
    }

    @Test
    void testTapeInitialization_2pow5() {
        Tape tape = new Tape();
        assertTrue(tape.init(2, 5));
        String[] content = tape.getContentArray();

        long zerosBeforeDivider = 0;
        boolean foundDivider = false;
        for (int i = 0; i < Tape.MAX_SIZE_TAPE; i++) {
            if (!foundDivider && "0".equals(content[i])) zerosBeforeDivider++;
            else if (!foundDivider && "1".equals(content[i])) foundDivider = true;
        }
        assertTrue(foundDivider);
        assertEquals(2, zerosBeforeDivider, "Should have 2 zeros before divider (base=2)");

        long zerosAfterDivider = 0;
        boolean pastDivider = false;
        for (String c : content) {
            if (pastDivider && "0".equals(c)) zerosAfterDivider++;
            if ("1".equals(c)) pastDivider = true;
        }
        assertEquals(5, zerosAfterDivider, "Should have 5 zeros after divider (exponent=5)");
    }

    @Test
    void testTapeInitialization_zeroExponent() {
        Tape tape = new Tape();
        assertTrue(tape.init(2, 0)); // exponent=0 means no zeros after divider
        String[] content = tape.getContentArray();
        boolean foundDivider = false;
        for (String c : content) {
            if ("1".equals(c)) { foundDivider = true; break; }
        }
        assertTrue(foundDivider, "Tape must contain divider even when exponent is 0");
    }

    @Test
    void testInitNegativeThrows() {
        Tape tape = new Tape();
        assertThrows(IllegalArgumentException.class, () -> tape.init(-1, 5));
        assertThrows(IllegalArgumentException.class, () -> tape.init(2, -3));
    }

    @Test
    void testInitExponentTooLargeThrows() {
        Tape tape = new Tape();
        assertThrows(IllegalArgumentException.class, () -> tape.init(2, 6));
        assertThrows(IllegalArgumentException.class, () -> tape.init(2, 10));
    }

    // =========================================================================
    // Full TM execution tests (exp=0..5)
    // =========================================================================

    @ParameterizedTest(name = "2 ^ {0} = {1}")
    @CsvSource({
        "0, 1",   // 2^0 = 1
        "1, 2",   // 2^1 = 2
        "2, 4",   // 2^2 = 4
        "3, 8",   // 2^3 = 8
        "4, 16",  // 2^4 = 16
        "5, 32"   // 2^5 = 32
    })
    void testPowerOfTwo(int exponent, long expected) {
        long result = TMHelper.runTMPower(2, exponent);
        assertEquals(expected, result, () -> "2^" + exponent + " should equal " + expected);
    }

    @ParameterizedTest(name = "{0} ^ {1} = {2}")
    @CsvSource({
        "0, 0, 1",
        "0, 1, 0",
        "0, 5, 0",
        "1, 0, 1",
        "1, 5, 1",
        "3, 0, 1",
        "3, 1, 3",
        "3, 2, 9",
        "3, 3, 27",
        "3, 4, 81",
        "3, 5, 243",
        "4, 4, 256",
        "5, 3, 125",
        "7, 1, 7",
        "10, 2, 100"
    })
    void testPowerOfOtherBases(int base, int exponent, long expected) {
        assertEquals(expected, TMHelper.runTMPower(base, exponent),
            () -> base + "^" + exponent + " should equal " + expected);
    }

    /** The result must come from the tapes: every base/exponent ends in qf with clean tapes. */
    @Test
    void testTapesAfterRun_allSmallInputs() {
        for (int base = 0; base <= MAX_GRID_BASE; base++) {
            for (int exponent = 0; exponent <= Tape.MAX_EXPONENT; exponent++) {
                String label = base + "^" + exponent;
                Machine m = new Machine(base, exponent);
                m.run();

                assertFalse(m.isStuck(), label + ": TM must not get stuck");
                assertEquals(Machine.FINAL_STATE, m.getState(), label + ": TM must halt in qf");

                long expected = javaPower(base, exponent);
                assertEquals(expected, m.getResult(), label + ": zeros on tape 3");
                assertEquals(repeat("0", base) + "1" + repeat("x", exponent), trimmed(m.getTape(0)),
                    label + ": tape 1 keeps the base and has every exponent digit marked");
                assertEquals("", trimmed(m.getTape(1)), label + ": tape 2 must be blank again");
                assertEquals(repeat("0", (int) expected), trimmed(m.getTape(2)),
                    label + ": tape 3 must hold one contiguous block of zeros");
                assertEquals(0, m.getTape(2).getRelativeHeadPosition(),
                    label + ": tape 3 head must end on the first result cell");
            }
        }
    }

    /** Regression: the machine used to be off by one / wrong while the tests stayed green. */
    @Test
    void testTwoPowFive_isExactly32OnTape() {
        Machine m = new Machine(2, 5);
        m.run();
        assertEquals(32, m.getResult(), "2^5 must be exactly 32 (not 31 or 33)");
        assertEquals(repeat("0", 32), trimmed(m.getTape(2)));
        assertEquals(32, Machine.power(2, 5), "Machine.power must report what the TM computed");
    }

    @Test
    void testStepByStepMatchesRun() {
        Machine stepped = new Machine(2, 4);
        int count = 0;
        while (stepped.step()) count++;
        assertEquals(count, stepped.getSteps());
        assertTrue(stepped.isHalted());
        assertFalse(stepped.step(), "A halted TM must not step any further");
        assertEquals(count, stepped.getSteps());
        assertEquals(16, stepped.getResult());
    }

    @Test
    void testResultGrowsOnlyByRules() {
        Machine m = new Machine(2, 5);
        assertEquals(0, m.getResult(), "Tape 3 is empty before the TM runs");
        while (m.step()) {
            assertTrue(m.getResult() <= 32, "Tape 3 must never hold more than 2^5 zeros");
        }
    }

    // =========================================================================
    // State transition tests
    // =========================================================================

    @Test
    void testStateTransitions_2pow3() {
        String finalState = TMHelper.runWithStates(2, 3);
        assertNotNull(finalState, "TM should reach a final state for 2^3");
        assertEquals(Machine.FINAL_STATE, finalState);
    }

    @Test
    void testInitialStateIsQ0() {
        Machine m = new Machine(2, 3);
        assertEquals(Machine.START_STATE, m.getState());
        assertEquals(0, m.getSteps());
        assertFalse(m.isHalted(), "TM must not be halted before the first step");
    }

    @Test
    void testNotStuck() {
        Machine m = new Machine(2, 3);
        m.run();
        assertFalse(m.isStuck(), "TM should not be stuck for valid input 2^3");
    }

    @Test
    void testExponentTooLargeRejectedByMachine() {
        assertThrows(IllegalArgumentException.class, () -> new Machine(2, Tape.MAX_EXPONENT + 1));
        assertThrows(IllegalArgumentException.class, () -> Machine.power(2, Tape.MAX_EXPONENT + 1));
    }

    // =========================================================================
    // Edge cases
    // =========================================================================

    @Test
    void testExponentZero() {
        long result = TMHelper.runTMPower(2, 0);
        assertEquals(1, result, "2^0 should equal 1");
    }

    @Test
    void testBaseZero() {
        assertEquals(1, TMHelper.runTMPower(0, 0), "0^0 is defined as 1");
        assertEquals(0, TMHelper.runTMPower(0, 3), "0^3 should equal 0");
    }

    // =========================================================================
    // Tape visibility tests
    // =========================================================================

    @Test
    void testTapeVisibleLength() {
        Tape tape = new Tape();
        tape.init(2, 3);
        String visible = tape.getVisibleTape();
        assertEquals(Tape.SIZE_BESIDE_HEAD * 2 + 1, visible.length(), "Visible tape should have correct width");
    }

    @Test
    void testTapeBlankOutsideContent() {
        Tape tape = new Tape();
        tape.init(2, 3);
        String[] content = tape.getContentArray();

        int headPos = tape.getHeadPosition();
        for (int i = 0; i < headPos - Tape.SIZE_BESIDE_HEAD - 5; i++) {
            assertEquals("_", content[i], "Cell far left of head should be blank");
        }
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private static final int MAX_GRID_BASE = 3;

    /** Reference value for the assertions only - the TM itself never uses this. */
    private static long javaPower(int base, int exponent) {
        long result = 1;
        for (int i = 0; i < exponent; i++) result *= base;
        return result;
    }

    /** Tape contents without the surrounding blanks. */
    private static String trimmed(Tape tape) {
        StringBuilder sb = new StringBuilder();
        for (String c : tape.getContentArray()) sb.append(c);
        return sb.toString().replaceAll("^_+|_+$", "");
    }

    private static String repeat(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(s);
        return sb.toString();
    }
}
