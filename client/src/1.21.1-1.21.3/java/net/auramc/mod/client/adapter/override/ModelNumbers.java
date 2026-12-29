package net.auramc.mod.client.adapter.override;

import net.auramc.mod.AuraMc;
import net.auramc.mod.client.adapter.GameResources;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class ModelNumbers {

    private static final ModelNumbers INSTANCE = new ModelNumbers();

    private @Nullable Map<String, NumberedModel> models;

    private ModelNumbers() {
    }

    public static ModelNumbers get() {
        return INSTANCE;
    }

    public Optional<ItemStack> find(String namespace, String path) {
        if (models == null) {
            models = read();
        }
        NumberedModel model = models.getOrDefault(namespace + ":" + path, models.get(namespace + ":item/" + path));
        return Optional.ofNullable(model).map(NumberedModel::createStack);
    }

    public void clear() {
        models = null;
    }

    private static Map<String, NumberedModel> read() {
        Map<String, NumberedModel> models = new HashMap<>();
        BuiltInRegistries.ITEM.entrySet().forEach(entry -> {
            String file = entry.getKey().location()
                    .withPath(name -> ItemModelFile.DIRECTORY + "/" + name + ItemModelFile.EXTENSION).toString();
            GameResources.find(file)
                    .filter(resource -> !resource.sourcePackId().equals(BuiltInPackSource.VANILLA_ID))
                    .ifPresent(resource -> read(entry.getValue(), resource, models));
        });
        return models;
    }

    private static void read(Item item, Resource resource, Map<String, NumberedModel> models) {
        try {
            for (ModelOverride override : ItemModelFile.read(resource::open).overrides()) {
                if (override.isNumbered()) {
                    models.put(override.model(), new NumberedModel(item, override.number()));
                }
            }
        } catch (IOException | RuntimeException e) {
            AuraMc.LOGGER.warn("Item model of {} is not readable", item, e);
        }
    }

    private record NumberedModel(Item item, int number) {

        private ItemStack createStack() {
            ItemStack stack = new ItemStack(item);
            stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(number));
            return stack;
        }
    }
}
