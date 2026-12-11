package dev.cracken90.removesnowareas.command;

import dev.cracken90.removesnowareas.data.SnowControlData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SnowControlCommand {
	private static final Map<UUID, BlockPos> POS1_MAP = new HashMap<>();

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("snowcontrol")
				.requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
				.then(Commands.literal("add")
						.then(Commands.argument("name", StringArgumentType.word())
								.then(Commands.argument("x1", IntegerArgumentType.integer())
										.then(Commands.argument("y1", IntegerArgumentType.integer())
												.then(Commands.argument("z1", IntegerArgumentType.integer())
														.then(Commands.argument("x2", IntegerArgumentType.integer())
																.then(Commands.argument("y2", IntegerArgumentType.integer())
																		.then(Commands.argument("z2", IntegerArgumentType.integer())
																				.executes(ctx -> createZone(
																						ctx.getSource(),
																						StringArgumentType.getString(ctx, "name"),
																						IntegerArgumentType.getInteger(ctx, "x1"),
																						IntegerArgumentType.getInteger(ctx, "y1"),
																						IntegerArgumentType.getInteger(ctx, "z1"),
																						IntegerArgumentType.getInteger(ctx, "x2"),
																						IntegerArgumentType.getInteger(ctx, "y2"),
																						IntegerArgumentType.getInteger(ctx, "z2")
																				))))))))))
				.then(Commands.literal("pos1")
						.executes(ctx -> {
							ServerPlayer player = ctx.getSource().getPlayerOrException();
							BlockPos pos = player.blockPosition();
							POS1_MAP.put(player.getUUID(), pos);
							ctx.getSource().sendSuccess(
									() -> Component.literal("§b[SnowControl] §fPos 1 gesetzt: §e" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()),
									false
							);
							return 1;
						}))
				.then(Commands.literal("pos2")
						.then(Commands.argument("name", StringArgumentType.word())
								.executes(ctx -> {
									ServerPlayer player = ctx.getSource().getPlayerOrException();
									BlockPos p1 = POS1_MAP.remove(player.getUUID());
									if (p1 == null) {
										ctx.getSource().sendFailure(Component.literal("§cBitte zuerst /snowcontrol pos1 ausführen!"));
										return 0;
									}
									BlockPos p2 = player.blockPosition();
									return createZone(
											ctx.getSource(),
											StringArgumentType.getString(ctx, "name"),
											p1.getX(), Math.min(p1.getY(), p2.getY()), p1.getZ(),
											p2.getX(), Math.max(p1.getY(), p2.getY()) + 1, p2.getZ()
									);
								})))
				.then(Commands.literal("remove")
						.then(Commands.argument("name", StringArgumentType.word())
								.executes(ctx -> {
									String name = StringArgumentType.getString(ctx, "name");
									ServerLevel level = ctx.getSource().getLevel();
									if (SnowControlData.get(level).removeZone(name)) {
										ctx.getSource().sendSuccess(
												() -> Component.literal("§e[SnowControl] §fZone §b" + name + " §fentfernt."),
												false
										);
										return 1;
									}
									ctx.getSource().sendFailure(Component.literal("§cZone '" + name + "' nicht gefunden."));
									return 0;
								})))
				.then(Commands.literal("clear")
						.then(Commands.argument("name", StringArgumentType.word())
								.executes(ctx -> {
									String name = StringArgumentType.getString(ctx, "name");
									ServerLevel level = ctx.getSource().getLevel();
									SnowControlData.Zone zone = SnowControlData.get(level).getZone(name);
									if (zone == null) {
										ctx.getSource().sendFailure(Component.literal("§cZone '" + name + "' nicht gefunden."));
										return 0;
									}
									int removed = SnowControlData.clearExistingSnow(
											level,
											zone.minX(), zone.minY(), zone.minZ(),
											zone.maxX(), zone.maxY(), zone.maxZ()
									);
									ctx.getSource().sendSuccess(
											() -> Component.literal("§a[SnowControl] §b" + removed + " §fSchneeschichten in §e" + zone.name() + " §fgeräumt."),
											false
									);
									return 1;
								})))
				.then(Commands.literal("togglespawns")
						.then(Commands.argument("name", StringArgumentType.word())
								.executes(ctx -> {
									String name = StringArgumentType.getString(ctx, "name");
									ServerLevel level = ctx.getSource().getLevel();
									Boolean state = SnowControlData.get(level).toggleMobSpawns(name);
									if (state == null) {
										ctx.getSource().sendFailure(Component.literal("§cZone '" + name + "' nicht gefunden."));
										return 0;
									}
									ctx.getSource().sendSuccess(
											() -> Component.literal("§b[SnowControl] §fMob-Spawn-Schutz für §e" + name + "§f: " + (state ? "§aAN" : "§cAUS")),
											false
									);
									return 1;
								})))
				.then(Commands.literal("list")
						.executes(ctx -> {
							var zones = SnowControlData.get(ctx.getSource().getLevel()).getZones();
							if (zones.isEmpty()) {
								ctx.getSource().sendSuccess(() -> Component.literal("§7Keine SnowControl-Zonen aktiv."), false);
								return 1;
							}
							ctx.getSource().sendSuccess(() -> Component.literal("§b[SnowControl] Aktive 3D-Zonen:"), false);
							for (var z : zones) {
								ctx.getSource().sendSuccess(() -> Component.literal(
										" §7- §e" + z.name() + " §f(" + z.minX() + "," + z.minY() + "," + z.minZ() + " bis " + z.maxX() + "," + z.maxY() + "," + z.maxZ() + ") §7[Mob-Schutz: " + (z.blockMobSpawns() ? "AN" : "AUS") + "]"
								), false);
							}
							return 1;
						}))
		);
	}

	private static int createZone(CommandSourceStack source, String name, int x1, int y1, int z1, int x2, int y2, int z2) {
		ServerLevel level = source.getLevel();
		SnowControlData data = SnowControlData.get(level);
		SnowControlData.Zone zone = data.addZone(name, x1, y1, z1, x2, y2, z2, true);

		int removed = SnowControlData.clearExistingSnow(
				level,
				zone.minX(), zone.minY(), zone.minZ(),
				zone.maxX(), zone.maxY(), zone.maxZ()
		);
		source.sendSuccess(() -> Component.literal(
				"§a[SnowControl] §f3D-Zone §e" + zone.name() + " §f(Y " + zone.minY() + "–" + zone.maxY() + ") erstellt & §b" + removed + " §fSchneeschichten geräumt."
		), false);
		return 1;
	}
}
