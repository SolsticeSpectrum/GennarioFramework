package cz.gennario.gennarioframework.utils;

import com.mojang.serialization.Dynamic;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

// base64 nbt, strings written by the paper side use bukkit's format and cannot be read here
public class ItemSerializer {

    public static String itemStackToString(ItemStack item) {
        try {
            var ops = ModPlugin.getServer().registryAccess().createSerializationContext(NbtOps.INSTANCE);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            NbtIo.writeCompressed((CompoundTag) ItemStack.CODEC.encodeStart(ops, item).getOrThrow(), outputStream);
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (IOException | IllegalStateException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static ItemStack stringToItemStack(String data) {
        try {
            var ops = ModPlugin.getServer().registryAccess().createSerializationContext(NbtOps.INSTANCE);
            CompoundTag tag = NbtIo.readCompressed(new ByteArrayInputStream(Base64.getDecoder().decode(data)),
                    NbtAccounter.unlimitedHeap());
            return ItemStack.CODEC.parse(new Dynamic<>(ops, tag)).getOrThrow();
        } catch (IOException | IllegalStateException | IllegalArgumentException e) {
            e.printStackTrace();
            return null;
        }
    }

}
