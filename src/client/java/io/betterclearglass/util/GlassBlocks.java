package io.betterclearglass.util;

import io.betterclearglass.config.GlassConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.TintedGlassBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

public final class GlassBlocks {
	private GlassBlocks() {}

	public static boolean isClearGlass(Block block) {
		return block == Blocks.GLASS;
	}

	public static boolean isStainedGlass(Block block) {
		return block instanceof StainedGlassBlock || Blocks.STAINED_GLASS.asList().contains(block);
	}

	public static boolean isTintedGlass(Block block) {
		return block == Blocks.TINTED_GLASS || block instanceof TintedGlassBlock;
	}

	public static boolean isGlassPane(Block block) {
		return block == Blocks.GLASS_PANE
			|| block instanceof StainedGlassPaneBlock
			|| Blocks.STAINED_GLASS_PANE.asList().contains(block);
	}

	public static boolean isIceFamily(Block block) {
		if (block == Blocks.ICE
			|| block == Blocks.PACKED_ICE
			|| block == Blocks.BLUE_ICE
			|| block == Blocks.FROSTED_ICE
			|| block instanceof IceBlock) {
			return true;
		}
		if (GlassConfig.get().deepFreezeIceSuite) {
			return block == Blocks.BRITTLE_ICE
				|| block == Blocks.PACKED_ICE_BRICKS
				|| block == Blocks.CHISELED_PACKED_ICE;
		}
		return false;
	}

	public static boolean isFullGlassBlock(Block block) {
		return isClearGlass(block) || isStainedGlass(block) || isTintedGlass(block);
	}

	public static boolean isAnyGlassOrIce(BlockState state) {
		if (state == null || state.isAir()) return false;
		Block b = state.getBlock();
		return isFullGlassBlock(b) || isGlassPane(b) || isIceFamily(b);
	}

	public static boolean isAnyGlassBlock(Block block) {
		return isFullGlassBlock(block) || isGlassPane(block) || block instanceof TransparentBlock;
	}

	public static boolean isPaneBlock(Block block) {
		return block instanceof IronBarsBlock && isGlassPane(block);
	}

	public static boolean hasSilkTouch(ItemStack stack) {
		if (stack == null || stack.isEmpty()) return false;
		ItemEnchantments enchants = EnchantmentHelper.getEnchantmentsForCrafting(stack);
		for (Holder<Enchantment> holder : enchants.keySet()) {
			if (holder.is(Enchantments.SILK_TOUCH) && enchants.getLevel(holder) > 0) {
				return true;
			}
		}
		return false;
	}

	public static int countConnectedCluster(Level level, BlockPos origin, int maxCount) {
		if (level == null || origin == null) return 0;
		BlockState startState = level.getBlockState(origin);
		if (!isAnyGlassOrIce(startState)) return 0;

		Set<BlockPos> visited = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		queue.add(origin);
		visited.add(origin);

		while (!queue.isEmpty() && visited.size() < maxCount) {
			BlockPos current = queue.poll();
			for (Direction dir : Direction.values()) {
				BlockPos next = current.relative(dir);
				if (!visited.contains(next) && isAnyGlassOrIce(level.getBlockState(next))) {
					visited.add(next);
					queue.add(next);
					if (visited.size() >= maxCount) break;
				}
			}
		}
		return visited.size();
	}

	public static boolean isNearGlassOrIce(Level level, BlockPos center, int radius) {
		if (level == null || center == null) return false;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
					if (isAnyGlassOrIce(level.getBlockState(cursor))) {
						return true;
					}
				}
			}
		}
		return false;
	}

	public static boolean isNearHeatSource(Level level, BlockPos center, int radius) {
		if (level == null || center == null) return false;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
					Block b = level.getBlockState(cursor).getBlock();
					if (b == Blocks.TORCH || b == Blocks.WALL_TORCH
						|| b == Blocks.LANTERN || b == Blocks.CAMPFIRE
						|| b == Blocks.LAVA || b == Blocks.GLOWSTONE
						|| b == Blocks.MAGMA_BLOCK || b == Blocks.FIRE) {
						return true;
					}
				}
			}
		}
		return false;
	}
}
