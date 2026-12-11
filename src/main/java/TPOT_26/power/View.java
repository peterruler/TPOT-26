package TPOT_26.power;

/**
 * Renders the Turing Machine as a flicker-free animated frame. Each frame is
 * built in one buffer and drawn over the previous one (cursor home, per-line
 * erase), so the head visibly moves and changed cells are highlighted.
 */
public class View {

    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String HOME = "\u001B[H";
    private static final String CLEAR_SCREEN = "\u001B[H\u001B[2J";
    private static final String ERASE_LINE = "\u001B[K";
    private static final String ERASE_BELOW = "\u001B[J";
    private static final String HIDE_CURSOR = "\u001B[?25l";
    private static final String SHOW_CURSOR = "\u001B[?25h";

    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String MAGENTA = "\u001B[35m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREY = "\u001B[90m";
    private static final String HEAD_BG = "\u001B[30;103m";   // black on bright yellow
    private static final String CHANGED_BG = "\u001B[30;102m"; // black on bright green

    private static final String[] LABELS = {"Band 1 [Eingabe] ", "Band 2 [Kopie]   ", "Band 3 [Ergebnis]"};

    private static final StringBuilder buffer = new StringBuilder();

    public static void clearConsole() {
        System.out.print(CLEAR_SCREEN + HIDE_CURSOR);
        System.out.flush();
    }

    public static void showCursor() {
        System.out.print(SHOW_CURSOR);
        System.out.flush();
    }

    /**
     * Draws one frame in place.
     * @param before symbols at the heads before the last step (null if none) - only used to
     *               highlight cells that were rewritten
     */
    public static void renderFrame(Machine m, String title, String[] previous) {
        buffer.setLength(0);
        buffer.append(HOME);
        line(YELLOW + BOLD + title + RESET);
        line("");
        line(stateColor(m.getState()) + BOLD + "  Zustand: [" + m.getState() + "]   Schritt: "
            + m.getSteps() + RESET + "   " + GREY + "Ergebnis (Band 3): " + RESET
            + BOLD + m.getResult() + RESET);
        line(GREY + repeat('─', 72) + RESET);
        for (int i = 0; i < 3; i++) {
            Tape t = m.getTape(i);
            line((i == 0 ? CYAN + BOLD : GREEN) + LABELS[i] + RESET + "  Kopf-Pos: "
                + String.format("%+d", t.getRelativeHeadPosition()));
            line("  " + tapeRow(t, previous == null ? null : previous[i]));
            line("  " + pointerRow());
        }
        line(GREY + repeat('─', 72) + RESET);
        if (m.isHalted()) {
            line(m.isStuck()
                ? RED + BOLD + "  Angehalten: keine Regel fuer (" + m.getState() + ", " + m.currentSymbols() + ")" + RESET
                : GREEN + BOLD + "  FERTIG!  Resultat: " + m.getResult() + RESET);
        } else {
            line("");
        }
        buffer.append(ERASE_BELOW);
        System.out.print(buffer);
        System.out.flush();
    }

    /** One row of 31 cells (15 left, head, 15 right) with the head cell highlighted. */
    static String tapeRow(Tape t, String previousSnapshot) {
        StringBuilder sb = new StringBuilder();
        int head = t.getHeadPosition();
        for (int i = head - Tape.SIZE_BESIDE_HEAD; i <= head + Tape.SIZE_BESIDE_HEAD; i++) {
            String c = t.getCharAt(i);
            boolean changed = previousSnapshot != null && i >= 0 && i < previousSnapshot.length()
                && !String.valueOf(previousSnapshot.charAt(i)).equals(c);
            String style = i == head ? HEAD_BG : changed ? CHANGED_BG : ("_".equals(c) ? GREY : BOLD);
            sb.append(style).append(' ').append(c).append(' ').append(RESET);
        }
        return sb.toString();
    }

    private static String pointerRow() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Tape.SIZE_BESIDE_HEAD; i++) sb.append("   ");
        sb.append(YELLOW).append(BOLD).append(" ^ ").append(RESET);
        return sb.toString();
    }

    /** Snapshot of a tape's contents as a string, for change highlighting. */
    public static String snapshot(Tape t) {
        StringBuilder sb = new StringBuilder();
        for (String c : t.getContentArray()) sb.append(c);
        return sb.toString();
    }

    private static String stateColor(String state) {
        switch (state) {
            case "q1": return YELLOW;
            case "q2": return MAGENTA;
            case "q3": return CYAN;
            case "q4": return BLUE;
            case "q5": return GREEN;
            case "q6": return MAGENTA;
            case "q7": return CYAN;
            case "qf": return RED;
            default: return BLUE;
        }
    }

    private static void line(String s) {
        buffer.append(s).append(ERASE_LINE).append('\n');
    }

    private static String repeat(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }
}