package org.oskari.util;

import org.json.JSONObject;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.impl.PackedCoordinateSequenceFactory;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

public class ObjectMapperProvider {

    public static final ObjectMapper OM;
    static {
        GeometryFactory gf = new GeometryFactory(PackedCoordinateSequenceFactory.DOUBLE_FACTORY);
        SimpleModule jtsModule = new SimpleModule();
        jtsModule.addSerializer(Geometry.class, new GeometrySerializer());
        jtsModule.addDeserializer(Geometry.class, new GeometryDeserializer(gf));
        SimpleModule jsonModule = new SimpleModule();
        jsonModule.addSerializer(JSONObject.class, new JSONObjectSerializer());
        // java.time support is built in to Jackson 3
        // keep Jackson 2 defaults: properties in declaration order, null for primitives is accepted
        OM = JsonMapper.builder()
                .disable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
                .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                .addModule(jtsModule)
                .addModule(jsonModule)
                .build();
    }

}
