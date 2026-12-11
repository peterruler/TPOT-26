package TPOT_26.power;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * The 3-tape Turing Machine M_pow for exponentiation (base^exponent, any base, exponent 0..5).
 * Holds tapes, state and step counter and executes one transition at a time,
 * so UI and tests share one implementation.
 */
public class Machine {

    public static final String START_STATE = "q0";
    public static final String FINAL_STATE = "qf";

    private final Tape[] tapes = {new Tape(), new Tape(), new Tape()};
    private final Rules rules = new Rules();
    private String state = START_STATE;
    private int steps;
    private boolean stuck;

    /** @throws IllegalArgumentException if the input does not fit on the tape */
    public Machine(int base, int exponent) {
        if (!tapes[0].init(base, exponent)) {
            throw new IllegalArgumentException("Band zu klein fuer diese Eingabe.");
        }
    }

    public boolean isHalted() {
        return stuck || FINAL_STATE.equals(state);
    }

    /** Executes one transition. @return false if the machine halted (no rule or final state) */
    public boolean step() {
        if (isHalted()) return false;
        JsonNode rule = rules.getRule(state, currentSymbols());
        if (rule == null || !rule.isObject()) {
            stuck = true;
            return false;
        }
        for (int i = 0; i < tapes.length; i++) {
            String name = "tape" + (i + 1);
            tapes[i].writeChar(Rules.getWrite(rule, name));
            tapes[i].moveHead(Rules.getDirection(rule, name));
        }
        state = Rules.getNextState(rule);
        steps++;
        return true;
    }

    /** Runs until the machine halts. */
    public void run() {
        while (step()) { /* keep stepping */ }
    }

    /** Result = number of '0' symbols on tape 3. */
    public long getResult() {
        return tapes[2].countZeros();
    }

    public String currentSymbols() {
        return tapes[0].getChar() + tapes[1].getChar() + tapes[2].getChar();
    }

    public Tape getTape(int index) { return tapes[index]; }
    public String getState() { return state; }
    public int getSteps() { return steps; }
    public boolean isStuck() { return stuck; }

    /**
     * Convenience: runs the Turing Machine for base^exponent to completion and returns
     * the number of zeros on tape 3. The result comes from the transition rules only.
     *
     * @throws IllegalArgumentException if the input is invalid or does not fit on the tape
     * @throws IllegalStateException if the machine halts without reaching the final state
     * @throws ArrayIndexOutOfBoundsException if the result does not fit on the tape
     */
    public static long power(int base, int exponent) {
        Machine m = new Machine(base, exponent);
        m.run();
        if (m.isStuck()) {
            throw new IllegalStateException("Keine Regel fuer (" + m.getState() + ", " + m.currentSymbols() + ")");
        }
        return m.getResult();
    }
}
