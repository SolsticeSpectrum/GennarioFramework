package cz.gennario.gennarioframework.platform;

// client side only entity
public interface DisplayEntity {

    void spawn(Viewer viewer);

    void remove(Viewer viewer);

    Pos pos();

    void pos(Pos pos);

    // moves for one viewer and remembers the position
    default void teleport(Viewer viewer, Pos pos) {
        pos(pos);
        move(viewer, pos);
    }

    // moves for one viewer only, the stored position stays
    void move(Viewer viewer, Pos pos);

}
