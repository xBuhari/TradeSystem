package de.codingair.tradesystem.spigot.extras.external.credit;

import de.codingair.codingapi.tools.items.ItemBuilder;
import de.codingair.codingapi.tools.items.XMaterial;
import de.codingair.tradesystem.spigot.TradeSystem;
import de.codingair.tradesystem.spigot.events.TradeIconInitializeEvent;
import de.codingair.tradesystem.spigot.extras.external.PluginDependency;
import de.codingair.tradesystem.spigot.trade.gui.layout.registration.EditorInfo;
import de.codingair.tradesystem.spigot.trade.gui.layout.registration.TransitionTargetEditorInfo;
import de.codingair.tradesystem.spigot.trade.gui.layout.registration.Type;
import de.codingair.tradesystem.spigot.trade.gui.layout.registration.exceptions.TradeIconException;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

public class CreditDependency implements PluginDependency, Listener {

    @EventHandler
    public void onIconRegistration(TradeIconInitializeEvent e) {
        try {
            e.registerIcon(TradeSystem.getInstance(),
                    CreditIcon.class,
                    new EditorInfo("Credit icon", Type.ECONOMY, ed -> new ItemBuilder(XMaterial.EMERALD), false)
            );

            e.registerIcon(TradeSystem.getInstance(),
                    ShowCreditIcon.class,
                    new TransitionTargetEditorInfo("Credit preview icon", CreditIcon.class)
            );
        } catch (TradeIconException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public @NotNull String getPluginName() {
        return "TradeSystem";
    }
}
