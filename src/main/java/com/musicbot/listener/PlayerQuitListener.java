package com.musicbot.listener;

import com.musicbot.MusicBotPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

/**
 * Cleans up per-player state when a player
 * leaves the server: a DJ who disconnects ends
 * their session immediately (instead of waiting
 * for the next group-membership check), and
 * stale command-cooldown entries do not pile
 * up in memory.
 */
public final class PlayerQuitListener
        implements Listener {

    private final MusicBotPlugin plugin;

    public PlayerQuitListener(MusicBotPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();

        // Ends the session if this player was the
        // DJ; a no-op for regular members (their
        // audio channel is removed by the group
        // monitor, and Bukkit drops their BossBar
        // automatically on quit).
        plugin.getAudioManager().remove(uuid);

        if (plugin.getMusicCommand() != null) {
            plugin.getMusicCommand()
                    .clearCooldown(uuid);
        }
    }
}
