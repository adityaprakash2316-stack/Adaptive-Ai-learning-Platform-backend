package com.smart.tutor.service;

/**
 * Feeds raw JSON text in incrementally (as it streams from Groq) and emits
 * decoded characters belonging to one target field's string value (here,
 * always "hint" -- see hint_verification_system.md's schema, where "hint"
 * is deliberately listed first) as soon as they're available, handling JSON
 * string escapes (\", \\, \n, etc.) correctly. Stops emitting once that
 * field's closing quote is seen. Deliberately tolerant: if the target key
 * never appears where expected (a malformed or reordered response), this
 * just emits nothing -- the caller still gets the complete raw text at the
 * end and parses/validates it exactly as the non-streaming path always has,
 * so a parsing miss here only costs the live-preview effect, never
 * correctness.
 */
public class JsonFieldStreamExtractor {

    private enum State { SEEKING_KEY, SEEKING_COLON, SEEKING_VALUE_QUOTE, IN_VALUE, DONE }

    private final String targetKey;
    private State state = State.SEEKING_KEY;
    private final StringBuilder keyProbe = new StringBuilder();
    private boolean pendingEscape = false;

    public JsonFieldStreamExtractor(String targetKey) {
        this.targetKey = "\"" + targetKey + "\"";
    }

    /** Returns any newly-decoded characters of the target field's value found in this chunk (may be empty). */
    public String feed(String chunk) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < chunk.length(); i++) {
            char c = chunk.charAt(i);
            switch (state) {
                case SEEKING_KEY -> {
                    keyProbe.append(c);
                    if (keyProbe.length() > targetKey.length()) {
                        keyProbe.deleteCharAt(0);
                    }
                    if (keyProbe.toString().equals(targetKey)) {
                        state = State.SEEKING_COLON;
                    }
                }
                case SEEKING_COLON -> {
                    if (c == ':') state = State.SEEKING_VALUE_QUOTE;
                }
                case SEEKING_VALUE_QUOTE -> {
                    if (c == '"') state = State.IN_VALUE;
                }
                case IN_VALUE -> {
                    if (pendingEscape) {
                        out.append(unescape(c));
                        pendingEscape = false;
                    } else if (c == '\\') {
                        pendingEscape = true;
                    } else if (c == '"') {
                        state = State.DONE;
                    } else {
                        out.append(c);
                    }
                }
                case DONE -> { /* ignore the rest -- other fields, not our concern */ }
            }
        }
        return out.toString();
    }

    private char unescape(char c) {
        return switch (c) {
            case 'n' -> '\n';
            case 't' -> '\t';
            case 'r' -> '\r';
            default -> c; // \" \\ \/ etc. -- literal char is correct
        };
    }
}