package de.codingair.tradesystem.spigot.extras.external.credit;

import de.codingair.codingapi.tools.items.ItemBuilder;
import de.codingair.codingapi.tools.items.XMaterial;
import de.codingair.tradesystem.spigot.trade.gui.layout.Pattern;
import de.codingair.tradesystem.spigot.trade.gui.layout.types.impl.basic.*;
import de.codingair.tradesystem.spigot.trade.gui.layout.utils.IconData;
import org.bukkit.inventory.ItemStack;

public class DefaultCreditPattern extends Pattern {
    public static final String NAME = "Standard-Credit";

    private static final ItemStack BLACK_STAINED = new ItemBuilder(XMaterial.BLACK_STAINED_GLASS_PANE).getItem();
    private static final ItemStack GRAY_STAINED = new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE).getItem();
    private static final ItemStack EMERALD = new ItemBuilder(XMaterial.EMERALD).getItem(); // kredi için emerald örnek
    private static final ItemStack BARRIER = new ItemBuilder(XMaterial.BARRIER).getItem();
    private static final ItemStack STATUS_NONE = new ItemBuilder(XMaterial.LIGHT_GRAY_TERRACOTTA).getItem();
    private static final ItemStack STATUS_READY = new ItemBuilder(XMaterial.LIME_TERRACOTTA).getItem();
    private static final ItemStack STATUS_NOT_READY = new ItemBuilder(XMaterial.RED_TERRACOTTA).getItem();

    static {
        BLACK_STAINED.setItemMeta(null);
        GRAY_STAINED.setItemMeta(null);
        EMERALD.setItemMeta(null);
        BARRIER.setItemMeta(null);
        STATUS_NONE.setItemMeta(null);
        STATUS_READY.setItemMeta(null);
        STATUS_NOT_READY.setItemMeta(null);
    }

    public DefaultCreditPattern() {
        super(NAME, new IconData[] {
                /*0*/   new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(CreditIcon.class, EMERALD),
                new IconData(DecorationIcon.class, GRAY_STAINED),
                /*5*/   new IconData(ShowCreditIcon.class, EMERALD),
                new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(TradeSlot.class),
                /*10*/  new IconData(TradeSlot.class),
                new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(StatusIcon.class, STATUS_NONE, STATUS_NOT_READY, STATUS_READY),
                new IconData(DecorationIcon.class, GRAY_STAINED),
                new IconData(ShowStatusIcon.class, STATUS_NOT_READY, STATUS_READY),
                /*15*/  new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(TradeSlotOther.class),
                new IconData(TradeSlotOther.class),
                new IconData(TradeSlot.class),
                new IconData(TradeSlot.class),
                /*20*/  new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(CancelIcon.class, BARRIER),
                new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(DecorationIcon.class, BLACK_STAINED),
                /*25*/  new IconData(TradeSlotOther.class),
                new IconData(TradeSlotOther.class),
                new IconData(TradeSlot.class),
                new IconData(TradeSlot.class),
                new IconData(TradeSlot.class),
                /*30*/  new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(DecorationIcon.class, BLACK_STAINED),
                new IconData(TradeSlotOther.class),
                new IconData(TradeSlotOther.class),
                /*35*/  new IconData(TradeSlotOther.class),
                new IconData(TradeSlot.class),
                new IconData(TradeSlot.class),
                new IconData(TradeSlot.class),
                new IconData(TradeSlot.class),
                /*40*/  new IconData(DecorationIcon.class, GRAY_STAINED),
                new IconData(TradeSlotOther.class),
                new IconData(TradeSlotOther.class),
                new IconData(TradeSlotOther.class),
                new IconData(TradeSlotOther.class),
                /*45*/  new IconData(TradeSlot.class),
                new IconData(TradeSlot.class),
                new IconData(TradeSlot.class),
                new IconData(TradeSlot.class),
                new IconData(DecorationIcon.class, GRAY_STAINED),
                /*50*/  new IconData(TradeSlotOther.class),
                new IconData(TradeSlotOther.class),
                new IconData(TradeSlotOther.class),
                new IconData(TradeSlotOther.class),
        });
    }
}
