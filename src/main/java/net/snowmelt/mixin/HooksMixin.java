package net.snowmelt.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.snowmelt.SnowMelt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * snownee.snow.Hooks creates a static method which provides logic if snow
 * should melt for a given chance in certain settings.
 * It also provides a method that executes this setup with a predefined 0.125
 * float chance which is in no config file.
 *
 * This static method is then used in package snownee.snow.mixin in
 * SnowLayerBlockMixin which is a mixin for the vanilla {@link SnowLayerBlock}
 * and changes its randomTick() function to the one from Hooks.java
 */
@Pseudo
@Mixin(targets = "snownee.snow.Hooks", remap = false)
public class HooksMixin {
	@ModifyConstant(method = "randomTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V", constant = @Constant(floatValue = 0.125f))
	private static float snowmelt$fasterInSun(float chance, BlockState state, ServerLevel level, BlockPos pos,
			RandomSource random) {
		// isRaining is also true during snowfall.
		if (level.isRaining() || !level.isBrightOutside()) {
			return chance;
		}

		// Same sky light threshold as the mod. Full blocks of snow (8 layers) are dark
		// inside, so look above too.
		if (level.getBrightness(LightLayer.SKY, pos) <= 2 && level.getBrightness(LightLayer.SKY, pos.above()) <= 2) {
			return chance;
		}

		// Return the chance multiplied by our custom multiplier.
		return chance * SnowMelt.daytimeMeltMultiplier;
	}
}
