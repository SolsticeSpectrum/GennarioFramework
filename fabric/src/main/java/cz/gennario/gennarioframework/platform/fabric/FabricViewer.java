package cz.gennario.gennarioframework.platform.fabric;

import cz.gennario.gennarioframework.platform.Item;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.Viewer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.CustomData;

import java.util.UUID;

public class FabricViewer implements Viewer {

    private final MinecraftServer server;
    private final UUID id;
    private ServerPlayer last;

    public FabricViewer(ServerPlayer player) {
        this.server = player.level().getServer();
        this.id = player.getUUID();
        this.last = player;
    }

    // the player object changes on respawn and rejoin
    public ServerPlayer player() {
        ServerPlayer current = server.getPlayerList().getPlayer(id);
        if (current != null) last = current;
        return last;
    }

    public static ServerPlayer of(Viewer viewer) {
        return ((FabricViewer) viewer).player();
    }

    @Override
    public UUID id() {
        return id;
    }

    @Override
    public String name() {
        return last.getGameProfile().name();
    }

    @Override
    public boolean isOnline() {
        return server.getPlayerList().getPlayer(id) != null;
    }

    @Override
    public boolean isSneaking() {
        return player().isShiftKeyDown();
    }

    @Override
    public Pos pos() {
        ServerPlayer player = player();
        return Worlds.pos(player, player.position());
    }

    @Override
    public Pos eyePos() {
        ServerPlayer player = player();
        return Worlds.pos(player, player.getEyePosition());
    }

    @Override
    public void sendMessage(String message) {
        player().sendSystemMessage(TextFormat.component(message));
    }

    @Override
    public void sendItemHover(String message, Item item) {
        HoverEvent hover = new HoverEvent.ShowItem(ItemStackTemplate.fromNonEmptyStack(FabricItem.of(item)));
        player().sendSystemMessage(TextFormat.component(message).withStyle(style -> style.withHoverEvent(hover)));
    }

    @Override
    public void playSound(Pos at, String sound, float volume, float pitch) {
        SoundEvent event = SoundEvent.createVariableRangeEvent(Identifier.parse(sound));
        player().connection.send(new ClientboundSoundPacket(Holder.direct(event), SoundSource.MASTER,
                at.x(), at.y(), at.z(), volume, pitch, 0L));
    }

    @Override
    public void setVelocity(double x, double y, double z) {
        ServerPlayer player = player();
        player.setDeltaMovement(x, y, z);
        player.syncVelocity = true;
    }

    @Override
    public void performCommand(String command) {
        server.getCommands().performPrefixedCommand(player().createCommandSourceStack(), command);
    }

    private ItemStack held() {
        return player().getItemInHand(InteractionHand.MAIN_HAND);
    }

    @Override
    public int heldAmount() {
        ItemStack held = held();
        return held.isEmpty() ? 0 : held.getCount();
    }

    @Override
    public String heldTag(String key) {
        CompoundTag tag = held().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getString(key).orElse(null);
    }

    @Override
    public void takeHeld(int amount) {
        held().shrink(amount);
    }

    @Override
    public void give(Item item) {
        player().getInventory().add(FabricItem.of(item).copy());
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof FabricViewer other && other.id.equals(id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

}
