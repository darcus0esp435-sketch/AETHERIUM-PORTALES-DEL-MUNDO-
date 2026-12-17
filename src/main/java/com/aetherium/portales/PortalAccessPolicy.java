package com.aetherium.portales;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Server-authoritative access rules for inter-world and civilization portals. */
public final class PortalAccessPolicy {
    public enum Category { WORLD, CIVILIZATION, EXPLORATION, TRADE, CONFLICT, EXPEDITION }

    public record Traveller(UUID playerId, Set<String> permissions, Set<String> factionIds,
                            boolean invited, boolean administrator) {
        public Traveller {
            if (playerId == null) throw new IllegalArgumentException("Jugador requerido.");
            permissions = permissions == null ? Set.of() : Set.copyOf(permissions);
            if (factionIds == null) factionIds = Set.of();
            else factionIds = factionIds.stream().map(id -> id.toLowerCase(Locale.ROOT)).collect(java.util.stream.Collectors.toUnmodifiableSet());
        }
        public boolean hasPermission(String permission) { return permissions.contains(permission); }
    }

    public record PortalRule(Category category, String requiredPermission,
                             String requiredFactionId, boolean invitationRequired,
                             boolean enabled) {}

    public boolean mayEnter(Traveller traveller, PortalRule rule) {
        if (traveller == null || rule == null || !rule.enabled()) return false;
        if (traveller.administrator()) return true;
        if (rule.requiredPermission() != null && !rule.requiredPermission().isBlank()
                && !traveller.hasPermission(rule.requiredPermission())) return false;
        if (rule.requiredFactionId() != null && !rule.requiredFactionId().isBlank()
                && !traveller.factionIds().contains(rule.requiredFactionId().toLowerCase(Locale.ROOT))) return false;
        return !rule.invitationRequired() || traveller.invited();
    }
}
