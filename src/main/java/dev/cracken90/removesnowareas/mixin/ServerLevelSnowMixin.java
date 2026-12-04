package dev.cracken90.removesnowareas.mixin;

import dev.cracken90.removesnowareas.data.SnowControlData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerLevel.class)
public abstract class ServerLevelSnowMixin {

	@Redirect(
			method = "tickPrecipitation",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"
			)
	)
	private boolean removesnowareas$blockSnow(ServerLevel level, BlockPos pos, BlockState state) {
		if (state.is(Blocks.SNOW) && SnowControlData.get(level).isSnowBlocked(pos)) {
			return false;
		}
		return level.setBlockAndUpdate(pos, state);
	}
}
