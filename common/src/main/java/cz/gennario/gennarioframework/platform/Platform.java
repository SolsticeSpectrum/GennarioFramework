package cz.gennario.gennarioframework.platform;

import dev.dejvokep.boostedyaml.block.implementation.Section;

import java.io.File;
import java.io.InputStream;
import java.util.Collection;
import java.util.function.UnaryOperator;
import java.util.logging.Logger;

// everything shared code needs from a server
public interface Platform {

    File dataFolder();

    InputStream resource(String path);

    Logger logger();

    String minecraftVersion();

    // players

    Collection<Viewer> players();

    Collection<Viewer> players(String world);

    Viewer player(String name);

    // world

    boolean isSolid(Pos pos);

    // entities

    ItemDisplayEntity itemDisplay(Pos pos);

    TextDisplayEntity textDisplay(Pos pos);

    ArmorStandEntity armorStand(Pos pos);

    InteractionEntity interaction(Pos pos, float width, float height, int viewDistance);

    // items

    Item item(Section section, Viewer viewer, UnaryOperator<String> replacer);

    default Item item(Section section) {
        return item(section, null, UnaryOperator.identity());
    }

    Item item(String material);

    // text and commands

    String colorize(Viewer viewer, String text);

    void console(String command);

    // scheduling, delays in ticks

    void run(Runnable runnable);

    void runFor(Viewer viewer, Runnable runnable);

    Task repeat(Runnable runnable, long delay, long period);

    // for per tick animation, may run off the main thread
    Task repeatAsync(Runnable runnable, long delay, long period);

}
