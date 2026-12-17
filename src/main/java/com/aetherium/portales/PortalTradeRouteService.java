package com.aetherium.portales;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;

/** Permanent-portal allowlist for civilization caravans and inter-world merchant traffic. */
public final class PortalTradeRouteService {
    private final JavaPlugin plugin;
    private final PortalRegistry portals;
    private final File file;
    private final Set<String> enabled = new HashSet<>();

    public PortalTradeRouteService(JavaPlugin plugin, PortalRegistry portals) {
        this.plugin = plugin;
        this.portals = portals;
        this.file = new File(plugin.getDataFolder(), "portal-trade-routes.yml");
    }

    public synchronized void load() {
        enabled.clear();
        if (!file.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        for (String id : yaml.getStringList("enabled-portals")) {
            var portal = portals.find(id);
            if (portal.isPresent() && portal.get().lifecycle() == PortalRegistry.Lifecycle.PERMANENT)
                enabled.add(id);
            else plugin.getLogger().warning("Ruta comercial ignorada: el portal no existe o no es permanente: " + id);
        }
        save();
    }

    public synchronized void setEnabled(String portalId, boolean value) {
        var portal = portals.find(portalId).orElseThrow(() -> new IllegalArgumentException("Portal desconocido."));
        if (portal.lifecycle() != PortalRegistry.Lifecycle.PERMANENT)
            throw new IllegalArgumentException("Solo los portales permanentes pueden transportar caravanas comerciales.");
        if (value) enabled.add(portalId); else enabled.remove(portalId);
        save();
    }

    public synchronized boolean isEnabled(String portalId) {
        return enabled.contains(portalId) && portals.find(portalId)
                .map(p -> p.lifecycle() == PortalRegistry.Lifecycle.PERMANENT).orElse(false);
    }

    public synchronized boolean canDispatchCaravan(String portalId, String sourceWorld, String destinationWorld) {
        if (!isEnabled(portalId)) return false;
        var portal = portals.find(portalId).orElse(null);
        return portal != null && portal.sourceWorld().equals(sourceWorld)
                && portal.destinationWorld().equals(destinationWorld);
    }

    public synchronized Set<String> enabledRoutes() { return Set.copyOf(enabled); }

    public synchronized void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("enabled-portals", enabled.stream().sorted().toList());
        try {
            if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs())
                throw new IOException("No se pudo crear el directorio de datos.");
            yaml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("No se pudieron guardar rutas comerciales: " + ex.getMessage());
        }
    }
}
