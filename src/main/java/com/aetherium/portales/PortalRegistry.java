package com.aetherium.portales;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class PortalRegistry {
    public enum Lifecycle { PERMANENT, TEMPORARY }
    public record Portal(String id, String sourceWorld, String destinationWorld, Lifecycle lifecycle,
                         long createdAt, long expiresAt, String category) {}

    private final JavaPlugin plugin;
    private final File file;
    private final Map<String, Portal> portals = new HashMap<>();
    private final Map<String, PortalAccessPolicy.PortalRule> accessRules = new HashMap<>();

    public PortalRegistry(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "portals.yml");
    }

    public synchronized void load() {
        portals.clear(); accessRules.clear();
        if (!file.exists()) return;
        YamlConfiguration y = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = y.getConfigurationSection("portals");
        if (root == null) return;
        for (String id : root.getKeys(false)) {
            ConfigurationSection s = root.getConfigurationSection(id);
            if (s == null) continue;
            try {
                Lifecycle lifecycle = Lifecycle.valueOf(s.getString("lifecycle", "PERMANENT"));
                portals.put(id, new Portal(id, s.getString("source"), s.getString("destination"),
                        lifecycle, s.getLong("created-at"), s.getLong("expires-at"), s.getString("category", "WORLD")));
            } catch (RuntimeException ex) {
                plugin.getLogger().warning("Portal ignorado por datos inválidos: " + id);
            }
        }
        ConfigurationSection access = y.getConfigurationSection("access-rules");
        if (access != null) for (String id : access.getKeys(false)) {
            ConfigurationSection rule = access.getConfigurationSection(id);
            if (rule == null) continue;
            try { accessRules.put(id, new PortalAccessPolicy.PortalRule(
                    PortalAccessPolicy.Category.valueOf(rule.getString("category", "WORLD")),
                    rule.getString("permission", ""), rule.getString("faction", ""),
                    rule.getBoolean("invitation-required", false), rule.getBoolean("enabled", true))); }
            catch (RuntimeException ex) { plugin.getLogger().warning("Regla de acceso inválida: " + id); }
        }
        expireTemporaryPortals();
    }

    public synchronized Portal registerPermanent(String id, String source, String destination, String category) {
        return register(id, source, destination, Lifecycle.PERMANENT, 0L, category);
    }

    /** Las Grietas usan 3.600.000 ms; no se admite una duración mayor ni menor. */
    public synchronized Portal registerRift(String id, String source, String destination, String category) {
        return register(id, source, destination, Lifecycle.TEMPORARY, 3_600_000L, category);
    }

    private Portal register(String id, String source, String destination, Lifecycle lifecycle, long duration, String category) {
        if (id == null || !id.matches("[a-z0-9_.:-]{2,96}")) throw new IllegalArgumentException("ID inválido.");
        if (source == null || destination == null || source.isBlank() || destination.isBlank()) throw new IllegalArgumentException("Mundos requeridos.");
        long now = System.currentTimeMillis();
        Portal p = new Portal(id, source, destination, lifecycle, now,
                lifecycle == Lifecycle.PERMANENT ? 0L : now + duration,
                category == null ? "WORLD" : category.toUpperCase(Locale.ROOT));
        portals.put(id, p);
        save();
        return p;
    }

    public synchronized void expireTemporaryPortals() {
        long now = System.currentTimeMillis();
        boolean changed = portals.values().removeIf(p -> p.lifecycle() == Lifecycle.TEMPORARY && p.expiresAt() <= now);
        if (changed) save();
    }

    public synchronized void setAccessRule(String portalId, PortalAccessPolicy.PortalRule rule) {
        if (!portals.containsKey(portalId)) throw new IllegalArgumentException("Portal desconocido: " + portalId);
        accessRules.put(portalId, Objects.requireNonNull(rule)); save();
    }
    public synchronized Optional<PortalAccessPolicy.PortalRule> accessRule(String portalId) { return Optional.ofNullable(accessRules.get(portalId)); }
    public synchronized boolean mayEnter(String portalId, PortalAccessPolicy.Traveller traveller) {
        if (!portals.containsKey(portalId)) return false;
        PortalAccessPolicy.PortalRule rule = accessRules.get(portalId);
        return rule == null || new PortalAccessPolicy().mayEnter(traveller, rule);
    }

    public synchronized boolean removeTemporary(String id) {
        Portal portal = portals.get(id);
        if (portal == null || portal.lifecycle() != Lifecycle.TEMPORARY) return false;
        portals.remove(id);
        accessRules.remove(id);
        save();
        return true;
    }

    public synchronized Optional<Portal> find(String id) { return Optional.ofNullable(portals.get(id)); }
    public synchronized Collection<Portal> all() { return List.copyOf(portals.values()); }

    public synchronized void save() {
        YamlConfiguration y = new YamlConfiguration();
        for (Portal p : portals.values()) {
            String path = "portals." + p.id();
            y.set(path + ".source", p.sourceWorld());
            y.set(path + ".destination", p.destinationWorld());
            y.set(path + ".lifecycle", p.lifecycle().name());
            y.set(path + ".created-at", p.createdAt());
            y.set(path + ".expires-at", p.expiresAt());
            y.set(path + ".category", p.category());
        }
        for (var entry : accessRules.entrySet()) {
            String p = "access-rules." + entry.getKey(); PortalAccessPolicy.PortalRule rule = entry.getValue();
            y.set(p + ".category", rule.category().name()); y.set(p + ".permission", rule.requiredPermission());
            y.set(p + ".faction", rule.requiredFactionId()); y.set(p + ".invitation-required", rule.invitationRequired());
            y.set(p + ".enabled", rule.enabled());
        }
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            y.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("No se pudo guardar portals.yml: " + ex.getMessage());
        }
    }
}
