package org.queercraft.qCWorldGuardFlags;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.registry.FlagConflictException;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.logging.Level;

public final class QCWorldGuardFlags extends JavaPlugin implements Listener {
    public static DenySpawnExceptFlag denySpawnExceptFlag;
    @Override
    public void onLoad() {
        FlagRegistry registry = WorldGuard.getInstance().getFlagRegistry();
        try {
            denySpawnExceptFlag = new DenySpawnExceptFlag("deny-spawn-except");
            registry.register(denySpawnExceptFlag);
            getLogger().info("Registered WorldGuard flag: deny-spawn-except");
        } catch (FlagConflictException e) {
            Flag<?> existing = registry.get("deny-spawn-except");
            if (existing instanceof DenySpawnExceptFlag) {
                denySpawnExceptFlag = (DenySpawnExceptFlag) existing;
                getLogger().warning("Using existing deny-spawn-except flag from another plugin.");
            } else {
                getLogger().severe("Flag conflict for deny-spawn-except!");
            }
        }
    }
    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("DenySpawnExcept enabled.");
    }

    @EventHandler
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        RegionQuery query = WorldGuard.getInstance().getPlatform().getRegionContainer().createQuery();
        ApplicableRegionSet set = query.getApplicableRegions(BukkitAdapter.adapt(event.getLocation()));

        for (ProtectedRegion region : set) {
            List<String> allowed = region.getFlag(denySpawnExceptFlag);
            if (allowed != null) {
                String mobName = event.getEntityType().name().toLowerCase();
                if (!allowed.contains(mobName)) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        getLogger().log(Level.INFO, "QCWorldGuardFlags plugin disabled.");
    }
}
