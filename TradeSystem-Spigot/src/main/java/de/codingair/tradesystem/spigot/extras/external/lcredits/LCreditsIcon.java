package de.codingair.tradesystem.spigot.extras.external.lcredits;

import com.mbuharigkz.www.lch.api.HookAPI;
import de.codingair.tradesystem.spigot.TradeSystem;
import de.codingair.tradesystem.spigot.events.TradeReceiveEconomyEvent;
import de.codingair.tradesystem.spigot.extras.external.EconomySupportType;
import de.codingair.tradesystem.spigot.extras.external.TypeCap;
import de.codingair.tradesystem.spigot.extras.tradelog.TradeLog;
import de.codingair.tradesystem.spigot.trade.Trade;
import de.codingair.tradesystem.spigot.trade.gui.layout.types.AsyncFinishable;
import de.codingair.tradesystem.spigot.trade.gui.layout.types.impl.economy.EconomyIcon;
import de.codingair.tradesystem.spigot.trade.gui.layout.utils.Perspective;
import de.codingair.tradesystem.spigot.utils.Lang;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

public class LCreditsIcon extends EconomyIcon<ShowLCreditsIcon> implements AsyncFinishable {
    private long reserved = 0;

    public LCreditsIcon(@NotNull ItemStack itemStack) {
        super(itemStack, "LCredit", "LCredits", false);
    }

    @Override
    public Class<ShowLCreditsIcon> getTargetClass() {
        return ShowLCreditsIcon.class;
    }

    @Override
    public boolean isClickable(@NotNull Trade trade, @NotNull Perspective perspective, @NotNull Player viewer) {
        if (!HookAPI.isEnabled()) return false;

        Player player = trade.getPlayer(perspective);
        if (player == null) return false;

        LCreditsBalance.refresh(player);

        if (getBalance(player).signum() <= 0) {
            Lang.send(player, "Balance_limit_reached");
            return false;
        }

        return true;
    }

    @Override
    protected @NotNull BigDecimal getBalance(@NotNull Player player) {
        LCreditsBalance.refresh(player);
        return LCreditsBalance.get(player);
    }

    @Override
    public void onFinish(@NotNull Trade trade, @NotNull Perspective perspective, @NotNull Player viewer, boolean initiationServer) {
    }

    @Override
    public @NotNull CompletableFuture<Boolean> reserveAsync(@NotNull Trade trade, @NotNull Perspective perspective, @NotNull Player viewer) {
        Player player = trade.getPlayer(perspective);
        if (player == null) return CompletableFuture.completedFuture(false);

        BigDecimal diff = getOverallDifference(trade, perspective);
        if (diff.signum() >= 0) return CompletableFuture.completedFuture(true);

        long amount = diff.negate().longValue();
        return LCreditsBalance.withdrawAsync(player, amount).thenApply(success -> {
            if (success) reserved = amount;
            return success;
        });
    }

    @Override
    public void releaseReserved(@NotNull Trade trade, @NotNull Perspective perspective) {
        long amount = reserved;
        if (amount <= 0) return;
        reserved = 0;

        String name = trade.getNames()[perspective.id()];
        LCreditsBalance.depositAsync(name, amount, trade.getPlayer(perspective)).thenAccept(success -> {
            if (!success) TradeSystem.getInstance().getLogger().severe("[LCredits] Could not refund " + amount + " to " + name + " after a failed trade.");
        });
    }

    @Override
    public @NotNull CompletableFuture<Boolean> onFinishAsync(@NotNull Trade trade, @NotNull Perspective perspective, @NotNull Player viewer, boolean initiationServer) {
        Player player = trade.getPlayer(perspective);
        BigDecimal diff = getOverallDifference(trade, perspective);
        String name = trade.getNames()[perspective.id()];
        CompletableFuture<Boolean> transfer;

        if (diff.signum() < 0) {
            boolean paid = reserved == diff.negate().longValue();
            reserved = 0;
            transfer = CompletableFuture.completedFuture(paid);
        } else if (diff.signum() > 0) {
            transfer = LCreditsBalance.depositAsync(name, diff.longValue(), player).thenApply(success -> {
                if (!success) {
                    TradeSystem.getInstance().getLogger().severe("[LCredits] Trade deposit failed: " + diff.longValue() + " to " + name + ". Credit manually.");
                    return false;
                }
                if (player == null) return true;

                Player other = trade.getPlayer(perspective.flip());
                TradeReceiveEconomyEvent event = other != null ?
                        new TradeReceiveEconomyEvent(player, other, diff, "LCredit", "LCredits") :
                        new TradeReceiveEconomyEvent(player, trade.getNames()[perspective.flip().id()], trade.getUniqueId(perspective.flip()), diff, "LCredit", "LCredits");
                Bukkit.getPluginManager().callEvent(event);
                return true;
            });
        } else {
            transfer = CompletableFuture.completedFuture(true);
        }

        return transfer.thenApply(success -> {
            if (success && player != null) logFinish(trade, perspective, player);
            return success;
        });
    }

    private void logFinish(@NotNull Trade trade, @NotNull Perspective perspective, @NotNull Player player) {
        BigDecimal value = getValue();
        if (value.signum() > 0) {
            String fancyDiff = makeString(trade, perspective, player, value, true);
            log(trade, TradeLog.OFFERED_AMOUNT, player.getName(), "LCredits", fancyDiff);
        }

        value = trade.getLayout()[perspective.id()].getIcon(getTargetClass()).getValue();
        if (value.signum() > 0) {
            String fancyDiff = makeString(trade, perspective, player, value, false);
            log(trade, TradeLog.RECEIVED_AMOUNT, player.getName(), "LCredits", fancyDiff);
        }
    }

    @Override
    protected void withdraw(Player player, @NotNull BigDecimal value) {
        throw new UnsupportedOperationException("LCredits transfers are async-only.");
    }

    @Override
    protected void deposit(Player player, @NotNull BigDecimal value) {
        throw new UnsupportedOperationException("LCredits transfers are async-only.");
    }

    @Override
    protected @NotNull TypeCap getMaxSupportedValue() {
        return EconomySupportType.INTEGER;
    }
}
