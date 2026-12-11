package TPOT_26.power;

import java.util.Scanner;

/**
 * Main entry point for the Turing Machine exponentiation demo.
 * Features animated tape visualization with colors and clear-redraw effect.
 */
public class App {

    private static final long FRAME_DELAY_MS = 100;
    private static final long FAST_FRAME_DELAY_MS = 8;
    private static final int SLOW_FRAMES = 60; // animate slowly at first, then speed up long runs
    private static final Scanner scanner = new Scanner(System.in);

    // ANSI color codes (same as View.java for consistency)
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";
    private static final String WHITE = "\u001B[37m";
    private static final String BRIGHT_WHITE = BOLD + "\u001B[97m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String BRIGHT_GREEN = BOLD + "\u001B[92m";
    private static final String BRIGHT_BLACK = "\u001B[90m";

    public static void main(String[] args) {
        displayBanner();
        try {
            runLoop();
        } catch (Exception e) {
            System.out.println(RED + BOLD + "Fehler: " + e.getMessage() + RESET);
        } finally {
            System.out.println(YELLOW + "\nProgramm beendet." + RESET);
            scanner.close();
        }
    }

    private static void runLoop() {
        do {
            System.out.println(YELLOW + BOLD + (
                "\nBitte Modus waehlen & Basis/Exponent eingeben:\n" +
                "  [1] = Schritt-fuer-Schritt (jeden Schritt mit Enter bestaetigen)\n" +
                "  [0] = Laufmodus (animiert, Ausgabe am Ende)\n" +
                "  Exponent max = " + Tape.MAX_EXPONENT
            ) + RESET);

            int runMode = readInt("Modus (1=Step / 0=Lauf): ", 0, 1);
            int base = readInt("Basis: ", 0, Integer.MAX_VALUE);
            int exponent = readInt("Exponent (max " + Tape.MAX_EXPONENT + "): ", 0, Tape.MAX_EXPONENT);

            runTuringMachine(base, exponent, runMode);
        } while (askContinue());
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(BRIGHT_WHITE + prompt + RESET);
            try {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) return value;
                System.out.println(RED + "Bitte Zahl zwischen " + min + " und " + max + " eingeben." + RESET);
            } catch (NumberFormatException e) {
                System.out.println(RED + "Ungültige Eingabe, bitte wiederholen." + RESET);
            }
        }
    }

    private static boolean askContinue() {
        System.out.print(YELLOW + BOLD + "\nNoch eine Rechnung? (j/n): " + RESET);
        String answer = scanner.nextLine().trim().toLowerCase();
        return !answer.equals("n") && !answer.equals("nein");
    }

    private static void runTuringMachine(int base, int exponent, int runMode) {
        Machine m;
        try {
            m = new Machine(base, exponent);
        } catch (IllegalArgumentException e) {
            System.out.println(RED + "Fehler: " + e.getMessage() + RESET);
            return;
        }
        String title = base + "^" + exponent + "  --  Turing-Maschine M_pow";
        View.clearConsole();
        try {
            View.renderFrame(m, title, null);
            while (!m.isHalted()) {
                String[] before = {View.snapshot(m.getTape(0)), View.snapshot(m.getTape(1)), View.snapshot(m.getTape(2))};
                try {
                    m.step();
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println(RED + "Fehler: Band-Ende erreicht." + RESET);
                    return;
                }
                View.renderFrame(m, title, before);
                if (runMode == 1) {
                    System.out.print(BRIGHT_BLACK + "  [Enter] naechster Schritt, [q] Abbruch: " + RESET);
                    if (scanner.nextLine().trim().equalsIgnoreCase("q")) break;
                } else {
                    sleep(m.getSteps() <= SLOW_FRAMES ? FRAME_DELAY_MS : FAST_FRAME_DELAY_MS);
                }
            }
        } finally {
            View.showCursor();
        }
        System.out.println(CYAN + BOLD + "\n  " + base + "^" + exponent + " = " + m.getResult()
            + "  (" + m.getSteps() + " Schritte)" + RESET);
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }


    private static void displayBanner() {
        String banner = YELLOW + BOLD + (
            "\n" +
            "########   #     #  #######  #     #  #######  #######\n" +
            "#     #   ##    #  #        #     #  #        #     #\n" +
            "#     #   # #   #  #        #     #  #        #     #\n" +
            "########  #  #  #  #####    #######  #####    #     #\n" +
            "#         #   # #  #        #     #  #        #     #\n" +
            "#         #    ##  #        #     #  #        #     #\n" +
            "#         #     #  #######  #     #  #######  #######\n" +
            "                                                      "
        ) + RESET;

        System.out.println(banner);
        System.out.println(CYAN + BOLD + ("       Turing Machine Potenzierung (Base^Exponent) -- v1.0\n       Max Exponent = " + Tape.MAX_EXPONENT + "\n\n") + RESET);
    }
}