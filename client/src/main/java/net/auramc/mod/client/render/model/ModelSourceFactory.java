package net.auramc.mod.client.render.model;

import net.auramc.mod.client.adapter.Mannequins;
import net.auramc.mod.menu.model.MenuModel;
import net.auramc.mod.menu.model.ModelKind;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemDisplayContext;

final class ModelSourceFactory {

    private static final int ARMOR_STAND_ID = -7001;
    private static final int MANNEQUIN_ID = -7002;
    private static final String DEFAULT_ARMOR_SLOT = "chest";

    private ModelSourceFactory() {
    }

    static ModelSource create(MenuModel model) {
        return switch (model.kind()) {
            case GUI_ITEM -> new ItemModelSource(ItemStacks.create(model.item()), ItemDisplayContext.GUI);
            case PLAIN_ITEM, BACKGROUND_ITEM ->
                    new ItemModelSource(ItemStacks.create(model.item()), ItemDisplayContext.NONE);
            case ARMOR -> createArmor(model);
            case PLAYER, VIEWER -> createMannequin(model);
        };
    }

    private static ModelSource createArmor(MenuModel model) {
        EquipmentSlot slot = EquipmentSlot.byName(model.slot().isEmpty() ? DEFAULT_ARMOR_SLOT : model.slot());
        ArmorStand stand = new ArmorStand(Minecraft.getInstance().level, 0, 0, 0);
        stand.setId(ARMOR_STAND_ID);
        stand.setInvisible(true);
        stand.setItemSlot(slot, ItemStacks.createWorn(model.item(), slot));
        return new EntityModelSource(stand, EntityModelSource.VisiblePart.ofArmorSlot(model.slot()));
    }

    private static ModelSource createMannequin(MenuModel model) {
        String skin = model.item().skin();
        LivingEntity mannequin = model.kind() == ModelKind.VIEWER || skin.isEmpty()
                ? Mannequins.ofViewer()
                : Mannequins.ofSkin(skin);
        mannequin.setId(MANNEQUIN_ID);
        return new EntityModelSource(mannequin, EntityModelSource.VisiblePart.WHOLE_BODY);
    }
}
