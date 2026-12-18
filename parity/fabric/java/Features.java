import com.sk89q.worldedit.extent.clipboard.BlockArrayClipboard;
import com.sk89q.worldedit.extent.clipboard.io.BuiltInClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardWriter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.world.block.BlockTypes;
import cz.gennario.gennarioframework.gui.GennarioGUI;
import cz.gennario.gennarioframework.gui.GUIComponent;
import cz.gennario.gennarioframework.gui.GUIContainer;
import cz.gennario.gennarioframework.gui.containers.GUIPagedContainer;
import cz.gennario.gennarioframework.gui.utils.ClickData;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.Worlds;
import cz.gennario.gennarioframework.test.ResolutionSetupUtil;
import cz.gennario.gennarioframework.utils.InventoryBackupUtil;
import cz.gennario.gennarioframework.utils.ItemLooper;
import cz.gennario.gennarioframework.utils.MinigameAdapter;
import cz.gennario.gennarioframework.utils.MinigameEvents.EventType;
import cz.gennario.gennarioframework.utils.packet.PacketUtils;
import cz.gennario.gennarioframework.world.WorldConfigBuilder;
import cz.gennario.gennarioframework.world.WorldManagerImpl;
import cz.gennario.gennarioframework.world.WorldType;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.HashedStack;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

// behaviour of the parts only a running server with players can show: screens, mixins, worlds.
// client packets go into the same handlers the network uses, expectations follow the paper code
final class Features {

    private interface Step {
        void run() throws Throwable;
    }

    private record Timed(int ticks, String name, Step step) {
    }

    private final ArrayDeque<Timed> steps = new ArrayDeque<>();
    private final List<String> out = new ArrayList<>();
    private final MinecraftServer server;
    private final ModPlugin plugin = new ModPlugin("gennarioprobe");
    private int waited;

    Features(MinecraftServer server) throws Exception {
        this.server = server;
        gui();
        paged();
        minigame();
        screen();
        looper();
        clicks();
        worlds();
    }

    // false once everything ran
    boolean step() throws Exception {
        Timed next = steps.peek();
        if (next == null) {
            Files.write(Path.of(System.getProperty("probe.out") + ".features"), out);
            return false;
        }
        if (waited++ < next.ticks) return true;
        waited = 0;
        steps.poll();
        try {
            next.step.run();
        } catch (Throwable e) {
            out.add("FAIL " + next.name + " threw " + e);
            e.printStackTrace();
        }
        return true;
    }

    private void then(String name, Step step) {
        steps.add(new Timed(2, name, step));
    }

    private void after(int ticks, String name, Step step) {
        steps.add(new Timed(ticks, name, step));
    }

    private void check(String name, boolean ok, Object... detail) {
        out.add((ok ? "PASS " : "FAIL ") + name + (ok || detail.length == 0 ? "" : " " + List.of(detail)));
    }

    private ServerPlayer a() {
        return server.getPlayerList().getPlayerByName("A");
    }

    private ServerPlayer b() {
        return server.getPlayerList().getPlayerByName("B");
    }

    private static GUIComponent button(ItemStack stack, List<ClickData.ClickType> clicks) {
        return new GUIComponent() {
            @Override
            public ItemStack initStack(ServerPlayer player) {
                return stack;
            }

            @Override
            public void onClick(ServerPlayer player, ClickData data) {
                clicks.add(data.getClickType());
            }
        };
    }

    private void click(int slot, int button, ContainerInput input) {
        var menu = a().containerMenu;
        a().connection.handleContainerClick(new ServerboundContainerClickPacket(menu.containerId, menu.getStateId(),
                (short) slot, (byte) button, input, Int2ObjectMaps.emptyMap(), HashedStack.EMPTY));
    }

    private void close() {
        a().connection.handleContainerClose(new ServerboundContainerClosePacket(a().containerMenu.containerId));
    }

    private boolean inGui() {
        return a().containerMenu.getClass().getSimpleName().equals("GUIMenu");
    }

