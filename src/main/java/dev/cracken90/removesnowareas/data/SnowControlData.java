package dev.cracken90.removesnowareas.data;

import dev.cracken90.removesnowareas.RemoveSnowAreas;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SnowControlData extends SavedData {

	public record Zone(String name, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, boolean blockMobSpawns) {
		public static final Codec<Zone> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.STRING.fieldOf("name").forGetter(Zone::name),
				Codec.INT.fieldOf("minX").forGetter(Zone::minX),
				Codec.INT.optionalFieldOf("minY", -64).forGetter(Zone::minY),
				Codec.INT.fieldOf("minZ").forGetter(Zone::minZ),
				Codec.INT.fieldOf("maxX").forGetter(Zone::maxX),
				Codec.INT.optionalFieldOf("maxY", 320).forGetter(Zone::maxY),
				Codec.INT.fieldOf("maxZ").forGetter(Zone::maxZ),
				Codec.BOOL.optionalFieldOf("blockMobSpawns", true).forGetter(Zone::blockMobSpawns)
		).apply(instance, Zone::new));

		public boolean contains(BlockPos pos) {
			return pos.getX() >= minX && pos.getX() <= maxX
					&& pos.getY() >= minY && pos.getY() <= maxY
					&& pos.getZ() >= minZ && pos.getZ() <= maxZ;
		}
	}

	public static final Codec<SnowControlData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Zone.CODEC.listOf().fieldOf("zones").forGetter(d -> List.copyOf(d.zones.values()))
	).apply(instance, SnowControlData::new));

	public static final SavedDataType<SnowControlData> TYPE = new SavedDataType<>(
			RemoveSnowAreas.id("snow_control_zones"),
			SnowControlData::new,
			CODEC,
			null
	);

	private final Map<String, Zone> zones = new LinkedHashMap<>();

	public SnowControlData() {
	}

	public SnowControlData(List<Zone> zoneList) {
		for (Zone z : zoneList) {
			zones.put(z.name().toLowerCase(), z);
		}
	}

	public static SnowControlData get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(TYPE);
	}

	public Zone addZone(String name, int x1, int y1, int z1, int x2, int y2, int z2, boolean blockMobSpawns) {
		int minX = Math.min(x1, x2);
		int maxX = Math.max(x1, x2);
		int minY = Math.min(y1, y2);
		int maxY = Math.max(y1, y2);
		int minZ = Math.min(z1, z2);
		int maxZ = Math.max(z1, z2);
		Zone zone = new Zone(name, minX, minY, minZ, maxX, maxY, maxZ, blockMobSpawns);
		zones.put(name.toLowerCase(), zone);
		setDirty();
		return zone;
	}

	public String generateNextZoneName() {
		int idx = 1;
		while (zones.containsKey("zone_" + idx)) {
			idx++;
		}
		return "zone_" + idx;
	}

	public Zone getZone(String name) {
		return zones.get(name.toLowerCase());
	}

	public boolean removeZone(String name) {
		boolean removed = zones.remove(name.toLowerCase()) != null;
		if (removed) {
			setDirty();
		}
		return removed;
	}

	public String removeZoneAt(BlockPos pos) {
		for (var it = zones.entrySet().iterator(); it.hasNext(); ) {
			var entry = it.next();
			if (entry.getValue().contains(pos)) {
				String removedName = entry.getValue().name();
				it.remove();
				setDirty();
				return removedName;
			}
		}
		return null;
	}

	public Boolean toggleMobSpawns(String name) {
		Zone old = zones.get(name.toLowerCase());
		if (old == null) return null;
		boolean next = !old.blockMobSpawns();
		zones.put(name.toLowerCase(), new Zone(old.name(), old.minX(), old.minY(), old.minZ(), old.maxX(), old.maxY(), old.maxZ(), next));
		setDirty();
		return next;
	}

	public Collection<Zone> getZones() {
		return zones.values();
	}

	public boolean isSnowBlocked(BlockPos pos) {
		for (Zone zone : zones.values()) {
			if (zone.contains(pos)) {
				return true;
			}
		}
		return false;
	}

	public boolean isMobSpawnBlocked(BlockPos pos) {
		for (Zone zone : zones.values()) {
			if (zone.blockMobSpawns() && zone.contains(pos)) {
				return true;
			}
		}
		return false;
	}

	public static int clearExistingSnow(ServerLevel level, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
		int count = 0;
		int clampedMinY = Math.max(minY, level.getMinY());
		int clampedMaxY = Math.min(maxY, level.getMaxY());
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				for (int y = clampedMinY; y <= clampedMaxY; y++) {
					pos.set(x, y, z);
					if (level.getBlockState(pos).is(Blocks.SNOW)) {
						level.removeBlock(pos, false);
						count++;
					}
				}
			}
		}
		return count;
	}
}
