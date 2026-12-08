package de.codingair.tradesystem.spigot.extras.external.lcredits;

import com.mbuharigkz.www.lch.api.HookAPI;
import com.mbuharigkz.www.lch.placeholder.CreditCache;
import de.codingair.tradesystem.spigot.TradeSystem;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

final class LCreditsBalance {
    private static final long OPERATION_TIMEOUT_TICKS = 20L * 30L;
    private static final ConcurrentHashMap<UUID, Long> BALANCES = new ConcurrentHashMap<>();

    private LCreditsBalance() {
    }

    static void refresh(@NotNull Player player) {
        if (!HookAPI.isEnabled()) return;

        HookAPI.getCreditAsync(player, balance -> BALANCES.put(player.getUniqueId(), balance));
    }

    static void clear(@NotNull Player player) {
        BALANCES.remove(player.getUniqueId());
    }

    static @NotNull BigDecimal get(@NotNull Player player) {
        Long balance = BALANCES.get(player.getUniqueId());
        if (balance != null) return BigDecimal.valueOf(balance);

        CreditCache.CacheEntry entry = CreditCache.get(player.getName());
        if (entry != null) return BigDecimal.valueOf(entry.getValue());

        return BigDecimal.ZERO;
    }

    static @NotNull CompletableFuture<Boolean> withdrawAsync(@NotNull Player player, long amount) {
        if (amount <= 0) return CompletableFuture.completedFuture(true);
        if (!HookAPI.isEnabled()) return CompletableFuture.completedFuture(false);

        String name = player.getName();
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        AtomicBoolean settled = new AtomicBoolean(false);

        HookAPI.removeCreditAsync(name, amount, result -> {
            if (!settled.compareAndSet(false, true)) {
                if (result) {
                    TradeSystem.getInstance().getLogger().severe("[LCredits] Late withdraw of " + amount + " from " + name + " after timeout, refunding.");
                    HookAPI.addCreditAsync(name, amount, refunded -> {
                        if (!refunded) TradeSystem.getInstance().getLogger().severe("[LCredits] Refund of late withdraw failed: " + amount + " to " + name);
                    });
                }
                return;
            }
            if (result) refresh(player);
            future.complete(result);
        });

        scheduleTimeout(future, settled);
        return future;
    }

    static @NotNull CompletableFuture<Boolean> depositAsync(@NotNull Player player, long amount) {
        return depositAsync(player.getName(), amount, player);
    }

    static @NotNull CompletableFuture<Boolean> depositAsync(@NotNull String name, long amount, Player online) {
        if (amount <= 0) return CompletableFuture.completedFuture(true);
        if (!HookAPI.isEnabled()) return CompletableFuture.completedFuture(false);

        CompletableFuture<Boolean> future = new CompletableFuture<>();
        AtomicBoolean settled = new AtomicBoolean(false);

        HookAPI.addCreditAsync(name, amount, result -> {
            if (!settled.compareAndSet(false, true)) {
                TradeSystem.getInstance().getLogger().warning("[LCredits] Late deposit result for " + name + " (" + amount + "): " + result);
                return;
            }
            if (result && online != null) refresh(online);
            future.complete(result);
        });

        scheduleTimeout(future, settled);
        return future;
    }

    private static void scheduleTimeout(@NotNull CompletableFuture<Boolean> future, @NotNull AtomicBoolean settled) {
        Bukkit.getScheduler().runTaskLater(TradeSystem.getInstance(), () -> {
            if (settled.compareAndSet(false, true)) future.complete(false);
        }, OPERATION_TIMEOUT_TICKS);
    }
}
