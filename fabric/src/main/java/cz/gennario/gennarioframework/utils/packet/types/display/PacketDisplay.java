package cz.gennario.gennarioframework.utils.packet.types.display;

import cz.gennario.gennarioframework.platform.fabric.Worlds;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;
import cz.gennario.gennarioframework.utils.packet.PacketUtils;
import cz.gennario.gennarioframework.utils.packet.entity.PacketEntity;
import lombok.Getter;
import cz.gennario.gennarioframework.platform.Pos;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.server.level.ServerPlayer;
import org.joml.Quaternionf;

import java.util.List;

@Getter
public abstract class PacketDisplay extends PacketEntity {

    private int interpolationDelay, transformationInterpolationDelay, positionInterpolationDelay, brightness;
    private org.joml.Vector3f translation, scale;
    private Quaternionf rotationLeft, rotationRight;
    private float viewRange, shadowRadius, shadowStrength, width, height;
    private Display.BillboardConstraints billboard;
    private int glowColorOverride = -1; // -1 = no override (default)

    public PacketDisplay() {
        super();
    }

    protected List<SynchedEntityData.DataValue<?>> getDisplay(ServerPlayer player, EntityType<?> entityType) {
        sendSpawn(player, entityType);
        return updateDisplay(player);
    }

    protected List<SynchedEntityData.DataValue<?>> updateDisplay(ServerPlayer player) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        super.updateEntity(player, metadata);

        int o = versionOverwrite(player);

        if (interpolationDelay != 0) PacketUtils.addMetadata(metadata, 8+o, EntityDataSerializers.INT, interpolationDelay);
        if (transformationInterpolationDelay != 0) PacketUtils.addMetadata(metadata, 9+o, EntityDataSerializers.INT, transformationInterpolationDelay);
        if (positionInterpolationDelay != 0) PacketUtils.addMetadata(metadata, 10+o, EntityDataSerializers.INT, positionInterpolationDelay);

        if (translation != null) PacketUtils.addMetadata(metadata, 11+o, EntityDataSerializers.VECTOR3, toVec(translation));
        if (scale != null) PacketUtils.addMetadata(metadata, 12+o, EntityDataSerializers.VECTOR3, toVec(scale));

        if (rotationLeft != null) PacketUtils.addMetadata(metadata, 13+o, EntityDataSerializers.QUATERNION, toQuat(rotationLeft));
        if (rotationRight != null) PacketUtils.addMetadata(metadata, 14+o, EntityDataSerializers.QUATERNION, toQuat(rotationRight));

        if (billboard != null) PacketUtils.addMetadata(metadata, 15+o, EntityDataSerializers.BYTE, (byte) billboard.ordinal());
        if (brightness != 0) PacketUtils.addMetadata(metadata, 16+o, EntityDataSerializers.INT, brightness);
        if (viewRange != 0) PacketUtils.addMetadata(metadata, 17+o, EntityDataSerializers.FLOAT, viewRange);
        if (shadowRadius != 0) PacketUtils.addMetadata(metadata, 18+o, EntityDataSerializers.FLOAT, shadowRadius);
        if (shadowStrength != 0) PacketUtils.addMetadata(metadata, 19+o, EntityDataSerializers.FLOAT, shadowStrength);
        if (width != 0) PacketUtils.addMetadata(metadata, 20+o, EntityDataSerializers.FLOAT, width);
        if (height != 0) PacketUtils.addMetadata(metadata, 21+o, EntityDataSerializers.FLOAT, height);
        if (glowColorOverride != -1) PacketUtils.addMetadata(metadata, 22+o, EntityDataSerializers.INT, glowColorOverride);

