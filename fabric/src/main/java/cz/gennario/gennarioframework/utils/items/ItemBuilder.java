package cz.gennario.gennarioframework.utils.items;

import cz.gennario.gennarioframework.platform.fabric.FabricItem;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.TextFormat;
import cz.gennario.gennarioframework.utils.Pair;
import cz.gennario.gennarioframework.utils.replacement.ReplacementPackage;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// same builder as paper, item components stand in for item meta
public class ItemBuilder {

    private final ItemStack itemStack;
    private ReplacementPackage replacement;

    public ItemBuilder(net.minecraft.world.item.Item material) {
        this(material, 1);
    }

    public ItemBuilder(ItemStack itemStack) {
        this.itemStack = itemStack;
        this.replacement = new ReplacementPackage();
    }

    public ItemBuilder(net.minecraft.world.item.Item material, int amount) {
        this(new ItemStack(material, amount));
    }

    public ItemBuilder(String material, int amount) {
        this(new ItemStack(FabricItem.type(material), amount));
    }

    /* Replacement */

    public void setReplacement(ReplacementPackage replacement) {
        this.replacement = replacement;
    }

    /* Skull settings */

    public ItemBuilder setSkullOwner(String owner) {
        if (itemStack.getItem() == net.minecraft.world.item.Items.PLAYER_HEAD) {
            itemStack.set(DataComponents.PROFILE,
                    net.minecraft.world.item.component.ResolvableProfile.createUnresolved(owner));
        }
        return this;
    }

    public ItemBuilder setSkullBase64(String base64) {
        copyProfile(HeadItem.getSkullByTexture(base64));
        return this;
    }

    public ItemBuilder setSkull(String value) {
        return setSkullOwner(value);
    }

    private void copyProfile(ItemStack head) {
        var profile = head.get(DataComponents.PROFILE);
        if (profile != null) itemStack.set(DataComponents.PROFILE, profile);
    }

    /* Custom model id */

    public int getCustomModelData() {
        CustomModelData data = itemStack.get(DataComponents.CUSTOM_MODEL_DATA);
        if (data == null || data.floats().isEmpty()) throw new IllegalStateException("No custom model data");
        return data.floats().getFirst().intValue();
    }

