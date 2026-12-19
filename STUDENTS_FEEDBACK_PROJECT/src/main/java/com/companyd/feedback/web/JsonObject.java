package com.companyd.feedback.web;

/**
 * Builds a JSON object as text, for example {"id":5,"name":"EC2493"}.
 * We write JSON by hand instead of using a library; each put() returns this object
 * so calls can be chained.
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class JsonObject {

    private final StringBuilder text = new StringBuilder("{");
    private boolean first = true;

    private void key(String name) {
        if (!first) {
            text.append(',');
        }
        first = false;
        text.append(quote(name)).append(':');
    }

    public JsonObject put(String name, String value) {
        key(name);
        text.append(value == null ? "null" : quote(value));
        return this;
    }

    public JsonObject put(String name, long value) {
        key(name);
        text.append(value);
        return this;
    }

    public JsonObject put(String name, double value) {
        key(name);
        text.append(value);
        return this;
    }

    public JsonObject put(String name, boolean value) {
        key(name);
        text.append(value);
        return this;
    }

    /** Adds a value that is already JSON, such as another JsonObject or a JsonArray. */
    public JsonObject putJson(String name, Object json) {
        key(name);
        text.append(json == null ? "null" : json.toString());
        return this;
    }

    @Override
    public String toString() {
        return text.toString() + "}";
    }

    /** Puts quotes around text and escapes the characters JSON does not allow. */
    public static String quote(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"':
                    out.append("\\\"");
                    break;
                case '\\':
                    out.append("\\\\");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '\t':
                    out.append("\\t");
                    break;
                case '<':
                    out.append("\\u003c"); // safe to show inside HTML
                    break;
                default:
                    if (c < 32) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
            }
        }
        return out.append('"').toString();
    }
}
