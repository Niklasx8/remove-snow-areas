package dev.cracken90.removesnowareas.item;

import dev.cracken90.removesnowareas.data.SnowControlData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SnowWandItem extends Item {
	private static final Map<UUID, BlockPos> FIRST_POS = new HashMap<>();

	public SnowWandItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}

		Player player = context.getPlayer();
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.PASS;
		}

		BlockPos clickedPos = context.getClickedPos();

		if (!player.isShiftKeyDown()) {
			FIRST_POS.put(player.getUUID(), clickedPos);
			serverPlayer.sendSystemMessage(
					Component.literal("§b[SnowControl] §fPos 1 gesetzt: §e" + clickedPos.getX() + ", " + clickedPos.getY() + ", " + clickedPos.getZ() + " §7(Shift + Rechtsklick für Pos 2)"),
					true
			);
			serverLevel.playSound(null, clickedPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.6f, 1.2f);
		} else {
			BlockPos pos1 = FIRST_POS.remove(player.getUUID());
			if (pos1 == null) {
				serverPlayer.sendSystemMessage(
						Component.literal("§c[SnowControl] Setze zuerst Pos 1 mit Rechtsklick!"),
						true
				);
				return InteractionResult.FAIL;
			}

			// maxY + 1 damit Schnee, der direkt auf den markierten Bodenblöcken liegt, automatisch mit eingeschlossen ist
			int minY = Math.min(pos1.getY(), clickedPos.getY());
			int maxY = Math.max(pos1.getY(), clickedPos.getY()) + 1;

			SnowControlData data = SnowControlData.get(serverLevel);
			String zoneName = data.generateNextZoneName();
			SnowControlData.Zone zone = data.addZone(
					zoneName,
					pos1.getX(), minY, pos1.getZ(),
					clickedPos.getX(), maxY, clickedPos.getZ(),
					true
			);
			int removed = SnowControlData.clearExistingSnow(
					serverLevel,
					zone.minX(), zone.minY(), zone.minZ(),
					zone.maxX(), zone.maxY(), zone.maxZ()
			);

			serverPlayer.sendSystemMessage(
					Component.literal("§a[SnowControl] §f3D-Zone §e" + zone.name() + " §f(Y " + zone.minY() + "–" + zone.maxY() + ") geschützt! §b" + removed + " §fSchneeschichten geräumt."),
					true
			);
			serverLevel.playSound(null, clickedPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.0f);
		}

		return InteractionResult.SUCCESS;
	}
}
