package de.codingair.tradesystem.spigot.trade.gui.layout.types;

import de.codingair.tradesystem.spigot.trade.Trade;
import de.codingair.tradesystem.spigot.trade.gui.layout.utils.Perspective;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface Reservable {

    boolean reserve(@NotNull Trade trade, @NotNull Perspective perspective, @NotNull Player player);

    void release(@NotNull Trade trade, @NotNull Perspective perspective);
}
