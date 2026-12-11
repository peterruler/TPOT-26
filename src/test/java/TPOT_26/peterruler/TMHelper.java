package TPOT_26.peterruler;

import TPOT_26.power.Machine;

/** Test helper that runs the shared {@link Machine} to completion. */
final class TMHelper {

    private TMHelper() {}

    /** Run the full TM exponentiation and return the result (count of zeros on tape3) */
    static long runTMPower(int base, int exponent) {
        Machine m = new Machine(base, exponent);
        m.run();
        if (!Machine.FINAL_STATE.equals(m.getState())) {
            throw new AssertionError("TM halted in " + m.getState() + " on " + m.currentSymbols()
                + " instead of " + Machine.FINAL_STATE);
        }
        return m.getResult();
    }

    /** Run the full TM exponentiation and return the final state */
    static String runWithStates(int base, int exponent) {
        Machine m = new Machine(base, exponent);
        m.run();
        return m.getState();
    }
}