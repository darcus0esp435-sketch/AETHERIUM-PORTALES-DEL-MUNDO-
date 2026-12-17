package com.aetherium.portales;

import org.junit.jupiter.api.Test;
import java.util.Set;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class PortalAccessPolicyTest {
    private final PortalAccessPolicy policy = new PortalAccessPolicy();

    @Test void requiresPermissionFactionAndInvitation() {
        var traveller = new PortalAccessPolicy.Traveller(UUID.randomUUID(),
                Set.of("aetherium.portal.trade"), Set.of("merchants"), true, false);
        var rule = new PortalAccessPolicy.PortalRule(PortalAccessPolicy.Category.TRADE,
                "aetherium.portal.trade", "merchants", true, true);
        assertTrue(policy.mayEnter(traveller, rule));
    }

    @Test void deniesMissingInvitationAndDisabledPortal() {
        var traveller = new PortalAccessPolicy.Traveller(UUID.randomUUID(), Set.of(), Set.of(), false, false);
        assertFalse(policy.mayEnter(traveller,
                new PortalAccessPolicy.PortalRule(PortalAccessPolicy.Category.WORLD, "", "", true, true)));
        assertFalse(policy.mayEnter(traveller,
                new PortalAccessPolicy.PortalRule(PortalAccessPolicy.Category.WORLD, "", "", false, false)));
    }
}