    private void gui() {
        List<ClickData.ClickType> clicks = new ArrayList<>();
        int[] opened = {0}, closed = {0}, stacks = {0};
        GennarioGUI gui = new GennarioGUI("Probe", 3) {
            @Override
            public GUIContainer init(ServerPlayer player, GUIContainer container) {
                container.setComponent(0, button(new ItemStack(Items.DIAMOND), clicks));
                container.setComponent(1, new GUIComponent() {
                    @Override
                    public ItemStack initStack(ServerPlayer p) {
                        return new ItemStack(Items.STICK, Math.min(64, ++stacks[0]));
                    }

                    @Override
                    public void onClick(ServerPlayer p, ClickData data) {
                    }
                });
                return container;
            }

            @Override
            public void onOpen(ServerPlayer player) {
                opened[0]++;
            }

            @Override
            public void onClose(ServerPlayer player) {
                closed[0]++;
            }
        };
        then("gui open", () -> {
            a().setGameMode(GameType.SURVIVAL);
            a().getInventory().clearContent();
            gui.open(a());
        });
        then("gui shown", () -> {
            check("gui opens", inGui(), a().containerMenu);
            check("gui item placed", a().containerMenu.getSlot(0).getItem().is(Items.DIAMOND));
            click(0, 0, ContainerInput.PICKUP);
            click(0, 1, ContainerInput.PICKUP);
            click(0, 0, ContainerInput.QUICK_MOVE);
            check("gui click types", clicks.equals(List.of(ClickData.ClickType.LEFT, ClickData.ClickType.RIGHT,
                    ClickData.ClickType.SHIFT_LEFT)), clicks);
            check("gui item cannot be taken", a().containerMenu.getSlot(0).getItem().is(Items.DIAMOND)
                    && a().containerMenu.getCarried().isEmpty() && a().getInventory().isEmpty());
            a().getInventory().setItem(0, new ItemStack(Items.APPLE));
            // hotbar slot 0 sits after 27 gui and 27 main inventory slots
            click(54, 0, ContainerInput.QUICK_MOVE);
            check("gui blocks shift clicking items in", a().getInventory().getItem(0).is(Items.APPLE),
                    a().getInventory().getItem(0));
            click(2, 0, ContainerInput.SWAP);
            check("gui blocks hotbar swap", a().getInventory().getItem(0).is(Items.APPLE)
                    && a().containerMenu.getSlot(2).getItem().isEmpty());
        });
        then("gui close", () -> {
            gui.getSettings().setPreventClose(true);
            gui.getSettings().setReopenDelay(3);
            close();
        });
        after(10, "gui reopened", () -> {
            check("gui onClose", closed[0] == 1, closed[0]);
            check("gui preventClose reopens", inGui(), a().containerMenu);
            gui.getSettings().setPreventClose(false);
        });
        int[] before = {0};
        then("gui auto update", () -> {
            before[0] = stacks[0];
            gui.autoUpdate(2);
        });
        after(12, "gui updated", () -> {
            check("gui auto update", stacks[0] > before[0], before[0], stacks[0]);
            gui.unregister();
        });
        after(4, "gui unregister", () -> {
            check("gui unregister closes", !inGui(), a().containerMenu);
            a().getInventory().clearContent();
        });
    }

    private void paged() {
        List<ClickData.ClickType> clicks = new ArrayList<>();
        GUIPagedContainer pages = new GUIPagedContainer(1, 2) {
            @Override
            public void initItems(ServerPlayer player, GUIPagedContainer container) {
                container.insert(player, button(new ItemStack(Items.STONE), clicks));
                container.insert(player, button(new ItemStack(Items.DIRT), clicks));
                container.insert(player, button(new ItemStack(Items.SAND), clicks));
            }
        };
        GennarioGUI gui = new GennarioGUI("Pages", 1) {
            @Override
            public GUIContainer init(ServerPlayer player, GUIContainer container) {
                container.setContainer(0, pages);
                return container;
            }

            @Override
            public void onOpen(ServerPlayer player) {
            }

            @Override
            public void onClose(ServerPlayer player) {
            }
        };
        then("paged open", () -> gui.open(a()));
        then("paged first", () -> {
            check("paged first page", a().containerMenu.getSlot(0).getItem().is(Items.STONE)
                    && a().containerMenu.getSlot(1).getItem().is(Items.DIRT), a().containerMenu.getSlot(0).getItem());
            check("paged next", pages.nextPage(a()));
            gui.update(a());
        });
        then("paged second", () -> {
            check("paged second page", a().containerMenu.getSlot(0).getItem().is(Items.SAND)
                    && a().containerMenu.getSlot(1).getItem().isEmpty(), a().containerMenu.getSlot(0).getItem());
            gui.unregister();
        });
    }

    private BlockPos floor() {
        return a().blockPosition().below();
    }

