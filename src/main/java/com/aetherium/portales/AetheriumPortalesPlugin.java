package com.aetherium.portales;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumPortalesPlugin extends JavaPlugin {
    private PortalRegistry registry;

    @Override public void onEnable() {
        saveDefaultConfig();
        registry = new PortalRegistry(this);
        registry.load();
        getServer().getScheduler().runTaskTimer(this, registry::expireTemporaryPortals, 20L, 20L * 30L);
        getCommand("aeportal").setExecutor(this::onPortalCommand);
        getLogger().info("AETHERIUM-PORTALES-DEL-MUNDO 0.1.0 habilitado.");
    }

    @Override public void onDisable() { if (registry != null) registry.save(); }
    public PortalRegistry registry() { return registry; }

    private boolean onPortalCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("aetherium.portals.admin")) { sender.sendMessage("§cNo tienes permiso."); return true; }
        if (args.length == 1 && args[0].equalsIgnoreCase("list")) {
            sender.sendMessage("§6Portales registrados:");
            for (PortalRegistry.Portal p : registry.all()) {
                sender.sendMessage("§e" + p.id() + " §7" + p.lifecycle() + " §8" + p.sourceWorld() + " → " + p.destinationWorld());
            }
            return true;
        }
        if (args.length >= 4 && args[0].equalsIgnoreCase("permanent")) {
            String category = args.length >= 5 ? args[4] : "WORLD";
            try {
                PortalRegistry.Portal p = registry.registerPermanent(args[1], args[2], args[3], category);
                sender.sendMessage("§aPortal permanente registrado: §e" + p.id());
            } catch (IllegalArgumentException ex) { sender.sendMessage("§c" + ex.getMessage()); }
            return true;
        }
        if (args.length >= 4 && args[0].equalsIgnoreCase("rift")) {
            String category = args.length >= 5 ? args[4] : "EXPEDITION";
            try {
                PortalRegistry.Portal p = registry.registerRift(args[1], args[2], args[3], category);
                sender.sendMessage("§aGrieta registrada por 1 hora: §e" + p.id());
            } catch (IllegalArgumentException ex) { sender.sendMessage("§c" + ex.getMessage()); }
            return true;
        }
        sender.sendMessage("§eUso: /aeportal list | /aeportal permanent <id> <origen> <destino> [categoría] | /aeportal rift <id> <origen> <destino> [categoría]");
        return true;
    }
}
