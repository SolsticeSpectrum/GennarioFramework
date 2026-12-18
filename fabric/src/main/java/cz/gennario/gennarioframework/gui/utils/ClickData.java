package cz.gennario.gennarioframework.gui.utils;

import cz.gennario.gennarioframework.gui.GennarioGUI;
import lombok.Data;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

@Data
public class ClickData {

    // bukkit's names for the clicks
    public enum ClickType {
        LEFT, RIGHT, SHIFT_LEFT, SHIFT_RIGHT, MIDDLE, NUMBER_KEY, DOUBLE_CLICK, DROP, CONTROL_DROP, SWAP_OFFHAND, UNKNOWN;

        public static ClickType of(ContainerInput input, int button) {
            return switch (input) {
                case PICKUP -> button == 0 ? LEFT : RIGHT;
                case QUICK_MOVE -> button == 0 ? SHIFT_LEFT : SHIFT_RIGHT;
                case SWAP -> button == 40 ? SWAP_OFFHAND : NUMBER_KEY;
                case CLONE -> MIDDLE;
                case THROW -> button == 0 ? DROP : CONTROL_DROP;
                case PICKUP_ALL -> DOUBLE_CLICK;
                case QUICK_CRAFT -> UNKNOWN;
            };
        }

        public boolean isShiftClick() {
            return this == SHIFT_LEFT || this == SHIFT_RIGHT;
        }
    }

    private ServerPlayer player;
    private GennarioGUI gennarioGUI;
    private int slot;
    private int rawSlot;
    private ItemStack itemStack;
    private ClickType clickType;

    public ClickData(GennarioGUI gennarioGUI, ServerPlayer clicker, int slot, ItemStack itemStack, ClickType clickType) {
        // paper passes getKiller() here, so it is usually null there too
        this.player = clicker.getLastHurtByPlayer() instanceof ServerPlayer killer ? killer : null;
        this.gennarioGUI = gennarioGUI;
        this.slot = slot;
        this.rawSlot = slot;
        this.itemStack = itemStack;
        this.clickType = clickType;
    }
}
