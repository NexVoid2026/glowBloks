package com.glowblocks;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/** Cherche les blocs choisis autour du joueur et leur attache une entité fantôme « glowing ». */
public final class GlowScanner {
	private static final Map<BlockPos, GhostShulker> active = new HashMap<>();
	private static final int BASE_ID = 1_900_000_000;
	private static int nextId = BASE_ID, tick = 0, lastColor = -1;
	private static ClientLevel lastLevel;

	private GlowScanner() {}

	public static void forget() { active.clear(); lastLevel = null; nextId = BASE_ID; }

	private static void clearAll(ClientLevel level) {
		for (GhostShulker e : active.values()) level.removeEntity(e.getId(), Entity.RemovalReason.DISCARDED);
		active.clear();
	}

	public static void tick(Minecraft mc) {
		ClientLevel level = mc.level;
		if (level == null || mc.player == null) { forget(); return; }
		if (level != lastLevel) { active.clear(); lastLevel = level; }
		if (!GlowConfig.enabled) { if (!active.isEmpty()) clearAll(level); return; }
		if (++tick % 20 != 0) return;

		// Rescan complet si la couleur a changé
		if (lastColor != GlowConfig.colorIndex) { clearAll(level); lastColor = GlowConfig.colorIndex; }

		BlockPos center = mc.player.blockPosition();
		int r = GlowConfig.radius;
		List<BlockPos> found = new ArrayList<>();

		int minCx = (center.getX() - r) >> 4, maxCx = (center.getX() + r) >> 4;
		int minCz = (center.getZ() - r) >> 4, maxCz = (center.getZ() + r) >> 4;
		for (int cx = minCx; cx <= maxCx; cx++) {
			for (int cz = minCz; cz <= maxCz; cz++) {
				if (!level.hasChunk(cx, cz)) continue;
				LevelChunk chunk = level.getChunk(cx, cz);
				LevelChunkSection[] sections = chunk.getSections();
				for (int i = 0; i < sections.length; i++) {
					LevelChunkSection s = sections[i];
					if (s.hasOnlyAir() || !s.maybeHas(st -> GlowConfig.blocks.contains(st.getBlock()))) continue;
					int baseY = (chunk.getMinSectionY() + i) << 4;
					for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) {
						BlockState st = s.getBlockState(x, y, z);
						if (!GlowConfig.blocks.contains(st.getBlock())) continue;
						BlockPos pos = new BlockPos((cx << 4) + x, baseY + y, (cz << 4) + z);
						if (pos.distSqr(center) <= (double) r * r) found.add(pos);
					}
				}
			}
		}
		found.sort(Comparator.comparingDouble(p -> p.distSqr(center)));
		if (found.size() > GlowConfig.MAX_ENTITIES) found = found.subList(0, GlowConfig.MAX_ENTITIES);
		Set<BlockPos> wanted = new HashSet<>(found);

		// Retirer ce qui n'est plus voulu
		Iterator<Map.Entry<BlockPos, GhostShulker>> it = active.entrySet().iterator();
		while (it.hasNext()) {
			var en = it.next();
			if (!wanted.contains(en.getKey())) {
				level.removeEntity(en.getValue().getId(), Entity.RemovalReason.DISCARDED);
				it.remove();
			}
		}
		// Ajouter les nouveaux
		for (BlockPos p : wanted) if (!active.containsKey(p)) active.put(p, spawn(level, p));
	}

	private static GhostShulker spawn(ClientLevel level, BlockPos p) {
		GhostShulker e = new GhostShulker(EntityType.SHULKER, level);
		e.setId(nextId++);
		if (nextId > BASE_ID + 100_000) nextId = BASE_ID;
		e.setPos(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
		e.setInvisible(true);
		e.setNoGravity(true);
		e.setNoAi(true);
		e.setSilent(true);
		e.setInvulnerable(true);
		e.setGlowingTag(true);
		// Couleur du contour = couleur d'équipe (scoreboard client uniquement)
		Scoreboard sb = level.getScoreboard();
		String name = "glowblocks_" + GlowConfig.colorIndex;
		PlayerTeam team = sb.getPlayerTeam(name);
		if (team == null) team = sb.addPlayerTeam(name);
		team.setColor(GlowConfig.COLORS[GlowConfig.colorIndex]);
		sb.addPlayerToTeam(e.getScoreboardName(), team);
		level.addEntity(e);
		return e;
	}
}
