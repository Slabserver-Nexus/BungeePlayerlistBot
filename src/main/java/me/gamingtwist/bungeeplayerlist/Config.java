package me.gamingtwist.bungeeplayerlist;

import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public class Config {
    private final Plugin plugin;
    private Configuration config;

    public Config(Plugin plugin) {
        this.plugin = plugin;
        createConfig();
        loadConfig();
        validateConfig();
    }

    private void createConfig() {
        File configFile = new File(plugin.getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                InputStream in = plugin.getResourceAsStream("config.yml");
                if (in != null) {
                    Files.copy(in, configFile.toPath());
                } else {
                    plugin.getLogger().severe("Default config.yml not found in resources!");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void loadConfig() {
        try {
            File file = new File(plugin.getDataFolder(), "config.yml");
            config = ConfigurationProvider.getProvider(YamlConfiguration.class).load(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void validateConfig() {
        boolean save = false;

        // Validate 'channel'
        String channel = config.getString("channel", "").trim();
        if (channel.isEmpty()) {
            plugin.getLogger().warning("'channel' is empty or missing.");
        }

        // Validate 'list-command'
        String listCommand = config.getString("list-command", "").trim();
        if (listCommand.isEmpty()) {
            plugin.getLogger().warning("'list-command' is empty or missing.");
        }

        // Validate 'distance'
        int distance = config.getInt("distance", -1);
        if (distance < 1) {
            plugin.getLogger().warning("'distance' must be at least 1. Setting to default: 3");
            config.set("distance", 3);
            save = true;
        }

        if (save) {
            saveConfig();
        }
    }

    private void saveConfig() {
        try {
            File file = new File(plugin.getDataFolder(), "config.yml");
            ConfigurationProvider.getProvider(YamlConfiguration.class).save(config, file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Configuration getConfig() {
        return config;
    }
}
