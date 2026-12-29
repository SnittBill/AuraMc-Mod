package net.auramc.mod.client.render.model;

import com.mojang.math.Axis;
import net.auramc.mod.client.adapter.EntitySnapshot;
import net.auramc.mod.menu.model.MenuModel;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

record EntityModelSource(LivingEntity entity, VisiblePart part) implements ModelSource {

    @Override
    public Optional<RenderedModel> extract(MenuModel model, float angle) {
        EntitySnapshot snapshot = EntitySnapshot.of(entity);
        float scale = model.size() / part.height();
        return Optional.of((poses, output) -> {
            poses.translate(0, -part.centerY() * scale, 0);
            poses.mulPose(Axis.YP.rotationDegrees(180 + angle));
            poses.scale(scale, scale, scale);
            snapshot.submit(poses, output);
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
