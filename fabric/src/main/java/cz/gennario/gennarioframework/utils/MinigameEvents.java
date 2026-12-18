package cz.gennario.gennarioframework.utils;

import lombok.Data;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Blocks the configured actions for players of a minigame.
 */
@Data
public class MinigameEvents {

    public enum EventType {
        BLOCK_BREAK,
        BLOCK_PLACE,
        BLOCK_PLAYER_INTERACT,
        BLOCK_DROP,
        BLOCK_PICKUP,
        BLOCK_PLAYER_DAMAGE,
        BLOCK_TELEPORT_TO_GAME_ZONE,
        BLOCK_CHAT,
        BLOCK_COMMAND
    }

    // fabric events can't be unregistered, so they are registered once for all minigames
    private static final List<MinigameEvents> ALL = new ArrayList<>();

    static {
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, entity) -> !blocked(player, EventType.BLOCK_BREAK));
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> interact(player));
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> interact(player));
        UseItemCallback.EVENT.register((player, level, hand) -> interact(player));
        // like the bukkit event, only the direct damager counts, not who shot the arrow
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victim, source, amount) ->
                !(source.getDirectEntity() instanceof Player damager && blocked(damager, EventType.BLOCK_PLAYER_DAMAGE))
                        && !(victim instanceof Player hurt && blocked(hurt, EventType.BLOCK_PLAYER_DAMAGE)));
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> !blocked(sender, EventType.BLOCK_CHAT));
    }

    private final MinigameAdapter minigameAdapter;
    private final List<EventType> blockedEvents;

    public MinigameEvents(MinigameAdapter minigameAdapter, EventType... blockedEvents) {
        this.minigameAdapter = minigameAdapter;
        this.blockedEvents = new ArrayList<>(List.of(blockedEvents));
        ALL.add(this);
    }

    public void blockEvents(EventType... events) {
        blockedEvents.addAll(List.of(events));
    }

    public void unblockEvents(EventType... events) {
        blockedEvents.removeAll(List.of(events));
    }

    public boolean isBlocked(EventType event) {
        return blockedEvents.contains(event);
    }

    public boolean isPlayerInGame(Player player) {
        return minigameAdapter.getActivePlayers().contains(player.getUUID());
    }

    public static boolean blocked(Player player, EventType type) {
        for (MinigameEvents events : ALL) {
            if (events.isBlocked(type) && events.isPlayerInGame(player)) return true;
        }
        return false;
    }

    // players already in the game may move within the zone
    public static boolean blockedTeleport(ServerPlayer player, cz.gennario.gennarioframework.platform.Pos to) {
        for (MinigameEvents events : ALL) {
            MinigameAdapter adapter = events.minigameAdapter;
            if (events.isBlocked(EventType.BLOCK_TELEPORT_TO_GAME_ZONE) && adapter.gameZoneExists()
                    && adapter.isInsideGameZone(to) && !adapter.isInGame(player)) return true;
        }
        return false;
    }

    private static InteractionResult interact(Player player) {
        return blocked(player, EventType.BLOCK_PLAYER_INTERACT) ? InteractionResult.FAIL : InteractionResult.PASS;
    }
}
