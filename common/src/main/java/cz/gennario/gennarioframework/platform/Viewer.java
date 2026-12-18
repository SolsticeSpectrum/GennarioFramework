package cz.gennario.gennarioframework.platform;

import java.util.UUID;

// an online player. implementations must be equal by uuid
public interface Viewer {

    UUID id();

    String name();

    boolean isOnline();

    boolean isSneaking();

    Pos pos();

    Pos eyePos();

    void sendMessage(String message);

    // message that shows the item tooltip on hover
    void sendItemHover(String message, Item item);

    void playSound(Pos at, String sound, float volume, float pitch);

    void setVelocity(double x, double y, double z);

    void performCommand(String command);

    int heldAmount();

    String heldTag(String key);

    void takeHeld(int amount);

    void give(Item item);

}
