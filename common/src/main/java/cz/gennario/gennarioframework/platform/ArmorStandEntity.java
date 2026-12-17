package cz.gennario.gennarioframework.platform;

// invisible armor stand with arms and no baseplate, holds an item as a big rotatable model
public interface ArmorStandEntity extends DisplayEntity {

    void handItem(Item item);

    // angles in radians
    void rightArm(double x, double y, double z);

    double rightArmZ();

    // sends the stored pose
    void updateRightArm(Viewer viewer);

    // sends a pose to one viewer without storing it
    void updateRightArm(Viewer viewer, double x, double y, double z);

}
