package de.seelen;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

import java.util.function.BiPredicate;

public enum Ability {
    SCHATTENHIEB("Schattenhieb", 6, NamedTextColor.DARK_PURPLE, Abilities::slash),
    SCHATTENSCHRITT("Schattenschritt", 8, NamedTextColor.DARK_PURPLE, Abilities::step),
    SCHATTENFESSEL("Schattenfessel", 15, NamedTextColor.DARK_PURPLE, Abilities::bind),
    SCHATTENSTURM("Schattensturm", 20, NamedTextColor.DARK_PURPLE, Abilities::burst),
    SCHATTENDOMAENE("Schattendomäne", 45, NamedTextColor.DARK_PURPLE, Abilities::domain),
    SCHATTENFORM("Schattenform", 25, NamedTextColor.DARK_PURPLE, Abilities::shadowForm),
    BLUTRAUSCH("Blutrausch", 30, NamedTextColor.DARK_RED, Abilities::rush),
    BLUTSTURM("Blutsturm", 20, NamedTextColor.DARK_RED, Abilities::bloodNova),
    BLUTSCHILD("Blutschild", 30, NamedTextColor.DARK_RED, Abilities::shield);

    public final String displayName;
    public final int cooldown;
    public final NamedTextColor color;
    private final BiPredicate<SeelenPlugin, Player> action;

    Ability(String displayName, int cooldown, NamedTextColor color, BiPredicate<SeelenPlugin, Player> action) {
        this.displayName = displayName;
        this.cooldown = cooldown;
        this.color = color;
        this.action = action;
    }

    /** true = Fähigkeit wurde gewirkt (Cooldown startet). */
    public boolean cast(SeelenPlugin plugin, Player p) { return action.test(plugin, p); }
}