    public ItemBuilder setCustomModelData(int id) {
        itemStack.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of((float) id), List.of(), List.of(), List.of()));
        return this;
    }

    /* Unbreakable */

    public boolean isUnbreakable() {
        return itemStack.has(DataComponents.UNBREAKABLE);
    }

    public ItemBuilder setUnbreakable(boolean unbreakable) {
        if (unbreakable) itemStack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        else itemStack.remove(DataComponents.UNBREAKABLE);
        return this;
    }

    /* Amount settings */

    public int getAmount() {
        return itemStack.getCount();
    }

    public ItemBuilder setAmount(int amount) {
        itemStack.setCount(amount);
        return this;
    }

    /* Durability settings */

    public int getDurability() {
        return itemStack.getDamageValue();
    }

    public ItemBuilder setDurability(short dur) {
        itemStack.set(DataComponents.DAMAGE, (int) dur);
        return this;
    }

    public ItemBuilder setInfinityDurability() {
        return setDurability(Short.MAX_VALUE);
    }

    /* DisplayName settings */

    public String getName() {
        Component name = itemStack.get(DataComponents.CUSTOM_NAME);
        return name == null ? "" : TextFormat.toLegacy(name);
    }

    public ItemBuilder setDisplayName(String name) {
        if (name == null || name.isEmpty()) itemStack.remove(DataComponents.CUSTOM_NAME);
        else itemStack.set(DataComponents.CUSTOM_NAME, text(name));
        return this;
    }

    public ItemBuilder setName(String name) {
        return setDisplayName(replacement.replace((ServerPlayer) null, name));
    }

    public ItemBuilder setName(ServerPlayer player, String name) {
        if (player == null) return setName(name);
        return setDisplayName(replacement.replace(player, name));
    }

    // names and lore are not italic unless asked for, like bukkit item meta
    private static Component text(String text) {
        return Component.empty().withStyle(style -> style.withItalic(false)).append(TextFormat.component(text));
    }

    /* ItemFlags settings */

    public Set<ItemFlag> getItemFlags() {
        Set<ItemFlag> flags = EnumSet.noneOf(ItemFlag.class);
        Set<DataComponentType<?>> hidden = itemStack
                .getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT).hiddenComponents();
        for (ItemFlag flag : ItemFlag.values()) {
            if (hidden.containsAll(flag.components())) flags.add(flag);
        }
        return flags;
    }

    public ItemBuilder addItemFlag(ItemFlag... itemFlag) {
        TooltipDisplay display = itemStack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        var hidden = new LinkedHashSet<>(display.hiddenComponents());
        for (ItemFlag flag : itemFlag) hidden.addAll(flag.components());
        itemStack.set(DataComponents.TOOLTIP_DISPLAY, new TooltipDisplay(display.hideTooltip(), hidden));
        return this;
    }

    public ItemBuilder addItemFlag(ItemFlag itemFlag) {
        return addItemFlag(new ItemFlag[]{itemFlag});
    }

    public ItemBuilder addItemFlag(List<ItemFlag> itemFlag) {
        itemFlag.forEach(this::addItemFlag);
        return this;
    }

    /* Enchants settings */

    public Map<Holder<Enchantment>, Integer> getEnchants() {
        Map<Holder<Enchantment>, Integer> enchants = new LinkedHashMap<>();
        itemStack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet()
                .forEach(entry -> enchants.put(entry.getKey(), entry.getIntValue()));
        return enchants;
    }

    public List<Pair<Holder<Enchantment>, Integer>> getEnchantments() {
        List<Pair<Holder<Enchantment>, Integer>> list = new ArrayList<>();
        getEnchants().forEach((enchantment, level) -> list.add(new Pair<>(enchantment, level)));
        return list;
    }

    public ItemBuilder addEnchant(Holder<Enchantment> ench, int level) {
        itemStack.enchant(ench, level);
        return this;
    }

    // bukkit enchantment name or id, unknown names are ignored
    public ItemBuilder addEnchant(String name, int level) {
        if (ModPlugin.getServer() == null) return this;
        Identifier id = Identifier.tryParse(name.toLowerCase());
        if (id == null) return this;
        ModPlugin.getServer().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .get(ResourceKey.create(Registries.ENCHANTMENT, id))
                .ifPresent(enchantment -> addEnchant(enchantment, level));
        return this;
    }

    public ItemBuilder addEnchant(List<Pair<Holder<Enchantment>, Integer>> enchantments) {
        enchantments.forEach(pair -> addEnchant(pair.getFirst(), pair.getSecond()));
        return this;
    }

    /* Lore settings */

    private List<String> getLore() {
        ItemLore lore = itemStack.get(DataComponents.LORE);
        return lore == null ? null : lore.lines().stream().map(TextFormat::toLegacy).toList();
    }

    public ItemBuilder setLoreList(List<String> lore) {
        if (lore == null) itemStack.remove(DataComponents.LORE);
        else itemStack.set(DataComponents.LORE, new ItemLore(lore.stream().map(ItemBuilder::text).toList()));
        return this;
    }

    public ItemBuilder setLore(String... lore) {
        return setLoreList(replacement.replace((ServerPlayer) null, Arrays.asList(lore)));
    }

    public ItemBuilder setLore(ServerPlayer player, String... lore) {
        if (player == null) return setLore(lore);
        return setLoreList(replacement.replace(player, Arrays.asList(lore)));
    }

    public ItemBuilder setLore(List<String> lore) {
        return setLoreList(replacement.replace((ServerPlayer) null, lore));
    }

    public ItemBuilder setLore(ServerPlayer player, List<String> lore) {
        if (player == null) return setLore(lore);
        return setLoreList(replacement.replace(player, lore));
    }

    public ItemBuilder removeLoreLine(String line) {
        List<String> lore = new ArrayList<>(getLore());
        if (!lore.contains(line)) return this;
        lore.remove(line);
        return setLoreList(lore);
    }

    public ItemBuilder removeLoreLine(int index) {
        List<String> lore = new ArrayList<>(getLore());
        if (index < 0 || index > lore.size()) return this;
        lore.remove(index);
        return setLoreList(lore);
    }

    public ItemBuilder addLoreLine(String line) {
        List<String> lore = getLore() == null ? new ArrayList<>() : new ArrayList<>(getLore());
        lore.add(line);
        return setLoreList(lore);
    }

    public ItemBuilder addLoreLine(String line, int pos) {
        List<String> lore = new ArrayList<>(getLore());
        lore.set(pos, line);
        return setLoreList(lore);
    }

    /* Dye color settings */

    public ItemBuilder setDyeColor(DyeColor color) {
        itemStack.set(DataComponents.DYE, color);
        return this;
    }

    public ItemBuilder setLeatherColor(int rgb) {
        itemStack.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb));
        return this;
    }

    public ItemBuilder build() {
        return build(null);
    }

    public ItemBuilder build(ServerPlayer player) {
        setName(player, itemStack.has(DataComponents.CUSTOM_NAME) ? getName() : "");
        List<String> lore = getLore();
        if (lore != null) setLore(player, new ArrayList<>(lore));
        return clone();
    }

    public ItemStack toItemStack() {
        return itemStack;
    }

    public ItemBuilder clone() {
        return new ItemBuilder(itemStack);
    }

}
