package com.companyd.feedback.web;

/**
 * Builds a JSON list as text, for example [1,2,3] or [{"id":1},{"id":2}].
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class JsonArray {

    private final StringBuilder text = new StringBuilder("[");
    private boolean first = true;

    private void comma() {
        if (!first) {
            text.append(',');
        }
        first = false;
    }

    public JsonArray add(String value) {
        comma();
        text.append(value == null ? "null" : JsonObject.quote(value));
        return this;
    }

    public JsonArray add(long value) {
        comma();
        text.append(value);
        return this;
    }

    /** Adds a JsonObject or JsonArray. */
    public JsonArray addJson(Object json) {
        comma();
        text.append(json.toString());
        return this;
    }

    @Override
    public String toString() {
        return text.toString() + "]";
    }
}