    private void drop() {
        a().connection.handlePlayerAction(new ServerboundPlayerActionPacket(
                ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS, BlockPos.ZERO, Direction.DOWN));
    }

    private void place() {
        BlockPos on = a().blockPosition().offset(2, -1, 0);
        a().level().setBlockAndUpdate(on, Blocks.BEDROCK.defaultBlockState());
        a().level().setBlockAndUpdate(on.above(), Blocks.AIR.defaultBlockState());
        a().getInventory().setSelectedSlot(0);
        a().getInventory().setItem(0, new ItemStack(Items.STONE, 1));
        a().connection.handleUseItemOn(new ServerboundUseItemOnPacket(InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(on).add(0, 0.5, 0), Direction.UP, on, false), 1));
    }

    private boolean placed() {
        return a().level().getBlockState(a().blockPosition().offset(2, 0, 0)).is(Blocks.STONE);
    }

    private BlockPos broken() {
        BlockPos at = a().blockPosition().offset(-2, 0, 0);
        a().level().setBlockAndUpdate(at, Blocks.STONE.defaultBlockState());
        a().connection.handlePlayerAction(new ServerboundPlayerActionPacket(
                ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, at, Direction.UP, 2));
        return at;
    }

    private ItemEntity touch() {
        a().getInventory().clearContent();
        ItemEntity item = new ItemEntity(a().level(), a().getX(), a().getY(), a().getZ(), new ItemStack(Items.EMERALD));
        item.setNoPickUpDelay();
        a().level().addFreshEntity(item);
        item.playerTouch(a());
        return item;
    }

    private boolean sees(ServerPlayer viewer, ServerPlayer target) throws Exception {
        Field map = server.overworld().getChunkSource().chunkMap.getClass().getDeclaredField("entityMap");
        map.setAccessible(true);
        Object tracked = ((Map<?, ?>) map.get(target.level().getChunkSource().chunkMap)).get(target.getId());
        Field seen = tracked.getClass().getDeclaredField("seenBy");
        seen.setAccessible(true);
        return ((Set<?>) seen.get(tracked)).contains(viewer.connection);
    }

    private void minigame() {
        List<String> events = new ArrayList<>();
        MinigameAdapter[] game = new MinigameAdapter[1];
        Pos[] back = new Pos[1];
        then("minigame setup", () -> {
            game[0] = new MinigameAdapter(plugin, new InventoryBackupUtil(plugin, "backup"),
                    MinigameAdapter.GameMode.SINGLE_GAME, Worlds.pos(a(), a().position().add(3, 0, 3))) {
                @Override
                public void onPlayerJoin(ServerPlayer player) {
                    events.add("join");
                }

                @Override
                public void onPlayerLeave(ServerPlayer player) {
                    events.add("leave");
                }
            };
            b().teleportTo(a().getX() + 1, a().getY(), a().getZ() + 1);
            a().setGameMode(GameType.CREATIVE);
        });
        after(10, "minigame join", () -> {
            check("players see each other first", sees(a(), b()) && sees(b(), a()));
            // controls: the same actions work while nothing is blocked
            a().getInventory().clearContent();
            place();
            check("control place", placed());
            check("control break", a().level().getBlockState(broken()).isAir());
            a().setGameMode(GameType.SURVIVAL);
            check("control pickup", !touch().isAlive());
            a().setGameMode(GameType.CREATIVE);

            a().getInventory().clearContent();
            a().getInventory().setItem(5, new ItemStack(Items.COMPASS, 2));
            back[0] = Worlds.pos(a(), a().position());
            game[0].addPlayer(a());
            check("minigame join callback", events.equals(List.of("join")) && game[0].isInGame(a()), events);
            check("minigame clears inventory", a().getInventory().isEmpty());
        });
        after(10, "minigame hidden", () -> {
            check("minigame teleports to spawn", a().position().distanceTo(Worlds.vec(back[0])) > 3, a().position());
            check("single game hides others", !sees(a(), b()));
            check("others still see the player", sees(b(), a()));

            var toggles = game[0].getMinigameEvents();
            a().setGameMode(GameType.CREATIVE);
            a().level().setBlockAndUpdate(a().blockPosition().offset(2, 0, 0), Blocks.AIR.defaultBlockState());
            toggles.blockEvents(EventType.BLOCK_PLACE);
            place();
            check("blocks place", !placed() && a().getInventory().getItem(0).getCount() == 1);
            toggles.unblockEvents(EventType.BLOCK_PLACE);

            toggles.blockEvents(EventType.BLOCK_BREAK);
            check("blocks break", a().level().getBlockState(broken()).is(Blocks.STONE));
            toggles.unblockEvents(EventType.BLOCK_BREAK);

            a().setGameMode(GameType.SURVIVAL);
            a().getInventory().clearContent();
            a().getInventory().setSelectedSlot(0);
            a().getInventory().setItem(0, new ItemStack(Items.APPLE, 3));
            toggles.blockEvents(EventType.BLOCK_DROP);
            drop();
            check("blocks drop", a().getInventory().countItem(Items.APPLE) == 3, a().getInventory().countItem(Items.APPLE));
            toggles.unblockEvents(EventType.BLOCK_DROP);
            drop();
            check("control drop", a().getInventory().countItem(Items.APPLE) == 0);

            toggles.blockEvents(EventType.BLOCK_PICKUP);
            ItemEntity item = touch();
            check("blocks pickup", item.isAlive() && a().getInventory().isEmpty());
            item.discard();
            toggles.unblockEvents(EventType.BLOCK_PICKUP);

            toggles.blockEvents(EventType.BLOCK_PLAYER_DAMAGE);
            float health = a().getHealth();
            a().hurtServer(a().level(), a().damageSources().playerAttack(b()), 2);
            check("blocks damage", a().getHealth() == health, a().getHealth());
            toggles.unblockEvents(EventType.BLOCK_PLAYER_DAMAGE);

            toggles.blockEvents(EventType.BLOCK_COMMAND);
            a().connection.handleChatCommand(new ServerboundChatCommandPacket("gamemode spectator"));
        });
        after(5, "minigame command", () -> {
            check("blocks commands", a().gameMode() == GameType.SURVIVAL, a().gameMode());
            game[0].getMinigameEvents().unblockEvents(EventType.BLOCK_COMMAND);
            a().connection.handleChatCommand(new ServerboundChatCommandPacket("gamemode creative"));
        });
        after(5, "minigame zone", () -> {
            check("control command", a().gameMode() == GameType.CREATIVE, a().gameMode());
            Vec3 at = b().position();
            Pos zone = Worlds.pos(a(), at.add(20, 0, 20));
            game[0].createGameZone(zone.add(-2, -2, -2), zone.add(2, 2, 2));
            game[0].blockEvents(EventType.BLOCK_TELEPORT_TO_GAME_ZONE);
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    "tp B " + zone.x() + " " + zone.y() + " " + zone.z());
            check("blocks teleport into zone", b().position().distanceTo(at) < 0.5, b().position(), at);
            a().teleportTo(zone.x(), zone.y(), zone.z());
            check("player in game may enter zone", a().position().distanceTo(Worlds.vec(zone)) < 0.5, a().position());
            game[0].removePlayer(a());
        });
        after(10, "minigame leave", () -> {
            check("minigame leave callback", events.equals(List.of("join", "leave")) && !game[0].isInGame(a()), events);
            check("minigame restores inventory", a().getInventory().getItem(5).is(Items.COMPASS)
                    && a().getInventory().getItem(5).getCount() == 2, a().getInventory().getItem(5));
            check("minigame teleports back", a().position().distanceTo(Worlds.vec(back[0])) < 0.5, a().position());
            check("minigame shows players again", sees(a(), b()) && sees(b(), a()));
        });
    }

    private Object session() throws Exception {
        Field sessions = ResolutionSetupUtil.class.getDeclaredField("activeSessions");
        sessions.setAccessible(true);
        return ((Map<?, ?>) sessions.get(null)).get(a().getUUID());
    }

    private void screen() {
        then("screen start", () -> {
            ResolutionSetupUtil.register(plugin);
            a().getInventory().setSelectedSlot(0);
            ResolutionSetupUtil.startResolutionSetup(a());
        });
        after(3, "screen scroll", () -> {
            var session = (ResolutionSetupUtil.ResolutionSetupSession) session();
            check("screen shows a block display", session.setupDisplay != null && session.setupDisplay.isAlive());
            double width = session.currentWidth;
            a().connection.handleSetCarriedItem(new ServerboundSetCarriedItemPacket(1));
            check("screen scroll changes width", Math.abs(session.currentWidth - width) > 0.1, width, session.currentWidth);
            check("screen scroll keeps the held slot", a().getInventory().getSelectedSlot() == 0);
            a().connection.handlePunch(new ServerboundPunchPacket());
            check("screen left click moves to height",
                    session.phase == ResolutionSetupUtil.ResolutionSetupSession.SetupPhase.HEIGHT_ADJUSTMENT, session.phase);
            a().connection.handlePunch(new ServerboundPunchPacket());
        });
        after(3, "screen done", () -> {
            check("screen setup finishes", ResolutionSetupUtil.hasPlayerSettings(a())
                    && !ResolutionSetupUtil.isInSetup(a()));
        });
    }

    private void looper() {
        List<ItemStack> got = new ArrayList<>();
        then("looper open", () -> {
            a().getInventory().clearContent();
            new ItemLooper(a(), got::addAll);
        });
        then("looper close", () -> {
            a().containerMenu.getSlot(0).set(new ItemStack(Items.GOLD_INGOT, 4));
            close();
            check("item looper reports items", got.size() == 1 && got.getFirst().getCount() == 4, got);
            check("item looper gives them back", a().getInventory().countItem(Items.GOLD_INGOT) == 4);
        });
    }

    private void clicks() {
        List<String> got = new ArrayList<>();
        then("packet clicks", () -> {
            int id = PacketUtils.generateRandomEntityId();
            PacketUtils.entityClickMap.put(id, (types, player) -> got.add(types.toString()));
            a().connection.handleAttack(new ServerboundAttackPacket(id));
            a().connection.handleInteract(new ServerboundInteractPacket(id, InteractionHand.MAIN_HAND, Vec3.ZERO, false));
            check("packet entity clicks", got.equals(List.of("[LEFT]", "[RIGHT]")), got);
            PacketUtils.entityClickMap.remove(id);
        });
    }

    private Path schematic() throws Exception {
        var clipboard = new BlockArrayClipboard(new CuboidRegion(BlockVector3.ZERO, BlockVector3.ZERO));
        clipboard.setBlock(BlockVector3.ZERO, BlockTypes.GOLD_BLOCK.getDefaultState());
        Path file = Files.createTempFile("probe", ".schem");
        try (ClipboardWriter writer = BuiltInClipboardFormat.SPONGE_V3_SCHEMATIC.getWriter(
                new FileOutputStream(file.toFile()))) {
            writer.write(clipboard);
        }
        return file;
    }

    private void worlds() {
        WorldManagerImpl[] manager = new WorldManagerImpl[1];
        String id = "probe" + UUID.randomUUID().toString().substring(0, 8);
        then("world load", () -> {
            manager[0] = new WorldManagerImpl(plugin, List.of());
            manager[0].loadWorldAsync(new WorldConfigBuilder().name(id).type(WorldType.TEMPORARY).build());
        });
        after(20, "world loaded", () -> {
            ServerLevel level = Worlds.level(server, id);
            check("world loads", level != null);
            a().teleportTo(level, 0.5, 120, 0.5, Set.of(), 0, 0, true);
        });
        after(20, "world entered", () -> {
            check("player can enter the world", Worlds.name(a().level()).equals(id), Worlds.name(a().level()));
            a().teleportTo(server.overworld(), 0.5, 120, 0.5, Set.of(), 0, 0, true);
        });
        after(20, "world delete", () -> manager[0].deleteWorldAsync(id));
        after(40, "world deleted", () -> {
            check("world unloads on delete", Worlds.level(server, id) == null);
            var root = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
            try (var files = Files.walk(root)) {
                List<Path> left = files.filter(p -> p.toString().contains(id)).toList();
                check("world files removed", left.isEmpty(), left);
            }
            manager[0].loadWorldAsync(new WorldConfigBuilder().name(id + "s").schematic(schematic()).build());
        });
        after(40, "world schematic", () -> {
            ServerLevel level = Worlds.level(server, id + "s");
            BlockPos spawn = level.getRespawnData().pos();
            check("schematic pasted at spawn", level.getBlockState(spawn).is(Blocks.GOLD_BLOCK), level.getBlockState(spawn));
            manager[0].deleteWorldAsync(id + "s");
            // bukkit world names may have capitals
            manager[0].loadWorldAsync(new WorldConfigBuilder().name("Probe" + id).build())
                    .whenComplete((world, e) -> check("world name with capitals loads", e == null, e));
        });
        after(20, "world capitals", () -> {
            check("world with capitals is found by name", Worlds.level(server, "Probe" + id) != null);
            manager[0].deleteWorldAsync("Probe" + id);
        });
        after(20, "end", () -> {
        });
    }

}
