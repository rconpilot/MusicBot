package com.musicbot.util;

import com.musicbot.MusicBotPlugin;
import org.bukkit.Bukkit;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public final class TaskUtil {

    private static final ExecutorService DOWNLOAD_POOL =
            Executors.newFixedThreadPool(3, r -> {
                Thread t = new Thread(r, "MusicBot-Download");
                t.setDaemon(true);
                return t;
            });

    private TaskUtil() {}

    public static <T> CompletableFuture<T> supplyAsync(Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(supplier, DOWNLOAD_POOL);
    }

    public static CompletableFuture<Void> runAsync(Runnable runnable) {
        return CompletableFuture.runAsync(runnable, DOWNLOAD_POOL);
    }

    public static void runSync(Runnable runnable) {
        MusicBotPlugin plugin = MusicBotPlugin.getInstance();
        // Scheduling after the plugin was disabled
        // throws IllegalPluginAccessException;
        // async workers can still be winding down
        // at that point, so drop the task instead.
        if (plugin == null || !plugin.isEnabled()) return;
        Bukkit.getScheduler().runTask(plugin, runnable);
    }

    public static void runSyncLater(Runnable runnable, long delayTicks) {
        MusicBotPlugin plugin = MusicBotPlugin.getInstance();
        if (plugin == null || !plugin.isEnabled()) return;
        Bukkit.getScheduler().runTaskLater(plugin, runnable, delayTicks);
    }

    public static void shutdown() {
        DOWNLOAD_POOL.shutdownNow();
        try {
            DOWNLOAD_POOL.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}