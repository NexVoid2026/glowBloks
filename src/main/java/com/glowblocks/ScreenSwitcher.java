package com.glowblocks;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** setScreen a changé d'emplacement selon les versions : on le cherche par réflexion (comme XtoXray). */
public final class ScreenSwitcher {
	private ScreenSwitcher() {}

	public static void open(Screen screen) {
		Minecraft mc = Minecraft.getInstance();
		java.util.List<Object> targets = new java.util.ArrayList<>();
		targets.add(mc);
		for (Field f : mc.getClass().getDeclaredFields()) {
			if (f.getType().getSimpleName().equals("Gui")) {
				try { f.setAccessible(true); targets.add(f.get(mc)); } catch (ReflectiveOperationException ignored) {}
			}
		}
		for (Object t : targets) {
			if (t == null) continue;
			for (Method m : t.getClass().getMethods()) {
				if (m.getName().equals("setScreen") && m.getParameterCount() == 1
						&& m.getParameterTypes()[0].isAssignableFrom(Screen.class)) {
					try { m.invoke(t, screen); return; } catch (ReflectiveOperationException e) { GlowBlocks.LOGGER.error("setScreen failed", e); }
				}
			}
		}
		GlowBlocks.LOGGER.error("No setScreen(Screen) found");
	}
}
