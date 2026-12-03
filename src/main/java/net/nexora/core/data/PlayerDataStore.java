package net.nexora.core.data;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.*;
import java.util.UUID;

public final class PlayerDataStore {
    private final JavaPlugin plugin;
    private Connection connection;

    public PlayerDataStore(JavaPlugin plugin) { this.plugin = plugin; }

    public synchronized void open() throws SQLException {
        File folder = plugin.getDataFolder();
        if (!folder.exists() && !folder.mkdirs()) throw new SQLException("Could not create plugin data directory.");
        connection = DriverManager.getConnection("jdbc:sqlite:" + new File(folder, "nexora.db").getAbsolutePath());
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS player_data (
                  uuid TEXT PRIMARY KEY,
                  hearts INTEGER NOT NULL DEFAULT 10,
                  coins BIGINT NOT NULL DEFAULT 0,
                  kills INTEGER NOT NULL DEFAULT 0,
                  deaths INTEGER NOT NULL DEFAULT 0
                )
                """);
        }
    }

    public synchronized void ensurePlayer(UUID uuid, int startingHearts) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT OR IGNORE INTO player_data(uuid, hearts) VALUES(?, ?)")) {
            ps.setString(1, uuid.toString()); ps.setInt(2, startingHearts); ps.executeUpdate();
        }
    }

    public synchronized int getHearts(UUID uuid, int fallback) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT hearts FROM player_data WHERE uuid=?")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : fallback; }
        }
    }

    public synchronized void setHearts(UUID uuid, int hearts) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO player_data(uuid,hearts) VALUES(?,?) ON CONFLICT(uuid) DO UPDATE SET hearts=excluded.hearts")) {
            ps.setString(1, uuid.toString()); ps.setInt(2, hearts); ps.executeUpdate();
        }
    }

    public synchronized void addKill(UUID uuid) throws SQLException { increment(uuid, "kills"); }
    public synchronized void addDeath(UUID uuid) throws SQLException { increment(uuid, "deaths"); }

    private void increment(UUID uuid, String column) throws SQLException {
        if (!column.equals("kills") && !column.equals("deaths")) throw new IllegalArgumentException("Invalid statistic");
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO player_data(uuid," + column + ") VALUES(?,1) ON CONFLICT(uuid) DO UPDATE SET " + column + "=" + column + "+1")) {
            ps.setString(1, uuid.toString()); ps.executeUpdate();
        }
    }

    public synchronized void close() {
        if (connection != null) try { connection.close(); } catch (SQLException ex) {
            plugin.getLogger().warning("Could not close SQLite connection: " + ex.getMessage());
        }
    }
}
