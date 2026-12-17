package com.aetherium.portales;

import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumPortalesPlugin extends JavaPlugin {
    private PortalRegistry registry;

    @Override public void onEnable() {
        saveDefaultConfig();
        registry = new PortalRegistry(this);
        registry.load();
        getServer().getScheduler().runTaskTimer(this, registry::expireTemporaryPortals, 20L, 20L * 30L);
        getLogger().info("AETHERIUM-PORTALES-DEL-MUNDO 0.1.0 habilitado.");
    }

    @Override public void onDisable() {
        if (registry != null) registry.save();
    }

    public PortalRegistry registry() { return registry; }
}
