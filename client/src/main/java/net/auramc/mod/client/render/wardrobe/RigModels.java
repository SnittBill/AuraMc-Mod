package net.auramc.mod.client.render.wardrobe;

import net.auramc.mod.client.adapter.ItemDefinitions;
import net.auramc.mod.client.adapter.ItemModel;
import net.auramc.mod.wardrobe.WearableRig;
import net.minecraft.world.item.ItemDisplayContext;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

record RigModels(int generation, List<@Nullable ItemModel> bones) {

    static RigModels of(WearableRig rig, int generation) {
        if (rig.renderable() instanceof RigModels models && models.generation == generation) {
            return models;
        }
        RigModels loaded = load(rig, generation);
        rig.setRenderable(loaded);
        return loaded;
    }

    private static RigModels load(WearableRig rig, int generation) {
        List<@Nullable ItemModel> bones = new ArrayList<>(rig.bones().size());
        for (WearableRig.Bone bone : rig.bones()) {
            bones.add(loadBone(rig.namespace(), rig.model() + "/" + bone.name()));
        }
        return new RigModels(generation, bones);
    }

    private static @Nullable ItemModel loadBone(String namespace, String path) {
        return ItemDefinitions.find(namespace, path)
                .map(stack -> ItemModel.of(stack, ItemDisplayContext.NONE, null))
                .orElse(null);
    }
}
