package dev.cracken90.removesnowareas;

import dev.cracken90.removesnowareas.command.SnowControlCommand;
import dev.cracken90.removesnowareas.data.SnowControlData;
import dev.cracken90.removesnowareas.item.SnowWandItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RemoveSnowAreas implements ModInitializer {
	public static final String MOD_ID = "remove-snow-areas";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final ResourceKey<Item> SNOW_WAND_KEY = ResourceKey.create(
			Registries.ITEM,
			id("snow_wand")
	);

	public static final Item SNOW_WAND = Registry.register(
			BuiltInRegistries.ITEM,
			SNOW_WAND_KEY,
			new SnowWandItem(new Item.Properties().setId(SNOW_WAND_KEY).stacksTo(1))
	);

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				SnowControlCommand.register(dispatcher)
		);

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(entries -> entries.accept(SNOW_WAND));

		// Linksklick mit dem Schneeschutz-Stab entfernt die Zone an der geklickten Position
		AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
			if (!player.getItemInHand(hand).is(SNOW_WAND)) {
				return InteractionResult.PASS;
			}
			if (!world.isClientSide() && world instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
				String removedName = SnowControlData.get(serverLevel).removeZoneAt(pos);
				if (removedName != null) {
					serverPlayer.sendSystemMessage(
							Component.literal("§e[SnowControl] §fZone §b" + removedName + " §fentfernt."),
							true
					);
					serverLevel.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.7f, 1.0f);
				} else {
					serverPlayer.sendSystemMessage(
							Component.literal("§7[SnowControl] Keine geschützte Zone an dieser Position."),
							true
					);
				}
			}
			return InteractionResult.SUCCESS;
		});

		LOGGER.info("Remove Snow Areas (SnowControl) for Minecraft 26.1.2 loaded.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
