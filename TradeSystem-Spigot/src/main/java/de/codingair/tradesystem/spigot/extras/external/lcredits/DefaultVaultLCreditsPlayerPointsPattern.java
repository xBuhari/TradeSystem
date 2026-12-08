package de.codingair.tradesystem.spigot.extras.external.lcredits;

import de.codingair.codingapi.tools.items.ItemBuilder;
import de.codingair.codingapi.tools.items.XMaterial;
import de.codingair.tradesystem.spigot.extras.external.playerpoints.PlayerPointsIcon;
import de.codingair.tradesystem.spigot.extras.external.playerpoints.ShowPlayerPointsIcon;
import de.codingair.tradesystem.spigot.extras.external.vault.ShowVaultIcon;
import de.codingair.tradesystem.spigot.extras.external.vault.VaultIcon;
import de.codingair.tradesystem.spigot.trade.gui.layout.Pattern;
import de.codingair.tradesystem.spigot.trade.gui.layout.types.impl.basic.*;
import de.codingair.tradesystem.spigot.trade.gui.layout.utils.IconData;
import org.bukkit.inventory.ItemStack;

public class DefaultVaultLCreditsPlayerPointsPattern extends Pattern {
    public static final String NAME = "Standard-Vault-LCredits-PlayerPoints";
    private static final ItemStack BLACK_STAINED = new ItemBuilder(XMaterial.BLACK_STAINED_GLASS_PANE).getItem();
    private static final ItemStack GRAY_STAINED = new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE).getItem();
    private static final ItemStack NUGGET = new ItemBuilder(XMaterial.GOLD_NUGGET).getItem();
    private static final ItemStack EMERALD = new ItemBuilder(XMaterial.EMERALD).getItem();
    private static final ItemStack IRON_NUGGET = new ItemBuilder(XMaterial.IRON_NUGGET).getItem();
    private static final ItemStack BARRIER = new ItemBuilder(XMaterial.BARRIER).getItem();
    private static final ItemStack STATUS_NONE = new ItemBuilder(XMaterial.LIGHT_GRAY_TERRACOTTA).getItem();
    private static final ItemStack STATUS_READY = new ItemBuilder(XMaterial.LIME_TERRACOTTA).getItem();
    private static final ItemStack STATUS_NOT_READY = new ItemBuilder(XMaterial.RED_TERRACOTTA).getItem();

    static {
        BLACK_STAINED.setItemMeta(null);
        GRAY_STAINED.setItemMeta(null);
        NUGGET.setItemMeta(null);
        EMERALD.setItemMeta(null);
        IRON_NUGGET.setItemMeta(null);
        BARRIER.setItemMeta(null);
        STATUS_NONE.setItemMeta(null);
        STATUS_READY.setItemMeta(null);
        STATUS_NOT_READY.setItemMeta(null);
    }

    public DefaultVaultLCreditsPlayerPointsPattern() {
        super(NAME, new IconData[] {
                new IconData(DecorationIcon.class, BLACK_STAINED), new IconData(LCreditsIcon.class, EMERALD),
                new IconData(VaultIcon.class, NUGGET), new IconData(PlayerPointsIcon.class, IRON_NUGGET),
                new IconData(DecorationIcon.class, GRAY_STAINED), new IconData(ShowPlayerPointsIcon.class, IRON_NUGGET),
                new IconData(ShowVaultIcon.class, NUGGET), new IconData(ShowLCreditsIcon.class, EMERALD),
                new IconData(DecorationIcon.class, BLACK_STAINED), new IconData(TradeSlot.class),
                new IconData(TradeSlot.class), new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(StatusIcon.class, STATUS_NONE, STATUS_NOT_READY, STATUS_READY),
                new IconData(DecorationIcon.class, GRAY_STAINED), new IconData(ShowStatusIcon.class, STATUS_NOT_READY, STATUS_READY),
                new IconData(DecorationIcon.class, BLACK_STAINED), new IconData(TradeSlotOther.class),
                new IconData(TradeSlotOther.class), new IconData(TradeSlot.class), new IconData(TradeSlot.class),
                new IconData(DecorationIcon.class, BLACK_STAINED), new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(CancelIcon.class, BARRIER), new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(DecorationIcon.class, BLACK_STAINED), new IconData(TradeSlotOther.class),
                new IconData(TradeSlotOther.class), new IconData(TradeSlot.class), new IconData(TradeSlot.class),
                new IconData(TradeSlot.class), new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(DecorationIcon.class, BLACK_STAINED), new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(TradeSlotOther.class), new IconData(TradeSlotOther.class), new IconData(TradeSlotOther.class),
                new IconData(TradeSlot.class), new IconData(TradeSlot.class), new IconData(TradeSlot.class),
                new IconData(TradeSlot.class), new IconData(DecorationIcon.class, GRAY_STAINED),
                new IconData(TradeSlotOther.class), new IconData(TradeSlotOther.class), new IconData(TradeSlotOther.class),
                new IconData(TradeSlotOther.class), new IconData(TradeSlot.class), new IconData(TradeSlot.class),
                new IconData(TradeSlot.class), new IconData(TradeSlot.class), new IconData(DecorationIcon.class, GRAY_STAINED),
                new IconData(TradeSlotOther.class), new IconData(TradeSlotOther.class), new IconData(TradeSlotOther.class),
                new IconData(TradeSlotOther.class)
        });
    }
}
