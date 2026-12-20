package de.seelen;

import com.sun.net.httpserver.HttpServer;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.io.File;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Liefert das Resource Pack mit dem Waffenmodell aus und schickt es Spielern beim Beitreten. */
public final class PackManager implements Listener {
    private static final String FILE = "seelenwaffe-pack.zip";
    private final SeelenPlugin plugin;
    private final UUID packId = UUID.nameUUIDFromBytes("seelenwaffe-pack".getBytes());
    private HttpServer http;
    private ExecutorService pool;
    private byte[] hash;
    private String url;
    private boolean sendHash = true;

    public PackManager(SeelenPlugin plugin) { this.plugin = plugin; }

    public void start() {
        if (!plugin.getConfig().getBoolean("pack.enabled", true)) return;
        try {
            byte[] data = PackBuilder.build(WeaponModel.boxes());
            plugin.getDataFolder().mkdirs();
            Files.write(new File(plugin.getDataFolder(), FILE).toPath(), data); // Kopie zum Selberhosten
            hash = MessageDigest.getInstance("SHA-1").digest(data);

            String cfgUrl = plugin.getConfig().getString("pack.url", "");
            if (cfgUrl != null && !cfgUrl.isBlank()) {
                url = cfgUrl.trim();
                sendHash = false; // fremd gehostete Datei: nicht auf einen Hash festlegen
                plugin.getLogger().info("Resource Pack kommt von: " + url);
                return;
            }
            if (!plugin.getConfig().getBoolean("pack.builtin-server", true)) return;

            String host = plugin.getConfig().getString("pack.public-host", "");
            int port = plugin.getConfig().getInt("pack.port", 8085);
            http = HttpServer.create(new InetSocketAddress(port), 0);
            pool = Executors.newFixedThreadPool(2);
            http.setExecutor(pool);
            http.createContext("/" + FILE, ex -> {
                ex.getResponseHeaders().add("Content-Type", "application/zip");
                ex.sendResponseHeaders(200, data.length);
                try (OutputStream os = ex.getResponseBody()) { os.write(data); }
            });
            http.start();
            if (host == null || host.isBlank()) {
                plugin.getLogger().warning("pack.public-host ist leer. Trage in der config.yml die Adresse deines Servers ein "
                        + "(z.B. play.meinserver.de) und stelle sicher, dass Port " + port + " (TCP) erreichbar ist.");
                return;
            }
            url = "http://" + host.trim() + ":" + port + "/" + FILE;
            plugin.getLogger().info("Resource Pack wird ausgeliefert unter: " + url);
        } catch (Exception e) {
            plugin.getLogger().warning("Resource Pack konnte nicht bereitgestellt werden: " + e.getMessage());
        }
    }

    public void stop() {
        if (http != null) http.stop(0);
        if (pool != null) pool.shutdownNow();
    }

    public void send(Player p) {
        if (url == null || hash == null) {
            p.sendPlainMessage("Das Resource Pack ist nicht eingerichtet (config.yml, Abschnitt pack).");
            return;
        }
        p.setResourcePack(packId, url, sendHash ? hash : null, Component.text("Modell der Seelenwaffe"),
                plugin.getConfig().getBoolean("pack.required", false));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if (url == null) return;
        Player p = e.getPlayer();
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> { if (p.isOnline()) send(p); }, 20L);
    }
}
