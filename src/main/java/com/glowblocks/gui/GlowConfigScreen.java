package com.glowblocks.gui;

import com.glowblocks.GlowConfig;
import com.glowblocks.ScreenSwitcher;
import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/** Réglages + grille de sélection des blocs (même principe que XtoXray). */
public class GlowConfigScreen extends Screen {
	private static final int SLOT = 22, GAP = 2, COLS = 12;

	private final Screen parent;
	private EditBox search;
	private Button toggleBtn, colorBtn;
	private final List<Block> all = new ArrayList<>();
	private List<Block> shown = new ArrayList<>();
	private int scroll = 0, gridX, gridY, gridRows;

	public GlowConfigScreen(Screen parent) {
		super(Component.translatable("glowblocks.title"));
		this.parent = parent;
		for (Block b : BuiltInRegistries.BLOCK) if (b.asItem() != Items.AIR) all.add(b);
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		toggleBtn = Button.builder(toggleText(), b -> {
			GlowConfig.enabled = !GlowConfig.enabled;
			b.setMessage(toggleText());
		}).bounds(cx - 154, 28, 150, 20).build();
		colorBtn = Button.builder(colorText(), b -> {
			GlowConfig.colorIndex = (GlowConfig.colorIndex + 1) % GlowConfig.COLORS.length;
			b.setMessage(colorText());
		}).bounds(cx + 4, 28, 150, 20).build();
		addRenderableWidget(toggleBtn);
		addRenderableWidget(colorBtn);

		addRenderableWidget(new RadiusSlider(cx - 154, 52, 308, 20));

		search = new EditBox(this.font, cx - 154, 76, 308, 18, Component.translatable("glowblocks.search"));
		search.setHint(Component.translatable("glowblocks.search"));
		search.setMaxLength(64);
		search.setResponder(s -> { scroll = 0; refilter(); });
		addRenderableWidget(search);

		addRenderableWidget(Button.builder(Component.translatable("glowblocks.reset"), b -> {
			GlowConfig.resetBlocks(); refilter();
		}).bounds(cx - 154, this.height - 26, 100, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("glowblocks.done"), b -> onClose())
				.bounds(cx + 54, this.height - 26, 100, 20).build());

		gridX = cx - (COLS * (SLOT + GAP)) / 2;
		gridY = 100;
		gridRows = Math.max(1, (this.height - 32 - gridY) / (SLOT + GAP));
		refilter();
	}

	private Component toggleText() {
		return Component.translatable("glowblocks.enabled",
				Component.translatable(GlowConfig.enabled ? "glowblocks.on" : "glowblocks.off"));
	}

	private Component colorText() {
		var c = GlowConfig.COLORS[GlowConfig.colorIndex];
		return Component.translatable("glowblocks.color", Component.literal(c.getName()).withStyle(c));
	}

	private void refilter() {
		String q = search == null ? "" : search.getValue().toLowerCase(Locale.ROOT).trim();
		shown = new ArrayList<>();
		for (Block b : all) {
			String id = BuiltInRegistries.BLOCK.getKey(b).getPath();
			if (q.isEmpty() || id.contains(q) || b.getName().getString().toLowerCase(Locale.ROOT).contains(q)) shown.add(b);
		}
		// Les blocs sélectionnés d'abord
		shown.sort(Comparator.comparing((Block b) -> !GlowConfig.blocks.contains(b)));
		scroll = Math.min(scroll, maxScroll());
	}

	private int maxScroll() { return Math.max(0, (int) Math.ceil(shown.size() / (double) COLS) - gridRows); }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractRenderState(g, mx, my, pt);
		String title = this.title.getString();
		g.text(this.font, title, this.width / 2 - this.font.width(title) / 2, 12, 0xFFFFFFFF);

		Block hovered = null;
		for (int row = 0; row < gridRows; row++) {
			for (int col = 0; col < COLS; col++) {
				int idx = (row + scroll) * COLS + col;
				if (idx >= shown.size()) break;
				Block b = shown.get(idx);
				int x = gridX + col * (SLOT + GAP), y = gridY + row * (SLOT + GAP);
				boolean sel = GlowConfig.blocks.contains(b);
				boolean hov = mx >= x && mx < x + SLOT && my >= y && my < y + SLOT;
				if (hov) hovered = b;
				g.fill(x, y, x + SLOT, y + SLOT, sel ? 0xFF2E7D32 : (hov ? 0xFF555555 : 0xFF2B2B2B));
				if (sel) { // bordure verte
					g.fill(x, y, x + SLOT, y + 1, 0xFF66FF66); g.fill(x, y + SLOT - 1, x + SLOT, y + SLOT, 0xFF66FF66);
					g.fill(x, y, x + 1, y + SLOT, 0xFF66FF66); g.fill(x + SLOT - 1, y, x + SLOT, y + SLOT, 0xFF66FF66);
				}
				g.item(new ItemStack(b.asItem()), x + 3, y + 3);
			}
		}
		if (hovered != null) {
			g.setTooltipForNextFrame(this.font, hovered.getName(), mx, my);
		}
		String count = GlowConfig.blocks.size() + " " + Component.translatable("glowblocks.selected").getString();
		g.text(this.font, count, gridX, this.height - 38, 0xFFAAAAAA);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) return true;
		double mx = event.x(), my = event.y();
		for (int row = 0; row < gridRows; row++) {
			for (int col = 0; col < COLS; col++) {
				int idx = (row + scroll) * COLS + col;
				if (idx >= shown.size()) return false;
				int x = gridX + col * (SLOT + GAP), y = gridY + row * (SLOT + GAP);
				if (mx >= x && mx < x + SLOT && my >= y && my < y + SLOT) {
					Block b = shown.get(idx);
					if (!GlowConfig.blocks.remove(b)) GlowConfig.blocks.add(b);
					return true; // l'ordre n'est re-trié qu'à la prochaine recherche : pas de saut de grille
				}
			}
		}
		return false;
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double sx, double sy) {
		scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(sy)));
		return true;
	}

	@Override
	public void onClose() {
		GlowConfig.save();
		ScreenSwitcher.open(parent);
	}

	private class RadiusSlider extends AbstractSliderButton {
		RadiusSlider(int x, int y, int w, int h) {
			super(x, y, w, h, Component.empty(),
					(GlowConfig.radius - GlowConfig.MIN_RADIUS) / (double) (GlowConfig.MAX_RADIUS - GlowConfig.MIN_RADIUS));
			updateMessage();
		}
		@Override protected void updateMessage() {
			setMessage(Component.translatable("glowblocks.radius", GlowConfig.radius));
		}
		@Override protected void applyValue() {
			GlowConfig.radius = GlowConfig.MIN_RADIUS + (int) Math.round(this.value * (GlowConfig.MAX_RADIUS - GlowConfig.MIN_RADIUS));
			updateMessage();
		}
	}
}
