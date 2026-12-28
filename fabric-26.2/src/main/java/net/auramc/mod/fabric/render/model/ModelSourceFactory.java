package net.auramc.mod.fabric.render.model;

import net.auramc.mod.menu.model.MenuModel;
import net.auramc.mod.menu.model.ModelItem;
import net.auramc.mod.menu.model.ModelKind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientMannequin;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemDisplayContext;

import java.util.function.Supplier;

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
        Minecraft minecraft = Minecraft.getInstance();
        Supplier<PlayerSkin> skin = skin(minecraft, model);
        ClientMannequin mannequin = new ClientMannequin(minecraft.level, minecraft.playerSkinRenderCache()) {
            @Override
            public PlayerSkin getSkin() {
                return skin.get();
            }
        };
        mannequin.setId(MANNEQUIN_ID);
        return new EntityModelSource(mannequin, EntityModelSource.VisiblePart.WHOLE_BODY);
    }

    private static Supplier<PlayerSkin> skin(Minecraft minecraft, MenuModel model) {
        ModelItem item = model.item();
        if (model.kind() == ModelKind.VIEWER || item.skin().isEmpty()) {
            return () -> minecraft.player.getSkin();
        }
        return minecraft.getSkinManager().createLookup(ItemStacks.skinProfile(item.skin()), false);
    }
}
