package TPOT_26.power;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Iterator;

/**
 * Loads and queries the Turing Machine transition rules from JSON.
 */
public class Rules {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private JsonNode rules;

    public Rules() {
        loadRules();
    }

    private void loadRules() {
        try (InputStream in = getClass().getResourceAsStream("/rules/rules_power.json");
             BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            if (in == null) {
                throw new RuntimeException("Failed to find rules_power.json on classpath");
            }
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            rules = objectMapper.readTree(sb.toString());
        } catch (IOException e) {
            throw new RuntimeException("Failed to load TM transition rules", e);
        }
    }

    /**
     * Get a rule for the given state and combined tape symbol.
     * Pattern keys support wildcards:
     *   '_' matches any single character (blank, zero, or marker)
     *   '.' matches only non-blank characters
     * Returns null if no matching rule exists (handled gracefully by the TM).
     */
    public JsonNode getRule(String state, String tapeSymbols) {
        JsonNode stateNode = rules.get(state);
        if (stateNode == null || !stateNode.isObject()) return null;

        ObjectNode stateObj = (ObjectNode) stateNode;
        Iterator<String> fieldNames = stateObj.fieldNames();
        while (fieldNames.hasNext()) {
            String key = fieldNames.next();
            if (matchesPattern(key, tapeSymbols)) {
                return stateObj.get(key);
            }
        }
        return null; // No rule found — TM should halt gracefully
    }

    /**
     * Check if a pattern key matches the actual tape symbols.
     * Each character in the 3-char key corresponds to one tape's current symbol.
     * '_' is a wildcard for any character, '.' matches only non-blank characters.
     */
    private boolean matchesPattern(String key, String actual) {
        if (key.length() != actual.length()) return false;
        for (int i = 0; i < key.length(); i++) {
            char pk = key.charAt(i);
            char pa = actual.charAt(i);
            if (pk == '_') continue;       // wildcard: matches anything
            if (pk == '.') {
                if (pa == '_') return false; // '.' means non-blank only
            } else {
                if (pk != pa) return false;  // literal match required
            }
        }
        return true;
    }

    /** Get the write action for a specific tape from a rule */
    public static String getWrite(JsonNode rule, String tapeName) {
        JsonNode tapeField = rule.get(tapeName);
        if (tapeField == null) return "_";
        return tapeField.path("write").asText("_");
    }

    /** Get the direction (L/R/S) for a specific tape from a rule */
    public static String getDirection(JsonNode rule, String tapeName) {
        JsonNode tapeField = rule.get(tapeName);
        if (tapeField == null) return "S";
        return tapeField.path("direction").asText("S");
    }

    /** Get the next state from a rule */
    public static String getNextState(JsonNode rule) {
        return rule.path("transition").asText();
    }
}