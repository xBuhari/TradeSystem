package de.codingair.tradesystem.spigot.extras.external.credit;

import de.codingair.tradesystem.spigot.TradeSystem;
import de.codingair.tradesystem.spigot.extras.external.EconomySupportType;
import de.codingair.tradesystem.spigot.extras.external.TypeCap;
import de.codingair.tradesystem.spigot.trade.Trade;
import de.codingair.tradesystem.spigot.trade.gui.layout.types.Reservable;
import de.codingair.tradesystem.spigot.trade.gui.layout.types.feedback.FinishResult;
import de.codingair.tradesystem.spigot.trade.gui.layout.types.impl.economy.EconomyIcon;
import de.codingair.tradesystem.spigot.trade.gui.layout.utils.Perspective;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;

public class CreditIcon extends EconomyIcon<ShowCreditIcon> implements Reservable {
    private BigDecimal reserved;
    private String reservedName;

    public CreditIcon(@NotNull ItemStack itemStack) {
        super(itemStack, "Credit", "Credits", true);
    }

    @Override
    public Class<ShowCreditIcon> getTargetClass() {
        return ShowCreditIcon.class;
    }

    private FileConfiguration cfg() {
        return TradeSystem.getInstance().getFileManager().getFile("Config").getConfig();
    }

    private String table() {
        return cfg().getString("credits-mysql.table", "Accounts");
    }

    private String userCol() {
        return cfg().getString("credits-mysql.user-column", "username");
    }

    private String creditCol() {
        return cfg().getString("credits-mysql.credit-column", "credit");
    }

    private int getAccountId(String username) throws SQLException {
        try (Connection c = CreditMySQL.getConnection();
             PreparedStatement s = c.prepareStatement("SELECT id FROM Accounts WHERE username=? LIMIT 1")) {
            s.setString(1, username);
            try (ResultSet r = s.executeQuery()) {
                if (r.next()) return r.getInt("id");
            }
        }
        return -1;
    }

    private void logTransaction(int accountID, int otherAccountID, int type, BigDecimal price) {
        String sql = "INSERT INTO CreditHistory (accountID, otherAccountID, type, price, creationDate) VALUES (?, ?, ?, ?, NOW())";
        try (Connection c = CreditMySQL.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, accountID);
            if (otherAccountID > 0) s.setInt(2, otherAccountID);
            else s.setNull(2, Types.INTEGER);
            s.setInt(3, type);
            s.setBigDecimal(4, price);
            s.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected @NotNull BigDecimal getBalance(@NotNull Player player) {
        String sql = "SELECT " + creditCol() + " FROM " + table() + " WHERE " + userCol() + "=? LIMIT 1";
        try (Connection c = CreditMySQL.getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, player.getName());
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? r.getBigDecimal(1) : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Credit getBalance error", e);
        }
    }

    @Override
    public boolean reserve(@NotNull Trade trade, @NotNull Perspective perspective, @NotNull Player player) {
        BigDecimal diff = getOverallDifference(trade, perspective);
        if (diff.signum() >= 0) return true;

        BigDecimal value = diff.negate();
        String sql = "UPDATE " + table() + " SET " + creditCol() + "=" + creditCol() + "-? WHERE " + userCol() + "=? AND " + creditCol() + ">=?";
        try (Connection c = CreditMySQL.getConnection();
             PreparedStatement u = c.prepareStatement(sql)) {
            u.setBigDecimal(1, value);
            u.setString(2, player.getName());
            u.setBigDecimal(3, value);
            if (u.executeUpdate() != 1) return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

        reserved = value;
        reservedName = player.getName();
        return true;
    }

    @Override
    public void release(@NotNull Trade trade, @NotNull Perspective perspective) {
        BigDecimal value = reserved;
        String name = reservedName;
        reserved = null;
        reservedName = null;
        if (value == null || name == null) return;

        try {
            addCredit(name, value);
        } catch (SQLException e) {
            TradeSystem.getInstance().getLogger().severe("[Credit] Could not refund " + value + " to " + name + " after a failed trade.");
            e.printStackTrace();
        }
    }

    @Override
    protected void withdraw(Player player, @NotNull BigDecimal value) {
        BigDecimal held = reserved;
        reserved = null;
        reservedName = null;

        if (held == null || held.compareTo(value) != 0) {
            TradeSystem.getInstance().getLogger().severe("[Credit] Withdraw without matching reservation for " + player.getName() + ": " + value + " (held " + held + ")");
            return;
        }

        try {
            int accId = getAccountId(player.getName());
            if (accId > 0) logTransaction(accId, 0, 9, value);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void deposit(Player player, @NotNull BigDecimal value) {
        BigDecimal tax = value.divideToIntegralValue(BigDecimal.TEN);
        BigDecimal finalValue = value.subtract(tax);

        try {
            addCredit(player.getName(), finalValue);
            int accId = getAccountId(player.getName());
            if (accId > 0) logTransaction(accId, 0, 10, finalValue);
        } catch (SQLException e) {
            TradeSystem.getInstance().getLogger().severe("[Credit] Trade deposit failed: " + finalValue + " to " + player.getName() + ". Credit manually.");
            e.printStackTrace();
        }
    }

    private void addCredit(String name, BigDecimal value) throws SQLException {
        String uSql = "UPDATE " + table() + " SET " + creditCol() + "=" + creditCol() + "+? WHERE " + userCol() + "=?";
        try (Connection c = CreditMySQL.getConnection();
             PreparedStatement u = c.prepareStatement(uSql)) {
            u.setBigDecimal(1, value);
            u.setString(2, name);

            if (u.executeUpdate() == 0) {
                String iSql = "INSERT INTO " + table() + "(" + userCol() + ", " + creditCol() + ") VALUES(?, ?)";
                try (PreparedStatement i = c.prepareStatement(iSql)) {
                    i.setString(1, name);
                    i.setBigDecimal(2, value);
                    i.executeUpdate();
                }
            }
        }
    }

    @Override
    public @NotNull FinishResult tryFinish(@NotNull Trade trade, @NotNull Perspective perspective, @NotNull Player viewer, boolean initiationServer) {
        FinishResult result = super.tryFinish(trade, perspective, viewer, initiationServer);

        Player player = trade.getPlayer(perspective);
        if (player == null) return result;

        BigDecimal diff = getOverallDifference(trade, perspective);
        if (diff.signum() < 0) {
            String sql = "SELECT " + creditCol() + " FROM " + table() + " WHERE " + userCol() + "=? LIMIT 1";
            try (Connection c = CreditMySQL.getConnection();
                 PreparedStatement s = c.prepareStatement(sql)) {
                s.setString(1, player.getName());
                try (ResultSet r = s.executeQuery()) {
                    if (!r.next()) return FinishResult.ERROR_ECONOMY;
                    if (r.getBigDecimal(1).compareTo(diff.negate()) < 0) return FinishResult.ERROR_ECONOMY;
                }
            } catch (SQLException e) {
                e.printStackTrace();
                return FinishResult.ERROR_ECONOMY;
            }
        }

        return result;
    }

    @Override
    protected @NotNull Optional<BigDecimal> getBalanceLimit(@NotNull Player player) {
        return Optional.empty();
    }

    @Override
    protected @NotNull TypeCap getMaxSupportedValue() {
        return EconomySupportType.BIG_DECIMAL;
    }
}
