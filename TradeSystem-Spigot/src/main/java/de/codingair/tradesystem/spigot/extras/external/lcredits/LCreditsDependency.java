package de.codingair.tradesystem.spigot.extras.external.lcredits;

import de.codingair.codingapi.tools.items.ItemBuilder;
import de.codingair.codingapi.tools.items.XMaterial;
import de.codingair.tradesystem.spigot.TradeSystem;
import de.codingair.tradesystem.spigot.events.TradeFinishEvent;
import de.codingair.tradesystem.spigot.events.TradeIconInitializeEvent;
import de.codingair.tradesystem.spigot.events.TradePatternRegistrationEvent;
import de.codingair.tradesystem.spigot.extras.external.PluginDependency;
import de.codingair.tradesystem.spigot.extras.external.PluginDependencies;
import de.codingair.tradesystem.spigot.extras.external.playerpoints.PlayerPointsDependency;
import de.codingair.tradesystem.spigot.extras.external.vault.VaultDependency;
import de.codingair.tradesystem.spigot.trade.gui.layout.registration.EditorInfo;
import de.codingair.tradesystem.spigot.trade.gui.layout.registration.TransitionTargetEditorInfo;
import de.codingair.tradesystem.spigot.trade.gui.layout.registration.Type;
import de.codingair.tradesystem.spigot.trade.gui.layout.registration.exceptions.TradeIconException;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

public class LCreditsDependency implements PluginDependency, Listener {

    @EventHandler
    public void onIconInitialize(TradeIconInitializeEvent e) {
        try {
            e.registerIcon(TradeSystem.getInstance(), LCreditsIcon.class, new EditorInfo("LCredits icon", Type.ECONOMY, editor -> new ItemBuilder(XMaterial.EMERALD), false, getPluginName()));
            e.registerIcon(TradeSystem.getInstance(), ShowLCreditsIcon.class, new TransitionTargetEditorInfo("LCredits preview icon", LCreditsIcon.class));
        } catch (TradeIconException ex) {
            throw new RuntimeException(ex);
        }
    }

    @EventHandler
    public void onPatternRegistration(TradePatternRegistrationEvent e) {
        e.addPattern(new DefaultLCreditsPattern());

        if (PluginDependencies.isEnabled(VaultDependency.class)) {
            e.addPattern(new DefaultVaultLCreditsPattern());

            if (PluginDependencies.isEnabled(PlayerPointsDependency.class)) {
                e.addPattern(new DefaultVaultLCreditsPlayerPointsPattern());
            }
        }
    }

    @EventHandler
    public void onTradeFinish(TradeFinishEvent e) {
        if (e.getSendingPlayer() != null) LCreditsBalance.clear(e.getSendingPlayer());
        if (e.getReceivingPlayer() != null) LCreditsBalance.clear(e.getReceivingPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        LCreditsBalance.clear(e.getPlayer());
    }

    @Override
    public @NotNull String getPluginName() {
        return "lCreditHook";
    }
}
