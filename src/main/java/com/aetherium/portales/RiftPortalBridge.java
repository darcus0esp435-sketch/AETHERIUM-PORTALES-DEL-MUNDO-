package com.aetherium.portales;

import java.util.Objects;

/**
 * Adapter boundary for AETHERIUM-GRIETAS. Permanent world portals remain independent;
 * this adapter registers only one-hour temporary rift portals.
 */
public final class RiftPortalBridge {
    private final PortalRegistry portals;

    public RiftPortalBridge(PortalRegistry portals) {
        this.portals = Objects.requireNonNull(portals);
    }

    public PortalRegistry.Portal register(String riftId, String originWorld,
                                          String riftWorld) {
        String portalId = "rift:" + requireId(riftId);
        return portals.registerRift(portalId, originWorld, riftWorld, "RIFT");
    }

    public boolean close(String riftId) { return portals.removeTemporary("rift:" + requireId(riftId)); }

    public boolean isRegistered(String riftId) {
        return portals.find("rift:" + requireId(riftId))
                .filter(p -> p.lifecycle() == PortalRegistry.Lifecycle.TEMPORARY)
                .isPresent();
    }

    public void expireDuePortals() {
        portals.expireTemporaryPortals();
    }

    private static String requireId(String id) {
        if (id == null || !id.matches("[a-z0-9_.:-]{2,90}"))
            throw new IllegalArgumentException("ID de Grieta inválido.");
        return id;
    }
}
