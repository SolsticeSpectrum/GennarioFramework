package cz.gennario.gennarioframework.platform;

public interface ItemDisplayEntity extends DisplayEntity {

    enum Transform {
        HEAD, FIXED, GUI
    }

    void item(Item item);

    void updateItem(Viewer viewer, Item item);

    void transform(Transform transform);

    void scale(float x, float y, float z);

    float scaleX();

    void updateScale(Viewer viewer, float scale);

    void fixedBillboard();

    // rotation around the z axis, in radians
    void updateLeftRotation(Viewer viewer, float radians);

    void updateRightRotation(Viewer viewer, float radians);

}
