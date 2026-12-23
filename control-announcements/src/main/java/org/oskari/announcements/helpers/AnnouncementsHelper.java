package org.oskari.announcements.helpers;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.SerializationFeature;
import fi.nls.oskari.service.ServiceRuntimeException;
import org.oskari.announcements.model.Announcement;

import java.util.List;


public class AnnouncementsHelper {
    private static final ObjectMapper OBJECT_MAPPER = JsonMapper.builder()
            .configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .changeDefaultPropertyInclusion(incl -> JsonInclude.Value.construct(JsonInclude.Include.NON_NULL, JsonInclude.Include.NON_NULL))
            .build();
    public static Announcement readJSON(String json) {
        try {
            return OBJECT_MAPPER.readValue(json, Announcement.class);
        } catch (Exception ex) {
            throw new ServiceRuntimeException("Coudn't parse announcement from: " + json, ex);
        }
    }

    public static String writeJSON(List<Announcement> announcement) {
        try {
            return OBJECT_MAPPER.writeValueAsString(announcement);
        } catch (Exception ex) {
            throw new ServiceRuntimeException("Coudn't write announcement to JSON", ex);
        }
    }
}
