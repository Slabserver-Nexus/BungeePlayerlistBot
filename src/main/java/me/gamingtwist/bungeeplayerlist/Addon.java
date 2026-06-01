package me.gamingtwist.bungeeplayerlist;

import java.util.*;

import eu.mcdb.universal.Server;
import eu.mcdb.universal.ServerType;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.jetbrains.annotations.NotNull;
import org.spicord.api.addon.SimpleAddon;
import org.spicord.bot.DiscordBot;

import java.util.List;
import java.util.logging.Level;

public class Addon extends SimpleAddon {
    private DiscordBot bot;
    private final BungeePlayerList plugin;

    public Addon(BungeePlayerList plugin) {
        super("BungeePlayerListBot", "bungeeplayerlistbot", "GamingTwist", "0.0.1");
        this.plugin = plugin;
    }

    @Override
    public void onLoad(DiscordBot bot) {
        this.bot = bot;
        plugin.log(Level.INFO, "Loaded BungeePlayerListBot Spicord addon");
    }

    @Override
    public void onMessageReceived(DiscordBot bot, MessageReceivedEvent event) {
        Message message = event.getMessage();
        String content = message.getContentRaw();

        // Ignore messages from bots
        if (message.getAuthor().isBot()) return;

        if (!message.getChannel().getId().equals(plugin.config.getConfig().get("channel").toString())) return;

        if (!isOneWord(content)) return;

        String targetWord = plugin.config.getConfig().getString("list-command");
        int distance_threshold = plugin.config.getConfig().getInt("distance");

        // Calculate Levenshtein distance
        int distance = LevenshteinDistance.getDefaultInstance().apply(content.toLowerCase(), targetWord);

        if (distance <= distance_threshold) {
            handleCommand(event, distance);
        }
    }

    public void handleCommand(MessageReceivedEvent event, int distance) {
        Server server = Server.getInstance();

        if (Server.getServerType() == ServerType.BUNGEECORD) {
            int playerCount;

            if (server.getOnlineCount() == 0) {
                event.getChannel().sendMessage(
                        mispletMessage("**No online players**",distance)).queue();
                return;
            }

            Map<String, List<String>> playerList = server.getServersAndPlayers();

            playerCount = server.getOnlineCount();

            // Now create the YAML string with the updated playerCount
            StringBuilder yaml = new StringBuilder("**");
            yaml.append(mispletMessage("Online players ",distance));
            yaml.append("(").append(playerCount).append(")");
            yaml.append(":**\n```yaml\n");

            // Append the individual server players list in YAML format
            for (Map.Entry<String, List<String>> entry : playerList.entrySet()) {
                String serverName = entry.getKey();
                List<String> players = entry.getValue();

                // Clean the server name: capitalize first letter and replace dashes with spaces
                String cleanedServerName = cleanServerName(serverName);

                // Format the line with the cleaned server name
                String line = mispletMessage(cleanedServerName,distance) + ": " + mispletMessage(String.join(", ", players),distance);
                yaml.append(line).append("\n");
            }

            yaml.append("```");
            event.getChannel().sendMessage(yaml.toString()).queue();
        }
    }


    public String mispletMessage(String content, int distance) {
        if (distance <= 0) return content;

        Random rand = new Random();
        StringBuilder result = new StringBuilder(content);

        for (int i = 0; i < distance; i++) {
            int index = rand.nextInt(result.length());
            char original = result.charAt(index);

            // Only modify letters
            if (!Character.isLetter(original)) { i--; continue; }

            // Generate a different random letter
            char replacement;
            do {
                replacement = (char) ('a' + rand.nextInt(26));
            } while (Character.toLowerCase(original) == replacement);

            // Preserve case
            if (Character.isUpperCase(original)) {
                replacement = Character.toUpperCase(replacement);
            }

            result.setCharAt(index, replacement);
        }

        return result.toString();
    }


    public void sendMessage(@NotNull String message) {

        if (bot == null || bot.getJda() == null) {
            plugin.log(Level.WARNING, "No active bots found to dispatch message! " +
                    "Have you added \"huskchat\" to the \"addons:\" section of a bot in your Spicord config?");
            return;
        }


        final JDA jda = bot.getJda();
        final long discordChannelId = Long.parseLong(plugin.config.getConfig().get("channel").toString());
        final GuildChannel channel = jda.getGuildChannelById(discordChannelId);

        if (!(channel instanceof GuildMessageChannel guildChannel)) {
            plugin.log(Level.WARNING, "Unable to find Discord channel with ID " + discordChannelId);
            return;
        }

        // Check if the bot has permission to send messages to the channel
        if (!guildChannel.canTalk()) {
            plugin.log(Level.WARNING, "Unable to send message to Discord channel with ID "
                    + discordChannelId + " (no permission)");
            return;
        }

        // Send the message

        guildChannel.sendMessage(message).queue();
    }

    public static boolean isOneWord(String str) {
        // Regular expression to check for one word (no spaces)
        return str != null && str.matches("^[a-zA-Z0-9]+$");
    }
    // Helper function to clean server names
    private String cleanServerName(String serverName) {
        // Capitalize first letter and replace dashes with spaces
        String[] parts = serverName.split("_");
        StringBuilder cleanedName = new StringBuilder();

        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (!cleanedName.isEmpty()) {
                cleanedName.append(" ");
            }
            cleanedName.append(part.substring(0, 1).toUpperCase()).append(part.substring(1).toLowerCase());
        }

        return cleanedName.toString();
    }
}


