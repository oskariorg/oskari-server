package fi.nls.oskari.map.style;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.SerializationFeature;

import java.util.Arrays;
import java.util.List;

import fi.nls.oskari.domain.map.OskariLayer;
import fi.nls.oskari.domain.map.style.VectorStyle;
import fi.nls.oskari.service.ServiceRuntimeException;

import static fi.nls.oskari.domain.map.OskariLayer.*;

public class VectorStyleHelper {
    private static final List<String> TYPES = Arrays.asList(TYPE_WFS, TYPE_3DTILES, TYPE_VECTOR_TILE);
    private static final ObjectMapper OBJECT_MAPPER = JsonMapper.builder()
            .configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .changeDefaultPropertyInclusion(incl -> JsonInclude.Value.construct(JsonInclude.Include.NON_NULL, JsonInclude.Include.NON_NULL))
            .build();
    public static VectorStyle readJSON(String json) {
        try {
            return OBJECT_MAPPER.readValue(json, VectorStyle.class);
        } catch (Exception ex) {
            throw new ServiceRuntimeException("Coudn't parse vector style from: " + json, ex);
        }
    }

    public static String writeJSON(List<VectorStyle> style) {
        try {
            return OBJECT_MAPPER.writeValueAsString(style);
        } catch (Exception ex) {
            throw new ServiceRuntimeException("Coudn't write vector styles to JSON", ex);
        }
    }
    public static String writeJSON(VectorStyle style) {
        try {
            return OBJECT_MAPPER.writeValueAsString(style);
        } catch (Exception ex) {
            throw new ServiceRuntimeException("Coudn't write vector style to JSON", ex);
        }
    }

    public static boolean isVectorLayer (OskariLayer layer) {
        return TYPES.contains(layer.getType());
    }
}
