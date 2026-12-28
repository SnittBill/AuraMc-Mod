package net.auramc.mod.fabric.platform;

import net.auramc.mod.draw.Texture;
import net.auramc.mod.fabric.render.BorrowedTexture;
import net.auramc.mod.platform.WorldView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.UUID;

final class ClientWorldView implements WorldView {

    @Override
    public Optional<Position> entity(int entityId) {
        Minecraft minecraft = Minecraft.getInstance();
        Entity entity = minecraft.level == null ? null : minecraft.level.getEntity(entityId);
        if (entity == null) {
            return Optional.empty();
        }
        Vec3 position = entity.getPosition(partialTick(minecraft, entity));
        return Optional.of(new Position(position.x, position.z, 0));
    }

    @Override
    public Optional<Position> self() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return Optional.empty();
        }
        float partialTick = partialTick(minecraft, player);
        Vec3 position = player.getPosition(partialTick);
        return Optional.of(new Position(position.x, position.z, player.getViewYRot(partialTick)));
    }

    private static float partialTick(Minecraft minecraft, Entity entity) {
        boolean frozen = minecraft.level.tickRateManager().isEntityFrozen(entity);
        return minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(!frozen);
    }

    @Override
    public Optional<Texture> skin(UUID playerId) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener listener = minecraft.getConnection();
        PlayerInfo player = listener == null ? null : listener.getPlayerInfo(playerId);
        return Optional.ofNullable(player).map(info -> new BorrowedTexture(
                minecraft.getTextureManager().getTexture(info.getSkin().body().texturePath())));
    }
}
