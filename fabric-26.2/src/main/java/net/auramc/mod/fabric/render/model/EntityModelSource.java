package net.auramc.mod.fabric.render.model;

import com.mojang.math.Axis;
import net.auramc.mod.menu.model.MenuModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

record EntityModelSource(LivingEntity entity, VisiblePart part) implements ModelSource {

    @Override
    public Optional<RenderedModel> extract(MenuModel model, float angle) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        EntityRenderState state = dispatcher.extractEntity(entity, 1);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        state.lightCoords = RenderedModel.FULL_BRIGHT;
        state.nameTag = null;
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = 180;
            living.yRot = 0;
            living.xRot = 0;
        }
        float scale = model.size() / part.height();
        return Optional.of((poses, collector) -> {
            poses.translate(0, -part.centerY() * scale, 0);
            poses.mulPose(Axis.YP.rotationDegrees(180 + angle));
            poses.scale(scale, scale, scale);
            dispatcher.submit(state, new CameraRenderState(), 0, 0, 0, poses, collector);
        });
    }

    enum VisiblePart {

        HEAD(1.76f, 0.64f),
        CHEST(1.12f, 0.92f),
        LEGS(0.56f, 0.95f),
        FEET(0.22f, 0.5f),
        WHOLE_BODY(0.9375f, 1.875f);

        private final float centerY;
        private final float height;

        VisiblePart(float centerY, float height) {
            this.centerY = centerY;
            this.height = height;
        }

        static VisiblePart ofArmorSlot(String slot) {
            return switch (slot) {
                case "head" -> HEAD;
                case "legs" -> LEGS;
                case "feet" -> FEET;
                default -> CHEST;
            };
        }

        float centerY() {
            return centerY;
        }

        float height() {
            return height;
        }
    }
}