        return metadata;
    }

    protected Display.BillboardConstraints getPacketBillboard(byte b) {
        if (b == 1) return Display.BillboardConstraints.VERTICAL;
        if (b == 2) return Display.BillboardConstraints.HORIZONTAL;
        if (b == 3) return Display.BillboardConstraints.CENTER;
        return Display.BillboardConstraints.FIXED;
    }

    @Override
    public void delete(ServerPlayer player) {
        PacketUtils.sendDestroyPacket(player, getEntityId());
    }

    @Override
    public void teleport(ServerPlayer player, Pos location) {
        PacketUtils.sendTeleportPacket(player, getEntityId(), location);
        setLocation(location);
    }

    public void teleportWithoutOverwrite(ServerPlayer player, Pos location) {
        PacketUtils.sendTeleportPacket(player, getEntityId(), location);
    }

    public void moveHere(ServerPlayer player) {
        moveLocation(player, new Pos(Worlds.name(player.level()), player.getX(), player.getY(), player.getZ(),
                player.getYRot(), player.getXRot()));
    }

    public void moveLocation(ServerPlayer player, Pos location) {
        setLocation(location);
        PacketUtils.sendTeleportPacket(player, getEntityId(), location);
    }

    public PacketDisplay updateInterpolationDelay(ServerPlayer player) {
        return updateInterpolationDelay(player, interpolationDelay);
    }

    public PacketDisplay updateInterpolationDelay(ServerPlayer player, int interpolationDelay) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (interpolationDelay != 0) PacketUtils.addMetadata(metadata, 8+versionOverwrite(player), EntityDataSerializers.INT, interpolationDelay);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketDisplay updateTransformationInterpolationDelay(ServerPlayer player) {
        return updateTransformationInterpolationDelay(player, transformationInterpolationDelay);
    }

    public PacketDisplay updateTransformationInterpolationDelay(ServerPlayer player, int transformationInterpolationDelay) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (transformationInterpolationDelay != 0) PacketUtils.addMetadata(metadata, 9+versionOverwrite(player), EntityDataSerializers.INT, transformationInterpolationDelay);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketDisplay updatePositionInterpolationDelay(ServerPlayer player) {
        return updatePositionInterpolationDelay(player, positionInterpolationDelay);
    }

    public PacketDisplay updatePositionInterpolationDelay(ServerPlayer player, int positionInterpolationDelay) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (positionInterpolationDelay != 0) PacketUtils.addMetadata(metadata, 10+versionOverwrite(player), EntityDataSerializers.INT, positionInterpolationDelay);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketDisplay updateTranslation(ServerPlayer player) {
        return updateTranslation(player, translation);
    }

    public PacketDisplay updateTranslation(ServerPlayer player, org.joml.Vector3f translation) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (translation != null) PacketUtils.addMetadata(metadata, 11+versionOverwrite(player), EntityDataSerializers.VECTOR3, toVec(translation));
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketDisplay updateScale(ServerPlayer player) {
        return updateScale(player, scale);
    }

    public PacketDisplay updateScale(ServerPlayer player, double scale) {
        return updateScale(player, new org.joml.Vector3f((float) scale));
    }

    public PacketDisplay updateScale(ServerPlayer player, org.joml.Vector3f scale) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (scale != null) PacketUtils.addMetadata(metadata, 12+versionOverwrite(player), EntityDataSerializers.VECTOR3, toVec(scale));
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketDisplay updateRotationLeft(ServerPlayer player) {
        return updateRotationLeft(player, rotationLeft);
    }

    public PacketDisplay updateRotationLeft(ServerPlayer player, Quaternionf rotationLeft) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (rotationLeft != null) PacketUtils.addMetadata(metadata, 13+versionOverwrite(player), EntityDataSerializers.QUATERNION, toQuat(rotationLeft));
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketDisplay updateRotationRight(ServerPlayer player) {
        return updateRotationRight(player, rotationRight);
    }

    public PacketDisplay updateRotationRight(ServerPlayer player, Quaternionf rotationRight) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (rotationRight != null) PacketUtils.addMetadata(metadata, 14+versionOverwrite(player), EntityDataSerializers.QUATERNION, toQuat(rotationRight));
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketDisplay updateBillboard(ServerPlayer player) {
        return updateBillboard(player, billboard);
    }

    public PacketDisplay updateBillboard(ServerPlayer player, Display.BillboardConstraints billboard) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (billboard != null) PacketUtils.addMetadata(metadata, 15+versionOverwrite(player), EntityDataSerializers.BYTE, (byte) billboard.ordinal());
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketDisplay updateBrightness(ServerPlayer player) {
        return updateBrightness(player, brightness);
    }

    public PacketDisplay updateBrightness(ServerPlayer player, int brightness) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (brightness != 0) PacketUtils.addMetadata(metadata, 16+versionOverwrite(player), EntityDataSerializers.INT, brightness);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketDisplay updateViewRange(ServerPlayer player) {
        return updateViewRange(player, viewRange);
    }

    public PacketDisplay updateViewRange(ServerPlayer player, float viewRange) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (viewRange != 0) PacketUtils.addMetadata(metadata, 17+versionOverwrite(player), EntityDataSerializers.FLOAT, viewRange);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketDisplay updateShadowRadius(ServerPlayer player) {
        return updateShadowRadius(player, shadowRadius);
    }

    public PacketDisplay updateShadowRadius(ServerPlayer player, float shadowRadius) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (shadowRadius != 0) PacketUtils.addMetadata(metadata, 18+versionOverwrite(player), EntityDataSerializers.FLOAT, shadowRadius);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public void updateShadowStrength(ServerPlayer player) {
        updateShadowStrength(player, shadowStrength);
    }

    public PacketDisplay updateShadowStrength(ServerPlayer player, float shadowStrength) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (shadowStrength != 0) PacketUtils.addMetadata(metadata, 19+versionOverwrite(player), EntityDataSerializers.FLOAT, shadowStrength);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketDisplay updateWidth(ServerPlayer player) {
        return updateWidth(player, width);
    }

    public PacketDisplay updateWidth(ServerPlayer player, float width) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (width != 0) PacketUtils.addMetadata(metadata, 20+versionOverwrite(player), EntityDataSerializers.FLOAT, width);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketDisplay updateHeight(ServerPlayer player) {
        return updateHeight(player, height);
    }

    public PacketDisplay updateHeight(ServerPlayer player, float height) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        if (height != 0) PacketUtils.addMetadata(metadata, 21+versionOverwrite(player), EntityDataSerializers.FLOAT, height);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    public PacketDisplay updateGlowColorOverride(ServerPlayer player) {
        return updateGlowColorOverride(player, glowColorOverride);
    }

    /** Sets the glow outline color. Pass -1 to remove the override (default team color). */
    public PacketDisplay updateGlowColorOverride(ServerPlayer player, int argbColor) {
        this.glowColorOverride = argbColor;
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        PacketUtils.addMetadata(metadata, 22+versionOverwrite(player), EntityDataSerializers.INT, argbColor);
        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    /** Sets the glow outline color using separate RGB components (fully opaque). */
    public PacketDisplay updateGlowColorOverride(ServerPlayer player, int red, int green, int blue) {
        return updateGlowColorOverride(player, (0xFF << 24) | ((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF));
    }

    /** Removes the glow color override (reverts to team color). */
    public PacketDisplay removeGlowColorOverride(ServerPlayer player) {
        return updateGlowColorOverride(player, -1);
    }

    public PacketDisplay updateTransform(ServerPlayer player, com.mojang.math.Transformation transform) {
        return updateTransform(player, new org.joml.Vector3f(transform.translation()), new Quaternionf(transform.leftRotation()), new org.joml.Vector3f(transform.scale()), new Quaternionf(transform.rightRotation()));
    }

    public PacketDisplay updateTransform(ServerPlayer player, org.joml.Vector3f translation, Quaternionf rotationLeft, org.joml.Vector3f scale, Quaternionf rotationRight) {
        List<SynchedEntityData.DataValue<?>> metadata = PacketUtils.createMetadata();
        int o = versionOverwrite(player);

        // Always send start_interpolation=0 (field 8) so the Minecraft client
        // immediately commits the new transformation each tick.  Without this,
        // after a despawn/re-spawn cycle the client can lose its interpolation
        // state and never apply subsequent transformation updates.
        PacketUtils.addMetadata(metadata, 8+o, EntityDataSerializers.INT, 0);

        if (translation != null) PacketUtils.addMetadata(metadata, 11+o, EntityDataSerializers.VECTOR3, toVec(translation));
        if (scale != null) PacketUtils.addMetadata(metadata, 12+o, EntityDataSerializers.VECTOR3, toVec(scale));
        if (rotationLeft != null) PacketUtils.addMetadata(metadata, 13+o, EntityDataSerializers.QUATERNION, toQuat(rotationLeft));
        if (rotationRight != null) PacketUtils.addMetadata(metadata, 14+o, EntityDataSerializers.QUATERNION, toQuat(rotationRight));

        PacketUtils.sendMetadataPacket(player, getEntityId(), metadata);
        return this;
    }

    // ── Setters ───────────────────────────────────────────────────────────────

    public PacketDisplay setInterpolationDelay(int interpolationDelay) {
        this.interpolationDelay = interpolationDelay;
        return this;
    }

    public PacketDisplay setTransformationInterpolationDelay(int transformationInterpolationDelay) {
        this.transformationInterpolationDelay = transformationInterpolationDelay;
        return this;
    }

    public PacketDisplay setPositionInterpolationDelay(int positionInterpolationDelay) {
        this.positionInterpolationDelay = positionInterpolationDelay;
        return this;
    }

    public PacketDisplay setBrightness(int brightness) {
        this.brightness = brightness;
        return this;
    }

    public PacketDisplay setTranslation(org.joml.Vector3f translation) {
        this.translation = translation;
        return this;
    }

    public PacketDisplay setScale(org.joml.Vector3f vector) {
        this.scale = vector;
        return this;
    }

    public PacketDisplay setScale(double scale) {
        return setScale(new org.joml.Vector3f((float) scale));
    }

    public PacketDisplay setRotationLeft(Quaternionf rotationLeft) {
        this.rotationLeft = rotationLeft;
        return this;
    }

    public PacketDisplay setRotationRight(Quaternionf rotationRight) {
        this.rotationRight = rotationRight;
        return this;
    }

    public PacketDisplay setViewRange(float viewRange) {
        this.viewRange = viewRange;
        return this;
    }

    public PacketDisplay setShadowRadius(float shadowRadius) {
        this.shadowRadius = shadowRadius;
        return this;
    }

    public PacketDisplay setShadowStrength(float shadowStrength) {
        this.shadowStrength = shadowStrength;
        return this;
    }

    public PacketDisplay setWidth(float width) {
        this.width = width;
        return this;
    }

    public PacketDisplay setHeight(float height) {
        this.height = height;
        return this;
    }

    public PacketDisplay setBillboard(Display.BillboardConstraints billboard) {
        this.billboard = billboard;
        return this;
    }

    public PacketDisplay setBillboard(byte b) {
        this.billboard = getPacketBillboard(b);
        return this;
    }

    /** Sets glow color override (-1 = no override). Applied on next spawn()/update(). */
    public PacketDisplay setGlowColorOverride(int argbColor) {
        this.glowColorOverride = argbColor;
        return this;
    }

    /** Sets glow color override using separate RGB components (fully opaque). */
    public PacketDisplay setGlowColorOverride(int red, int green, int blue) {
        return setGlowColorOverride((0xFF << 24) | ((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF));
    }

    public int versionOverwrite() {
        return PacketUtils.getDisplayMetadataOffset();
    }

    protected int versionOverwrite(ServerPlayer player) {
        return PacketUtils.getDisplayMetadataOffset(player);
    }

    // ── Conversion helpers ────────────────────────────────────────────────────

    protected static Vector3fc toVec(org.joml.Vector3f v) {
        return new org.joml.Vector3f(v);
    }

    protected static Quaternionfc toQuat(Quaternionf q) {
        return new Quaternionf(q);
    }

}
