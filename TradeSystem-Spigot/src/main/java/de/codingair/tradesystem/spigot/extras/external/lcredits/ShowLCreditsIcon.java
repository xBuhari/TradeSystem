package de.codingair.tradesystem.spigot.extras.external.lcredits;

import de.codingair.tradesystem.spigot.trade.gui.layout.types.TradeIcon;
import de.codingair.tradesystem.spigot.trade.gui.layout.types.impl.economy.ShowEconomyIcon;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShowLCreditsIcon extends ShowEconomyIcon {
    public ShowLCreditsIcon(@NotNull ItemStack itemStack) {
        super(itemStack, "LCredits");
    }

    @Override
    public @NotNull Class<? extends TradeIcon> getOriginClass() {
        return LCreditsIcon.class;
    }
}
