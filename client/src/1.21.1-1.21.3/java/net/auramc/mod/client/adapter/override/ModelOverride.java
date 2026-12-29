package net.auramc.mod.client.adapter.override;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

record ModelOverride(JsonObject predicate, String model) {

    private static final String PREDICATE = "predicate";
    private static final String MODEL = "model";
    private static final String NUMBER = "custom_model_data";

    static ModelOverride read(JsonElement json) {
        JsonObject override = json.getAsJsonObject();
        return new ModelOverride(override.getAsJsonObject(PREDICATE), override.get(MODEL).getAsString());
    }

    JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.add(PREDICATE, predicate);
        json.addProperty(MODEL, model);
        return json;
    }

    boolean isNumbered() {
        return predicate.has(NUMBER);
    }

    int number() {
        return isNumbered() ? predicate.get(NUMBER).getAsInt() : 0;
    }
}
