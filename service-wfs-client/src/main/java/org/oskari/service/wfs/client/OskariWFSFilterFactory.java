package org.oskari.service.wfs.client;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import fi.nls.oskari.domain.map.OskariLayer;
import fi.nls.oskari.domain.map.wfs.WFSLayerCapabilities;
import fi.nls.oskari.service.ServiceRuntimeException;
import org.geotools.factory.CommonFactoryFinder;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.geotools.referencing.CRS;
import org.json.JSONObject;
import org.geotools.api.filter.Filter;
import org.geotools.api.filter.FilterFactory;

public class OskariWFSFilterFactory {
    private static FilterFactory ff = CommonFactoryFinder.getFilterFactory();
    private static final ObjectMapper OBJECT_MAPPER = JsonMapper.builder()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true)
            .build();

    protected static Filter getBBOXFilter (OskariLayer layer, ReferencedEnvelope bbox) {
        WFSLayerCapabilities caps = new WFSLayerCapabilities(layer.getCapabilities());
        String geomName = caps.getGeometryAttribute();
        return ff.bbox(geomName,
                bbox.getMinX(), bbox.getMinY(),
                bbox.getMaxX(), bbox.getMaxY(),
                CRS.toSRS(bbox.getCoordinateReferenceSystem()));
    }
    protected static Filter getAttributeFilter(JSONObject filterJson) {
        return getAttributeFilter(filterJson.toString());
    }
    protected static Filter getAttributeFilter(String filterJson) {
        OskariWFSFilter filter = readJSONFilter(filterJson);
        return filter.getFilter();
    }

    private static OskariWFSFilter readJSONFilter(String json) {
        try {
            return OBJECT_MAPPER.readValue(json, OskariWFSFilter.class);
        } catch (Exception ex) {
            throw new ServiceRuntimeException("Coudn't parse filter from: " + json, ex);
        }
    }
    protected static Filter appendFilter(final Filter main, final Filter toAppend) {
        if (main == null) {
            return toAppend;
        } else if (toAppend == null) {
            return main;
        } else {
            return ff.and(main, toAppend);
        }
    }
}
