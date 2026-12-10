package org.oskari.map.myfeatures.input;

import java.io.File;

import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.referencing.CRS;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;

import org.oskari.maplayer.GeoJSONStringReader;

import fi.nls.oskari.service.ServiceException;

public class GeoJSONParser implements FeatureCollectionParser {

    public static final String SUFFIX = "GEOJSON";

    @Override
    public String getSuffix() {
        return SUFFIX;
    }

    @Override
    public SimpleFeatureCollection parse(File file, CoordinateReferenceSystem sourceCRS,
            CoordinateReferenceSystem targetCRS) throws ServiceException {
        try {
            SimpleFeatureCollection src = GeoJSONStringReader.readGeoJSON(file, sourceCRS);
            sourceCRS = src.getSchema().getCoordinateReferenceSystem();
            return CRS.equalsIgnoreMetadata(sourceCRS, targetCRS)
                ? src
                : FeatureCollectionParsers.read(() -> src, sourceCRS, targetCRS);
        } catch (ServiceException e) {
            // forward error on read: if in file FeatureParseException. if in service ServiceException
            throw e;
        } catch (Exception e) {
            throw new FeatureParseException("Failed to parse GeoJSON: " + e.getMessage(),
                    FeatureParseException.ErrorType.PARSER, FeatureParseException.ErrorType.INVALID_FORMAT);
        }
    }

}
