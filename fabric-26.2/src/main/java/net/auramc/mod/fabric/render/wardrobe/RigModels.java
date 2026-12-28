package net.auramc.mod.fabric.render.wardrobe;

import net.auramc.mod.fabric.platform.ResourceState;
import net.auramc.mod.wardrobe.WearableRig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

record RigModels(int generation, List<@Nullable ItemStackRenderState> bones) {

    static RigModels of(WearableRig rig, int generation) {
        if (rig.renderable() instanceof RigModels models && models.generation == generation) {
            return models;
        }
        RigModels loaded = load(rig, generation);
        rig.setRenderable(loaded);
        return loaded;
    }

    private static RigModels load(WearableRig rig, int generation) {
        List<@Nullable ItemStackRenderState> bones = new ArrayList<>(rig.bones().size());
        for (WearableRig.Bone bone : rig.bones()) {
            bones.add(loadBone(rig.namespace(), rig.model() + "/" + bone.name()));
        }
        return new RigModels(generation, bones);
    }

    private static @Nullable ItemStackRenderState loadBone(String namespace, String path) {
        if (!ResourceState.exists(Identifier.fromNamespaceAndPath(namespace, "items/" + path + ".json"))) {
            return null;
        }
        ItemStack stack = new ItemStack(Items.PAPER);
        stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(namespace, path));
        Minecraft minecraft = Minecraft.getInstance();
        ItemStackRenderState state = new ItemStackRenderState();
        minecraft.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.NONE, minecraft.level, null, 0);
        return state;
    }
}
