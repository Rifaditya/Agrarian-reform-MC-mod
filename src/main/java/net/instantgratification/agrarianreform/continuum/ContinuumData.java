// Copyright (C) 2026 Dasik (Rifaditya) | GNU GPLv3

package net.instantgratification.agrarianreform.continuum;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.instantgratification.agrarianreform.AgrarianReformFabric;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.LongStream;

/**
 * ContinuumData: The Persistent Memory
 * 
 * Manages the serialization and deserialization of chunk unload timestamps.
 * This ensures that 'The Continuum' persists across server restarts.
 *
 * Verified against: SavedData.java (26.2+)
 */
public class ContinuumData extends SavedData {

    private static final String ENTRIES_KEY = "entries";

    public static final Codec<ContinuumData> CODEC = new Codec<>() {
        @Override
        public <T> DataResult<Pair<ContinuumData, T>> decode(DynamicOps<T> ops, T input) {
            if (input == null) {
                return DataResult.success(Pair.of(new ContinuumData(), null));
            }

            Optional<MapLike<T>> mapOpt = ops.getMap(input).result();
            if (mapOpt.isPresent()) {
                MapLike<T> map = mapOpt.get();
                T entriesTag = map.get(ENTRIES_KEY);
                if (entriesTag != null) {
                    Optional<LongStream> packedOpt = ops.getLongStream(entriesTag).result();
                    if (packedOpt.isPresent()) {
                        return DataResult.success(Pair.of(fromPackedArray(packedOpt.get().toArray()), input));
                    }
                }

                // O(n) legacy migration from Codec.unboundedMap(STRING, LONG) without Object2ObjectArrayMap
                Map<Long, Long> migrated = new HashMap<>();
                map.entries().forEach(entry -> {
                    Optional<String> keyOpt = ops.getStringValue(entry.getFirst()).result();
                    Optional<Number> valOpt = ops.getNumberValue(entry.getSecond()).result();
                    if (keyOpt.isPresent() && valOpt.isPresent()) {
                        try {
                            migrated.put(Long.parseLong(keyOpt.get()), valOpt.get().longValue());
                        } catch (NumberFormatException ignored) {
                            // Skip invalid legacy keys
                        }
                    }
                });
                ContinuumData data = new ContinuumData(migrated, true);
                if (!migrated.isEmpty()) {
                    data.setDirty();
                }
                return DataResult.success(Pair.of(data, input));
            }

            Optional<LongStream> directOpt = ops.getLongStream(input).result();
            if (directOpt.isPresent()) {
                return DataResult.success(Pair.of(fromPackedArray(directOpt.get().toArray()), input));
            }

            return DataResult.error(() -> "Expected ContinuumData map or packed long stream");
        }

        @Override
        public <T> DataResult<T> encode(ContinuumData data, DynamicOps<T> ops, T prefix) {
            long[] packed = data.toPackedArray();
            RecordBuilder<T> builder = ops.mapBuilder();
            builder.add(ENTRIES_KEY, ops.createLongList(Arrays.stream(packed)));
            return builder.build(prefix);
        }
    };

    public static final SavedDataType<ContinuumData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(AgrarianReformFabric.MOD_ID, "continuum_data"),
            ContinuumData::create,
            CODEC,
            DataFixTypes.SAVED_DATA_MAP_DATA
    );

    public static final long MAX_UNLOAD_AGE_TICKS = 20L * 60 * 60 * 24 * 30; // 30 game days (51,840,000 ticks)

    private final Map<Long, Long> chunkUnloadTimes;

    public ContinuumData() {
        this(new HashMap<>(), true);
    }

    public ContinuumData(Map<Long, Long> times) {
        this(new HashMap<>(times), true);
    }

    private ContinuumData(Map<Long, Long> times, boolean wrapDirectly) {
        this.chunkUnloadTimes = wrapDirectly ? times : new HashMap<>(times);
    }

    public static ContinuumData fromPackedArray(long[] packed) {
        if (packed == null || packed.length < 2) {
            return new ContinuumData();
        }
        int pairs = packed.length / 2;
        Map<Long, Long> times = new HashMap<>(Math.max(16, (int) (pairs / 0.75f) + 1));
        for (int i = 0; i + 1 < packed.length; i += 2) {
            times.put(packed[i], packed[i + 1]);
        }
        return new ContinuumData(times, true);
    }

    public long[] toPackedArray() {
        long[] packed = new long[this.chunkUnloadTimes.size() * 2];
        int idx = 0;
        for (Map.Entry<Long, Long> entry : this.chunkUnloadTimes.entrySet()) {
            packed[idx++] = entry.getKey();
            packed[idx++] = entry.getValue();
        }
        return packed;
    }

    public static ContinuumData create() {
        return new ContinuumData();
    }

    public Map<Long, Long> getChunkUnloadTimes() {
        return this.chunkUnloadTimes;
    }

    public void setUnloadTime(final ChunkPos pos, final long time) {
        this.chunkUnloadTimes.put(pos.pack(), time);
        this.setDirty();
    }

    public long getUnloadTime(final ChunkPos pos) {
        return this.chunkUnloadTimes.getOrDefault(pos.pack(), -1L);
    }

    public void remove(final ChunkPos pos) {
        if (this.chunkUnloadTimes.remove(pos.pack()) != null) {
            this.setDirty();
        }
    }

    public void pruneStaleEntries(long currentGametime) {
        if (currentGametime <= MAX_UNLOAD_AGE_TICKS) {
            return;
        }
        long cutoff = currentGametime - MAX_UNLOAD_AGE_TICKS;
        if (cutoff <= 0) {
            return;
        }
        boolean changed = this.chunkUnloadTimes.values().removeIf(time -> time < cutoff);
        if (changed) {
            this.setDirty();
        }
    }
}
