package com.companyd.feedback.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Tests for the JSON helpers (TC-WEB-01, TC-WEB-02).
 * Branch: feature/d2-quality-assurance (Munasinghe)
 */
public class JsonObjectTest {

    @Test
    public void buildsObjectsAndLists() { // TC-WEB-01
        JsonArray list = new JsonArray().add(1).add("a");
        String json = new JsonObject().put("id", 5).put("ok", true).put("name", (String) null)
                .putJson("items", list).toString();
        assertEquals("{\"id\":5,\"ok\":true,\"name\":null,\"items\":[1,\"a\"]}", json);
    }

    @Test
    public void escapesSpecialCharacters() { // TC-WEB-02
        assertEquals("\"say \\\"hi\\\"\\n\\u003cb>\"", JsonObject.quote("say \"hi\"\n<b>"));
    }
}
