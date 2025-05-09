package me.gamingtwist.bungeeplayerlist;

import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.spicord.SpicordLoader;

import java.util.logging.Level;

public final class BungeePlayerList extends Plugin {

    Addon addon;
    Config config;

    @Override
    public void onEnable() {

        this.config = new Config(this);

        this.addon = new Addon(this);

        SpicordLoader.addStartupListener(spicord -> {

            //REGISTER ADDONS
            spicord.getAddonManager().registerAddon(this.addon);
        });

        ProxyServer.getInstance().getPluginManager().registerCommand(this, new Test(this));
        // Plugin startup logic
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }


    public void log(@NotNull Level level, @NotNull String message, @NotNull Throwable... exceptions) {
        if (exceptions.length > 0) {
            getLogger().log(level, message, exceptions[0]);
            return;
        }
        getLogger().log(level, message);
    }

}

