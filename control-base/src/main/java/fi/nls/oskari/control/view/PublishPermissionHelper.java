package fi.nls.oskari.control.view;

import fi.nls.oskari.control.ActionException;
import fi.nls.oskari.control.ActionParamsException;
import org.oskari.user.User;
import fi.nls.oskari.domain.map.OskariLayer;
import fi.nls.oskari.domain.map.myfeatures.MyFeaturesLayer;
import fi.nls.oskari.domain.map.userlayer.UserLayer;
import fi.nls.oskari.log.LogFactory;
import fi.nls.oskari.log.Logger;
import fi.nls.oskari.map.layer.OskariLayerService;
import fi.nls.oskari.service.OskariComponentManager;
import fi.nls.oskari.util.ConversionHelper;

import org.json.JSONArray;
import org.json.JSONObject;
import org.oskari.map.myfeatures.service.MyFeaturesService;
import org.oskari.map.userlayer.service.UserLayerDbService;
import org.oskari.permissions.PermissionService;
import org.oskari.permissions.model.*;
import org.oskari.service.util.ServiceFactory;

import java.util.Optional;
import java.util.UUID;

/**
 * Created by SMAKINEN on 17.8.2015.
 */
public class PublishPermissionHelper {

    private static final Logger LOG = LogFactory.getLogger(PublishPermissionHelper.class);

    private UserLayerDbService userLayerService = null;
    private MyFeaturesService myFeaturesService = null;
    private OskariLayerService layerService = null;
    private PermissionService permissionsService = null;

    private static final String PREFIX_USERLAYER = "userlayer_";
    private static final String PREFIX_MYFEATURES = "myf_";

    public void init() {
        if (userLayerService == null) {
            setUserLayerService(OskariComponentManager.getComponentOfType(UserLayerDbService.class));
        }

        if (myFeaturesService == null) {
            setMyFeaturesService(OskariComponentManager.getComponentOfType(MyFeaturesService.class));
        }

        if (permissionsService == null) {
            setPermissionsService(OskariComponentManager.getComponentOfType(PermissionService.class));
        }

        if (layerService == null) {
            setOskariLayerService(ServiceFactory.getMapLayerService());
        }
    }

    public void setUserLayerService(final UserLayerDbService service) {
        userLayerService = service;
    }

    public void setMyFeaturesService(final MyFeaturesService service) {
        myFeaturesService = service;
    }

    public void setPermissionsService(final PermissionService service) {
        permissionsService = service;
    }
    public void setOskariLayerService(final OskariLayerService service) {
        layerService = service;
    }

    JSONArray getPublishableLayers(final JSONArray selectedLayers, final User user) throws ActionException {
        if(selectedLayers == null || user == null) {
            throw new ActionParamsException("Could not get selected layers");
        }
        final JSONArray filteredList = new JSONArray();
        LOG.debug("Selected layers:", selectedLayers);

        try {
            for (int i = 0; i < selectedLayers.length(); ++i) {
                JSONObject layer = selectedLayers.getJSONObject(i);
                final String layerId = layer.optString("id");
                if (layerId.startsWith(PREFIX_USERLAYER)) {
                    // check publish rights for user layer
                    if (hasRightToPublishUserLayer(layerId, user)) {
                        filteredList.put(layer);
                    }
                } else if (layerId.startsWith(PREFIX_MYFEATURES)) {
                    if (hasRightToPublishMyFeaturesLayer(layerId, user)) {
                        filteredList.put(layer);
                    }
                } else if (hasRightToPublishLayer(layerId, user)) {
                    // check publish right for normal layer
                    filteredList.put(layer);
                }
            }
        } catch (Exception e) {
            LOG.error(e, "Error parsing layers from published layers", selectedLayers);
        }
        LOG.debug("Filtered layers:", filteredList);
        return filteredList;
    }

    private boolean hasRightToPublishUserLayer(final String layerId, final User user) {
        final long id = ConversionHelper.getLong(layerId.substring(PREFIX_USERLAYER.length()), -1);
        if (id == -1) {
            LOG.warn("Error parsing layerId:", layerId);
            return false;
        }
        final UserLayer userLayer = userLayerService.getUserLayerById(id);
        if (userLayer.isOwnedBy(user.getUuid())) {
            userLayerService.updatePublisherName(id, user.getUuid(), user.getScreenname());
            return true;
        } else {
            return false;
        }
    }

    private boolean hasRightToPublishMyFeaturesLayer(final String layerId, final User user) {
        Optional<UUID> myFeaturesLayerId = MyFeaturesLayer.parseLayerId(layerId);
        if (myFeaturesLayerId.isEmpty()) {
            return false;
        }
        MyFeaturesLayer myFeaturesLayer = myFeaturesService.getLayer(myFeaturesLayerId.get());
        if (myFeaturesLayer != null && myFeaturesLayer.getOwnerUuid().equals(user.getUuid())) {
            myFeaturesLayer.setPublished(true);
            myFeaturesService.updateLayer(myFeaturesLayer);
            return true;
        }
        return false;
    }

    private boolean hasRightToPublishLayer(final String layerId, final User user) {
        // layerId might be external so don't use it straight up
        int id = ConversionHelper.getInt(layerId, -1);
        if (id == -1) {
            // invalid id
            LOG.warn("Invalid layer with id:", layerId);
            return false;
        }
        final OskariLayer layer = layerService.find(id);
        if (layer == null) {
            LOG.warn("Couldn't find layer with id:", id);
            return false;
        }
        boolean hasPermission = permissionsService.findResource(ResourceType.maplayer, Integer.toString(layer.getId()))
                .filter(r -> r.hasPermission(user, PermissionType.PUBLISH)).isPresent();
        if (!hasPermission) {
            LOG.warn("User tried to publish layer with no publish permission. LayerID:", layerId, "- User:", user);
        }
        return hasPermission;
    }
}
