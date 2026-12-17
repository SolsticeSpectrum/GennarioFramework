package cz.gennario.gennarioframework.platform;

import java.util.List;

// an item stack of the underlying platform
public interface Item {

    String displayName();

    List<String> lore();

    int amount();

    Item withAmount(int amount);

    Item withTag(String key, String value);

    // swaps the material and sets custom model data, used for resource pack items
    Item withModel(String material, int modelData);

}
