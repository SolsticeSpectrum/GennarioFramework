package cz.gennario.gennarioframework.utils.packet;

import cz.gennario.gennarioframework.utils.Utils;
import cz.gennario.gennarioframework.utils.items.Items;
import cz.gennario.gennarioframework.utils.replacement.ReplacementPackage;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Getter
@Setter
public class HeadEquipmentValue {

    public enum HeadEquipmentType {
        SYSTEM,
        CONFIG
    }

    private final Items items;
    private HeadEquipmentType type;
    private Section configData;
    private ReplacementPackage replacement;
    private ItemStack systemStack;

    public HeadEquipmentValue(@NotNull HeadEquipmentType type) {
        this.type = type;
        this.items = new Items();
        this.replacement = new ReplacementPackage().append(Utils::colorize);
    }

    public @Nullable ItemStack convert(@Nullable ServerPlayer player) {
        switch (type) {
            case CONFIG:
                return items.setItem(configData, player, replacement);
            case SYSTEM:
                return systemStack;
        }
        return null;
    }

}
