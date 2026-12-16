package com.musicbot;

import com.musicbot.audio.AudioManager;
import com.musicbot.audio.MusicLibrary;
import com.musicbot.audio.NowPlayingDisplay;
import com.musicbot.command.MusicCommand;
import com.musicbot.config.ConfigManager;
import com.musicbot.listener.PlayerQuitListener;
import com.musicbot.util.TaskUtil;
import com.musicbot.voicechat.VoiceChatHook;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public final class MusicBotPlugin extends JavaPlugin {

    private static MusicBotPlugin instance;
    private ConfigManager configManager;
    private MusicLibrary musicLibrary;
    private AudioManager audioManager;
    private VoiceChatHook voiceChatHook;
    private NowPlayingDisplay nowPlayingDisplay;
    private MusicCommand musicCommand;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        configManager = new ConfigManager(this);
        createDirectories();

        if (!resolveFfmpeg()) {
            getLogger().severe(
                    "==============================");
            getLogger().severe("  ffmpeg not found!");
            getLogger().severe("  Install ffmpeg or set"
                    + " ffmpeg-path in config.yml");
            getLogger().severe(
                    "==============================");
            getServer().getPluginManager()
                    .disablePlugin(this);
            return;
        }

        musicLibrary = new MusicLibrary(this);
        audioManager = new AudioManager(this);
        nowPlayingDisplay =
                new NowPlayingDisplay(this);
        voiceChatHook = new VoiceChatHook(this);
        voiceChatHook.register();

        musicCommand = new MusicCommand(this);
        Objects.requireNonNull(getCommand("music"))
                .setExecutor(musicCommand);
        Objects.requireNonNull(getCommand("music"))
                .setTabCompleter(musicCommand);

        getServer().getPluginManager()
                .registerEvents(
                        new PlayerQuitListener(this),
                        this);

        getLogger().info(
                "==============================");
        getLogger().info("  MusicBot v"
                + getDescription().getVersion()
                + " enabled!");
        getLogger().info("  Songs: "
                + musicLibrary.getSongCount());
        getLogger().info(
                "==============================");
    }

    @Override
    public void onDisable() {
        if (nowPlayingDisplay != null)
            nowPlayingDisplay.hideAll();
        if (audioManager != null)
            audioManager.shutdownAll();
        TaskUtil.shutdown();
        instance = null;
    }

    private void createDirectories() {
        new File(getDataFolder(),
                configManager.getMusicFolder())
                .mkdirs();
        new File(getDataFolder(),
                configManager.getCacheFolder())
                .mkdirs();
    }

    /**
     * Find a working ffmpeg executable. The
     * configured path is tried first; if it does
     * not run (e.g. an old Windows-style default
     * on a Linux server), a system ffmpeg on the
     * PATH is used instead of disabling the
     * plugin. Returns false only when neither
     * works.
     */
    public boolean resolveFfmpeg() {
        String configured =
                configManager.getFfmpegPath();
        if (ffmpegRuns(configured)) {
            return true;
        }
        if (!"ffmpeg".equals(configured)
                && ffmpegRuns("ffmpeg")) {
            getLogger().warning("Configured ffmpeg-path '"
                    + configured + "' does not run; "
                    + "using system ffmpeg from PATH.");
            configManager.setFfmpegPath("ffmpeg");
            return true;
        }
        return false;
    }

    private boolean ffmpegRuns(String path) {
        try {
            Process p = new ProcessBuilder(path,
                    "-version")
                    .redirectErrorStream(true)
                    .start();
            // Drain output so the process cannot
            // block on a full pipe, with a timeout
            // so a hung binary cannot stall enable.
            Thread drainer = new Thread(() -> {
                try {
                    p.getInputStream()
                            .transferTo(
                                    java.io.OutputStream
                                            .nullOutputStream());
                } catch (Exception ignored) {
                }
            });
            drainer.setDaemon(true);
            drainer.start();
            if (!p.waitFor(10, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                return false;
            }
            return p.exitValue() == 0;
        } catch (Exception e) {
            getLogger().log(Level.FINE,
                    "ffmpeg check failed for " + path, e);
            return false;
        }
    }

    public void debugLog(String msg) {
        if (configManager.isDebug())
            getLogger().info("[DEBUG] " + msg);
    }

    public static MusicBotPlugin getInstance() {
        return instance;
    }
    public ConfigManager getConfigManager() {
        return configManager;
    }
    public MusicLibrary getMusicLibrary() {
        return musicLibrary;
    }
    public AudioManager getAudioManager() {
        return audioManager;
    }
    public VoiceChatHook getVoiceChatHook() {
        return voiceChatHook;
    }
    public NowPlayingDisplay getNowPlayingDisplay() {
        return nowPlayingDisplay;
    }
    public MusicCommand getMusicCommand() {
        return musicCommand;
    }
}