package de.codingair.tradesystem.spigot.extras.external.credit;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import de.codingair.tradesystem.spigot.TradeSystem;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.Plugin;

import java.sql.Connection;
import java.sql.SQLException;

public class CreditMySQL {
    private static HikariDataSource dataSource;

    public static void init(Plugin plugin) {
        FileConfiguration cfg = TradeSystem.getInstance().getFileManager().getFile("Config").getConfig();

        String host = cfg.getString("credits-mysql.host", "127.0.0.1");
        int port = cfg.getInt("credits-mysql.port", 3306);
        String db = cfg.getString("credits-mysql.database", "credits_db");
        String user = cfg.getString("credits-mysql.user", "root");
        String password = cfg.getString("credits-mysql.password", "");
        int poolSize = cfg.getInt("credits-mysql.poolsize", 10);

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + db + "?useSSL=false&characterEncoding=utf8");
        config.setUsername(user);
        config.setPassword(password);

        config.setMaximumPoolSize(poolSize);
        config.setMinimumIdle(1);
        config.setIdleTimeout(60000);
        config.setMaxLifetime(1800000);
        config.setConnectionTimeout(5000);
        config.setPoolName("CreditPool");

        dataSource = new HikariDataSource(config);
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource == null) throw new IllegalStateException("CreditMySQL not initialized");
        return dataSource.getConnection();
    }

    public static void shutdown() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
    }
}
