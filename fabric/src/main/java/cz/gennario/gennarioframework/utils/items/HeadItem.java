package cz.gennario.gennarioframework.utils.items;

import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import cz.gennario.gennarioframework.utils.HeadTextures;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import org.json.JSONObject;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

public class HeadItem {

    private static final String TEXTURES = "http://textures.minecraft.net/texture/";

    public enum HeadType {
        PLAYER_HEAD,
        BASE64
    }

    public static ItemStack convert(HeadType type, String value) {
        String texture = getPlayerHeadTexture(value);
        return getSkullByTexture(type == HeadType.PLAYER_HEAD ? texture : value);
    }

    public static ItemStack getSkullByTexture(String base64) {
        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        if (base64 == null || base64.isEmpty() || base64.equals("none")) return head;
        try {
            JSONObject json = new JSONObject(new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8));
            skin(head, json.getJSONObject("textures").getJSONObject("SKIN").getString("url"));
        } catch (Exception e) {
            try {
                skin(head, TEXTURES + base64);
            } catch (Exception ex) {
                System.out.println("§c§lFailed to set skull texture!");
            }
        }
        return head;
    }

    public static ItemStack getSkullByUrl(String value) {
        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        if (value == null || value.isEmpty() || value.equals("none")) return head;
        try {
            skin(head, TEXTURES + value);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return head;
    }

    public static String getPlayerHeadTexture(String username) {
        return HeadTextures.ofPlayer(username);
    }

    private static void skin(ItemStack head, String url) throws Exception {
        URI.create(url).toURL(); // rejects what bukkit's URL based profile would reject
        String json = "{\"textures\":{\"SKIN\":{\"url\":\"" + url + "\"}}}";
        String value = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        PropertyMap properties = new PropertyMap(ImmutableMultimap.of("textures", new Property("textures", value)));
        GameProfile profile = new GameProfile(UUID.randomUUID(), "", properties);
        head.set(DataComponents.PROFILE, ResolvableProfile.createResolved(profile));
    }

}
