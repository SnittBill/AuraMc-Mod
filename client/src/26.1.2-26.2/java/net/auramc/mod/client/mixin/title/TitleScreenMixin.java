package net.auramc.mod.client.mixin.title;

import net.auramc.mod.client.adapter.GuiCanvas;
import net.auramc.mod.client.adapter.KeyPress;
import net.auramc.mod.client.adapter.TypedCharacter;
import net.auramc.mod.client.title.TitleMenuController;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TitleScreen.class)
abstract class TitleScreenMixin extends Screen {

    @Unique
    private TitleMenuController auramc$controller;

    private TitleScreenMixin(Component title) {
        super(title);
    }

    @Unique
    private TitleMenuController auramc$controller() {
        if (auramc$controller == null) {
            auramc$controller = new TitleMenuController(this);
        }
        return auramc$controller;
    }

    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void auramc$skipVanillaButtons(CallbackInfo callback) {
        callback.cancel();
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void auramc$draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick,
                             CallbackInfo callback) {
        auramc$controller().draw(new GuiCanvas(graphics));
        callback.cancel();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void auramc$click(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> callback) {
        auramc$controller().click(event.button());
        callback.setReturnValue(true);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void auramc$tick(CallbackInfo callback) {
        auramc$controller().tick();
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void auramc$close(CallbackInfo callback) {
        if (auramc$controller != null) {
            auramc$controller.close();
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return auramc$controller().pressKey(new KeyPress(event)) || super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return auramc$controller().typeCharacter(new TypedCharacter(event));
    }
}
