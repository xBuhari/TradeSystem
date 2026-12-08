package de.codingair.tradesystem.spigot.trade.gui.layout.types;

import de.codingair.tradesystem.spigot.trade.Trade;
import de.codingair.tradesystem.spigot.trade.gui.layout.utils.Perspective;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public interface AsyncFinishable {

    @NotNull
    default CompletableFuture<Boolean> reserveAsync(@NotNull Trade trade, @NotNull Perspective perspective, @NotNull Player viewer) {
        return CompletableFuture.completedFuture(true);
    }

    default void releaseReserved(@NotNull Trade trade, @NotNull Perspective perspective) {
    }

    @NotNull
    CompletableFuture<Boolean> onFinishAsync(@NotNull Trade trade, @NotNull Perspective perspective, @NotNull Player viewer, boolean initiationServer);
}
