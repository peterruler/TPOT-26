package TPOT_26.power;

import java.io.IOException;
import java.util.Arrays;

/**
 * Represents the physical tape of a Turing Machine.
 * Handles writing, reading, and head movement.
 */
public class Tape {

    public static final int MAX_SIZE_TAPE = 1000;
    public static final int SIZE_BESIDE_HEAD = 15;
    public static final int MAX_EXPONENT = 5;
    private static final String BLANK = "_";

    private final String[] content;
    private int headPosition;

    public Tape() {
        this.content = new String[MAX_SIZE_TAPE];
        Arrays.fill(content, BLANK);
        this.headPosition = MAX_SIZE_TAPE / 2;
    }

    /**
     * Initialize tape with the base and exponent.
     * Format: [0...0]_1_[0...0] where the count of zeros before '1' is base,
     * and count of zeros after '1' is exponent.
     */
    public boolean init(int base, int exponent) {
        if (base < 0 || exponent < 0) {
            throw new IllegalArgumentException("Base and exponent must be non-negative integers");
        }
        if (exponent > MAX_EXPONENT) {
            throw new IllegalArgumentException("Exponent must be <= " + MAX_EXPONENT);
        }

        // Build the input: base zeros, separator '1', exponent zeros
        int totalLength = base + 1 + exponent;
        String[] input = new String[totalLength];

        for (int i = 0; i < base; i++) {
            input[i] = "0";
        }
        input[base] = "1"; // separator
        for (int i = base + 1; i < totalLength; i++) {
            input[i] = "0";
        }

        // Write input starting at the head position; the head ends on the first cell
        int start = headPosition;
        if (start + totalLength >= MAX_SIZE_TAPE) {
            return false; // tape overflow
        }
        for (String symbol : input) {
            writeChar(symbol);
            moveHead("R");
        }
        headPosition = start;

        return true;
    }

    public String getChar() {
        return content[headPosition];
    }

    public String getCharAt(int index) {
        if (index < 0 || index >= MAX_SIZE_TAPE) {
            return BLANK;
        }
        return content[index];
    }

    public void writeChar(String symbol) {
        content[headPosition] = symbol;
    }

    public void moveHead(String direction) {
        if (direction == null) return;
        String dir = direction.toUpperCase();
        switch (dir) {
            case "L": headPosition--; break;
            case "R": headPosition++; break;
            // "S" means stay — do nothing
        }
    }

    /** Move head left until we hit a blank cell, then step right to position at first content */
    public void moveHeadLeft() {
        while (getChar().equals(BLANK) && headPosition > 0) {
            headPosition--;
        }
    }

    public int getHeadPosition() {
        return headPosition;
    }

    /** Head position relative to the tape's start cell (can be negative) */
    public int getRelativeHeadPosition() {
        return headPosition - MAX_SIZE_TAPE / 2;
    }

    /** Count the number of '0' symbols on this tape */
    public long countZeros() {
        long count = 0;
        for (String symbol : content) {
            if ("0".equals(symbol)) count++;
        }
        return count;
    }

    /** Get the visible portion of the tape around the head */
    public String getVisibleTape() {
        StringBuilder sb = new StringBuilder();
        for (int i = headPosition - SIZE_BESIDE_HEAD; i <= headPosition + SIZE_BESIDE_HEAD; i++) {
            sb.append(getCharAt(i));
        }
        return sb.toString();
    }

    public String[] getContentArray() {
        return content.clone();
    }
}