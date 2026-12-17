package com.aetherium.portales;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.Set;
import java.util.stream.Collectors;

/** Server-side travel gate. It validates access immediately before teleporting. */
public final class PortalTravelService {
    public enum Result { ARRIVED, UNKNOWN_PORTAL, WRONG_SOURCE_WORLD, ACCESS_DENIED, RIFT_JOIN_REQUIRED, DESTINATION_UNAVAILABLE, TELEPORT_FAILED }
    private final JavaPlugin plugin;
    private final PortalRegistry registry;
    public PortalTravelService(JavaPlugin plugin, PortalRegistry registry) { this.plugin=plugin; this.registry=registry; }

    public Result travel(Player player, String portalId) {
        var found = registry.find(portalId);
        if (found.isEmpty()) return Result.UNKNOWN_PORTAL;
        var portal = found.get();
        // Temporary Grietas must enter through the tier-aware participation API, never generic travel.
        if (portal.lifecycle() == PortalRegistry.Lifecycle.TEMPORARY) return Result.RIFT_JOIN_REQUIRED;
        if (!player.getWorld().getName().equalsIgnoreCase(portal.sourceWorld())) return Result.WRONG_SOURCE_WORLD;
        Set<String> permissions = player.getEffectivePermissions().stream().filter(p -> p.getValue())
                .map(p -> p.getPermission()).collect(Collectors.toUnmodifiableSet());
        var traveller = new PortalAccessPolicy.Traveller(player.getUniqueId(), permissions, Set.of(),
                player.hasPermission("aetherium.portals.invited."+portalId), player.hasPermission("aetherium.portals.admin"));
        if (!registry.mayEnter(portalId, traveller)) return Result.ACCESS_DENIED;
        World destination = Bukkit.getWorld(portal.destinationWorld());
        if (destination == null) return Result.DESTINATION_UNAVAILABLE;
        return player.teleport(destination.getSpawnLocation()) ? Result.ARRIVED : Result.TELEPORT_FAILED;
    }
}
