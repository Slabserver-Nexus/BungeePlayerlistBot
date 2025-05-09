package me.gamingtwist.bungeeplayerlist;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.plugin.Command;
import org.apache.commons.text.similarity.LevenshteinDistance;

public class Test extends Command {
    private final BungeePlayerList plugin;
    private static final String TARGET = "playerlist";

    public Test(BungeePlayerList plugin) {
        super("BCTest");
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        String[] inputs = {"palyerlist", "plstyerlisy", "playerlis", "hello", "play", "test"};

        LevenshteinDistance levenshtein = new LevenshteinDistance(3);

        for (String input : inputs) {
            int distance = levenshtein.apply(input, TARGET);
            System.out.println("Input: " + input + ", Distance: " + distance);

            if (distance <= 3) {
                System.out.println("  → Likely meant: " + TARGET);
                plugin.addon.sendMessage("playerlist");
            }
            else {
                plugin.addon.sendMessage("not playerlist");
            }
        }

    }
}
