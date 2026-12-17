package com.aetherium.portales;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.Set;
import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumPortalesPlugin extends JavaPlugin {
    private PortalRegistry registry;
    private PortalTravelService travelService;
    private RiftPortalBridge riftBridge;
    private PortalTradeRouteService tradeRoutes;
    @Override public void onEnable() {
        saveDefaultConfig(); registry=new PortalRegistry(this); registry.load();
        travelService=new PortalTravelService(this,registry);
        riftBridge=new RiftPortalBridge(registry);
        tradeRoutes=new PortalTradeRouteService(this,registry);tradeRoutes.load();
        getServer().getScheduler().runTaskTimer(this,registry::expireTemporaryPortals,20L,20L*30L);
        getCommand("aeportal").setExecutor(this::onPortalCommand);
        getLogger().info("AETHERIUM-PORTALES-DEL-MUNDO 0.3.3 habilitado.");
    }
    @Override public void onDisable(){if(tradeRoutes!=null)tradeRoutes.save();if(registry!=null)registry.save();}
    public PortalRegistry registry(){return registry;}
    public PortalTravelService travel(){return travelService;}
    public RiftPortalBridge riftBridge(){return riftBridge;}
    public PortalTradeRouteService tradeRoutes(){return tradeRoutes;}

    private boolean onPortalCommand(CommandSender sender,Command command,String label,String[] args){
        if(args.length==2 && args[0].equalsIgnoreCase("travel")){
            if(!(sender instanceof Player player)){sender.sendMessage("§cSolo jugadores pueden viajar.");return true;}
            var result=travelService.travel(player,args[1]);
            switch(result){
                case ARRIVED -> player.sendMessage("§aHas atravesado el portal.");
                case UNKNOWN_PORTAL -> player.sendMessage("§cPortal desconocido.");
                case WRONG_SOURCE_WORLD -> player.sendMessage("§cNo estás en el mundo de origen del portal.");
                case ACCESS_DENIED -> player.sendMessage("§cNo cumples las condiciones de acceso.");
                case RIFT_JOIN_REQUIRED -> player.sendMessage("§cLas Grietas requieren la entrada validada por AETHERIUM-GRIETAS; usa su sistema de participación.");
                case DESTINATION_UNAVAILABLE -> player.sendMessage("§cEl mundo de destino no está disponible.");
                case TELEPORT_FAILED -> player.sendMessage("§cNo se pudo completar el viaje.");
            } return true;
        }
        if(args.length==2 && args[0].equalsIgnoreCase("check") && sender instanceof Player player){
            boolean allowed=registry.mayEnter(args[1],new PortalAccessPolicy.Traveller(player.getUniqueId(),
                    player.getEffectivePermissions().stream().filter(p->p.getValue()).map(p->p.getPermission()).collect(java.util.stream.Collectors.toSet()),
                    Set.of(),player.hasPermission("aetherium.portals.invited."+args[1]),player.hasPermission("aetherium.portals.admin")));
            sender.sendMessage(allowed?"§aTienes autorización para este portal.":"§cNo cumples las condiciones de acceso.");return true;
        }
        if(!sender.hasPermission("aetherium.portals.admin")){sender.sendMessage("§cNo tienes permiso.");return true;}
        if(args.length==6 && args[0].equalsIgnoreCase("access")){
            try{var category=PortalAccessPolicy.Category.valueOf(args[2].toUpperCase(java.util.Locale.ROOT));
                if(!args[5].equalsIgnoreCase("true")&&!args[5].equalsIgnoreCase("false"))throw new IllegalArgumentException("La invitación debe ser true o false.");
                var rule=new PortalAccessPolicy.PortalRule(category,args[3].equals("-")?"":args[3],args[4].equals("-")?"":args[4].toLowerCase(java.util.Locale.ROOT),Boolean.parseBoolean(args[5]),true);
                registry.setAccessRule(args[1],rule);sender.sendMessage("§aRegla de acceso guardada para §e"+args[1]);
            }catch(RuntimeException ex){sender.sendMessage("§cRegla inválida: "+ex.getMessage());}return true;
        }
        if(args.length==1&&args[0].equalsIgnoreCase("list")){sender.sendMessage("§6Portales registrados:");for(var p:registry.all())sender.sendMessage("§e"+p.id()+" §7"+p.lifecycle()+" §8"+p.sourceWorld()+" → "+p.destinationWorld());return true;}
        if(args.length==2&&args[0].equalsIgnoreCase("trade")&&args[1].equalsIgnoreCase("list")){
            sender.sendMessage("§6Rutas comerciales permanentes:");
            for(String id:tradeRoutes.enabledRoutes())sender.sendMessage("§a- §e"+id);
            return true;
        }
        if(args.length==3&&args[0].equalsIgnoreCase("trade")){
            if(!args[2].equalsIgnoreCase("true")&&!args[2].equalsIgnoreCase("false")){
                sender.sendMessage("§cUsa true o false.");return true;
            }
            try{tradeRoutes.setEnabled(args[1],Boolean.parseBoolean(args[2]));
                sender.sendMessage("§aRuta comercial "+(Boolean.parseBoolean(args[2])?"habilitada":"deshabilitada")+" para §e"+args[1]);
            }catch(IllegalArgumentException ex){sender.sendMessage("§c"+ex.getMessage());}
            return true;
        }
        if(args.length>=4&&args[0].equalsIgnoreCase("permanent")){try{var p=registry.registerPermanent(args[1],args[2],args[3],args.length>=5?args[4]:"WORLD");sender.sendMessage("§aPortal permanente registrado: §e"+p.id());}catch(IllegalArgumentException ex){sender.sendMessage("§c"+ex.getMessage());}return true;}
        if(args.length>=4&&args[0].equalsIgnoreCase("rift")){try{var p=registry.registerRift(args[1],args[2],args[3],args.length>=5?args[4]:"EXPEDITION");sender.sendMessage("§aGrieta registrada por 1 hora: §e"+p.id());}catch(IllegalArgumentException ex){sender.sendMessage("§c"+ex.getMessage());}return true;}
        sender.sendMessage("§eUso: /aeportal travel <id> | check <id> | access <id> <categoría> <permiso|-> <facción|-> <invitación true|false> | list | trade <id> <true|false> | trade list | permanent <id> <origen> <destino> [categoría] | rift <id> <origen> <destino> [categoría]");return true;
    }
}
