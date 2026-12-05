package com.glowblocks;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.level.Level;

/** Entité 100 % client, invisible, incliquable : sert uniquement à porter l'effet glowing. */
public class GhostShulker extends Shulker {
	public GhostShulker(EntityType<? extends Shulker> type, Level level) { super(type, level); }

	@Override public boolean isPickable() { return false; }
	@Override public boolean isPushable() { return false; }
	@Override public boolean canBeCollidedWith(net.minecraft.world.entity.Entity other) { return false; }
}
