package de.codingair.tradesystem.spigot.extras.external.credit;

import de.codingair.tradesystem.spigot.trade.gui.layout.types.TradeIcon;
import de.codingair.tradesystem.spigot.trade.gui.layout.types.impl.economy.ShowEconomyIcon;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShowCreditIcon extends ShowEconomyIcon {
    public ShowCreditIcon(@NotNull ItemStack itemStack) {
        super(itemStack, "Credits");
    }

    @Override
    public @NotNull Class<? extends TradeIcon> getOriginClass() {
        return CreditIcon.class;
    }
}
