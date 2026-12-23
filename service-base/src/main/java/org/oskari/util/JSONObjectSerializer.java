package org.oskari.util;

import java.util.Collection;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.SerializationContext;

public class JSONObjectSerializer extends ValueSerializer<JSONObject> {

    @Override
    public void serialize(JSONObject value, JsonGenerator gen, SerializationContext serializers) throws JacksonException {
        writeValue(value, gen);
    }

    private static void writeValue(Object value, JsonGenerator gen) throws JacksonException {
        if (value == null || value.equals(null)) {
            gen.writeNull();
        } else if (value instanceof String) {
            gen.writeString(value.toString());
        } else if (value instanceof Integer i) {
            gen.writeNumber(i);
        } else if (value instanceof Long l) {
            gen.writeNumber(l);
        } else if (value instanceof Number n) {
            gen.writeNumber(n.doubleValue());
        } else if (value instanceof Boolean b) {
            gen.writeBoolean(b);
        } else if (value instanceof Enum<?> e) {
            gen.writeString(e.name());
        } else if (value instanceof JSONObject j) {
            gen.writeStartObject();
            for (String key : j.keySet()) {
                gen.writeName(key);
                writeValue(j.opt(key), gen);
            }
            gen.writeEndObject();
        } else if (value instanceof JSONArray a) {
            gen.writeStartArray();
            for (Object o : a) {
                writeValue(o, gen);
            }
            gen.writeEndArray();
        } else if (value instanceof Map m) {
            writeValue(new JSONObject(m), gen);
        } else if (value instanceof Collection c) {
            writeValue(new JSONArray(c), gen);
        } else if (value.getClass().isArray()) {
            writeValue(new JSONArray(value), gen);
        } else {
            writeValue(value.toString(), gen);
        }
    }

}
