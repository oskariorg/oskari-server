package org.oskari.maplayer.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import fi.nls.oskari.util.IOHelper;
import fi.nls.oskari.util.JSONHelper;
import org.json.JSONObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class MapLayerTest {

    @Test
    public void testLayerJSONreadingAndWriting() throws Exception {
        final String layerJSON = IOHelper.readString(getClass().getResourceAsStream("MapLayer.json"));
        ObjectMapper mapper = JsonMapper.builder()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .changeDefaultPropertyInclusion(incl -> JsonInclude.Value.construct(JsonInclude.Include.NON_NULL, JsonInclude.Include.NON_NULL))
                .build();
        MapLayer layer = mapper.readValue(layerJSON, MapLayer.class);

        final String output = mapper.writeValueAsString(layer);
        final String expectedOutput = IOHelper.readString(getClass().getResourceAsStream("MapLayer-expected.json"));
        Assertions.assertTrue(JSONHelper.isEqual(new JSONObject(expectedOutput), new JSONObject(output)), "Serializing should match expected output");
    }
}