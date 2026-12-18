package cz.gennario.gennarioframework.utilcommands;

import cz.gennario.gennarioframework.Main;
import cz.gennario.gennarioframework.platform.fabric.FabricViewer;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.Worlds;
import cz.gennario.gennarioframework.utils.CustomItems;
import cz.gennario.gennarioframework.utils.items.ItemBuilder;
import cz.gennario.gennarioframework.utils.DefaultFolderCreator;
import cz.gennario.gennarioframework.utils.commands.CommandAPI;
import cz.gennario.gennarioframework.utils.commands.SubCommandArg;
import cz.gennario.gennarioframework.utils.config.Config;
import dev.dejvokep.boostedyaml.YamlDocument;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DMFormatCommand extends CommandAPI {

    private Map<ServerPlayer, InventorySetupInstance> playerInventories;

    public DMFormatCommand(ModPlugin plugin) {
        super(plugin, "dmformat");

        playerInventories = new ConcurrentHashMap<>();

        
        File dmformat = new File(Main.getInstance().getDataFolder(), "dmformat");
        if (!dmformat.exists()) {
            dmformat.mkdirs();
            new DefaultFolderCreator(Main.getInstance(), "dmformat", "example_format", Main.getInstance().getResource("dmformat/example_format.yml"));
        }

        File outputs = new File(dmformat, "outputs");
        if (!outputs.exists()) {
            outputs.mkdirs();
        }

        addCommand("format")
                .setPermission("gennarioframework.dmformat.format")
                .setDescription("Format DMFormat message")
                .addArg("template", SubCommandArg.CommandArgType.REQUIRED, SubCommandArg.CommandArgValue.STRING, () -> {
                    List<String> formats = new java.util.ArrayList<>();
                    for (File file : new File(Main.getInstance().getDataFolder(), "dmformat").listFiles()) {
                        if (file.isFile() && file.getName().endsWith(".yml")) {
                            formats.add(file.getName().substring(0, file.getName().length() - 4));
                        }
                    }
                    return formats;
                })
                .addArg("arg1", SubCommandArg.CommandArgType.OPTIONAL, SubCommandArg.CommandArgValue.STRING)
                .addArg("arg2", SubCommandArg.CommandArgType.OPTIONAL, SubCommandArg.CommandArgValue.STRING)
                .addArg("arg3", SubCommandArg.CommandArgType.OPTIONAL, SubCommandArg.CommandArgValue.STRING)
                .addArg("arg4", SubCommandArg.CommandArgType.OPTIONAL, SubCommandArg.CommandArgValue.STRING)
                .setAllowConsoleSender(false)
                .setResponse((sender, label, commandArgs) -> {
                    String template = commandArgs[0].getAsString();

                    String arg1 = "";
                    String arg2 = "";
                    String arg3 = "";
                    String arg4 = "";

                    if (commandArgs.length > 1) arg1 = commandArgs[1].getAsString();
                    if (commandArgs.length > 2) arg2 = commandArgs[2].getAsString();
                    if (commandArgs.length > 3) arg3 = commandArgs[3].getAsString();
                    if (commandArgs.length > 4) arg4 = commandArgs[4].getAsString();

                    ServerPlayer player = sender.getPlayer();
                    open(player, template, new String[]{arg1, arg2, arg3, arg4});
                    player.sendSystemMessage(Component.literal("§aInventory opened! Now you can setup your DMFormat message by placing items in the inventory and then closing it."));
                });

        buildCommand();
    }

    public YamlDocument getTemplateYaml(String template) {
        Config config = new Config(Main.getInstance(), "dmformat", template, false);
        config.setUpdate(false);
        try {
            config.loadIfNotExist();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return config.getYamlDocument();
    }


    private void open(ServerPlayer player, String template, String[] args) {
        SimpleContainer inventory = new SimpleContainer(54);
        InventorySetupInstance instance = new InventorySetupInstance(player, inventory, getTemplateYaml(template),
                args[0], args[1], args[2], args[3]);
        playerInventories.put(player, instance);
        player.openMenu(new SimpleMenuProvider((id, items, viewer) -> new ChestMenu(MenuType.GENERIC_9x6, id, items, inventory, 6) {
            @Override
            public void removed(net.minecraft.world.entity.player.Player closing) {
                super.removed(closing);
                if (playerInventories.remove(player, instance)) close(player, instance);
            }
        }, Component.literal("DMFormat - " + template)));
    }

    private void close(ServerPlayer player, InventorySetupInstance instance) {
                SimpleContainer inventory = instance.getInventory();
                if (inventory.isEmpty()) {
                    player.sendSystemMessage(Component.literal("§cYou closed the inventory without placing any items. DMFormat message creation cancelled."));
                    return;
                }

                String outputId = instance.getTemplate().getFile().getName().replace(".yml", "") + "_" + UUID.randomUUID().toString().substring(0, 5);

                Config config = new Config(Main.getInstance(), "dmformat/outputs", outputId, false);
                config.setUpdate(false);
                try {
                    config.loadIfNotExist();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                YamlDocument templateYAML = instance.getTemplate();
                YamlDocument outputYAML = config.getYamlDocument();

                for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                    ItemStack item = inventory.getItem(slot);
                    if (item.isEmpty()) continue;

                    if (!CustomItems.isCustom(item)) {
                        continue;
                    }
                    String itemId = BuiltInRegistries.ITEM.getKey(item.getItem()).toString();

                    if (templateYAML.contains("format")) {
                        String itemPath = "items.generated_item_" + slot;

                        // Rekurzivní kopírování celé sekce
                        copySection(templateYAML.getSection("format"), outputYAML, itemPath, instance, item, getItemDisplayName(item, itemId), itemId, slot);

                        outputYAML.set(itemPath + ".material", BuiltInRegistries.ITEM.getKey(item.getItem()).getPath().toUpperCase());
                        outputYAML.set(itemPath + ".model_data", new ItemBuilder(item).getCustomModelData());
                        outputYAML.set(itemPath + ".slot", slot);
                    }
                }

                try {
                    outputYAML.save();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

                player.sendSystemMessage(Component.literal("§aDMFormat has been formatted and saved to §f/dmformat/outputs/" + outputId + ".yml"));
                new FabricViewer(player).playSound(Worlds.pos(player, player.position()), "minecraft:entity.player.levelup", 1f, 1f);
    }

    private void copySection(dev.dejvokep.boostedyaml.block.implementation.Section source, YamlDocument target, String targetPath, InventorySetupInstance instance, ItemStack item, String itemName, String nexoId, int slot) {
        for (Object keyObj : source.getKeys()) {
            String key = keyObj.toString();
            Object value = source.get(key);
            String newPath = targetPath + "." + key;

            if (value instanceof dev.dejvokep.boostedyaml.block.implementation.Section) {
                // Rekurzivně zpracuj vnořenou sekci
                copySection((dev.dejvokep.boostedyaml.block.implementation.Section) value, target, newPath, instance, item, itemName, nexoId, slot);
            } else {
                // Nahraď placeholdery a nastav hodnotu
                Object replaced = replacePlaceholders(value, instance, item, itemName, nexoId, slot);
                target.set(newPath, replaced);
            }
        }
    }

    private Object replacePlaceholders(Object value, InventorySetupInstance instance, ItemStack item, String itemName, String nexoId, int slot) {
        if (value instanceof String) {
            String str = (String) value;
            str = str.replace("%var1%", instance.getArg1());
            str = str.replace("%var2%", instance.getArg2());
            str = str.replace("%var3%", instance.getArg3());
            str = str.replace("%var4%", instance.getArg4());

            // Formátované čísla
            try {
                str = str.replace("%var1_formatted%", formatNumber(instance.getArg1()));
                str = str.replace("%var2_formatted%", formatNumber(instance.getArg2()));
                str = str.replace("%var3_formatted%", formatNumber(instance.getArg3()));
                str = str.replace("%var4_formatted%", formatNumber(instance.getArg4()));
            } catch (NumberFormatException ignored) {}

            // Item placeholdery
            str = str.replace("%item_name%", itemName);
            str = str.replace("%item_id%", nexoId);

            return str;
        } else if (value instanceof List) {
            List<Object> newList = new java.util.ArrayList<>();
            for (Object obj : (List<?>) value) {
                newList.add(replacePlaceholders(obj, instance, item, itemName, nexoId, slot));
            }
            return newList;
        }
        return value;
    }

    private String formatNumber(String number) {
        try {
            double num = Double.parseDouble(number);
            java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
            java.text.DecimalFormatSymbols symbols = new java.text.DecimalFormatSymbols();
            symbols.setGroupingSeparator('.');
            df.setDecimalFormatSymbols(symbols);
            return df.format(num);
        } catch (NumberFormatException e) {
            return number;
        }
    }

    private String getItemDisplayName(ItemStack item, String id) {
        return item.getHoverName().getString();
    }


    @Getter
    @AllArgsConstructor
    public class InventorySetupInstance {
        private ServerPlayer player;
        private SimpleContainer inventory;

        private YamlDocument template;
        private String arg1;
        private String arg2;
        private String arg3;
        private String arg4;
    }

}
