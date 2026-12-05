package com.glowblocks.mixin;

import com.glowblocks.ScreenSwitcher;
import com.glowblocks.gui.GlowConfigScreen;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ajoute le bouton « Blocs lumineux » juste sous le bouton Déconnexion. */
@Mixin(PauseScreen.class)
public abstract class MixinPauseScreen extends Screen {
	protected MixinPauseScreen(Component title) { super(title); }

	@Inject(method = "createPauseMenu", at = @At("TAIL"), require = 1)
	private void glowblocks$addButton(CallbackInfo ci) {
		AbstractWidget lowest = null;
		for (GuiEventListener child : this.children()) {
			if (child instanceof AbstractWidget w && (lowest == null || w.getBottom() > lowest.getBottom())) {
				lowest = w;
			}
		}
		Screen self = this;
		Button b = Button.builder(Component.translatable("glowblocks.button"),
				btn -> ScreenSwitcher.open(new GlowConfigScreen(self))).width(204).build();
		b.setX(this.width / 2 - 102);
		b.setY(lowest != null ? lowest.getBottom() + 4 : this.height / 4 + 150);
		this.addRenderableWidget(b);
	}
}
