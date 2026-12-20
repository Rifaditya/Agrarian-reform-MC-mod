package net.instantgratification.agrarianreform.continuum;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.instantgratification.agrarianreform.AgrarianReformFabric;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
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

    private static final Logger LOGGER = LoggerFactory.getLogger(ContinuumData.class);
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
                Long2LongOpenHashMap migrated = newMap(16);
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

    /** Maximum chunk unload age before pruning: 72 real hours (216 Minecraft days = 5,184,000 ticks at 20 TPS). */
    public static final long MAX_UNLOAD_AGE_TICKS = 20L * 60L * 60L * 72L; // 5,184,000 ticks
    /** Hard cap on tracked unloaded chunks to prevent exploration/pregen bloat even in early worlds. */
    public static final int MAX_TRACKED_CHUNKS = 50_000;

    private final Long2LongOpenHashMap chunkUnloadTimes;

    private static Long2LongOpenHashMap newMap(int expected) {
        Long2LongOpenHashMap map = new Long2LongOpenHashMap(Math.max(16, expected));
        map.defaultReturnValue(-1L);
        return map;
    }

    private static Long2LongOpenHashMap copyIntoFastMap(Map<Long, Long> times) {
        if (times == null || times.isEmpty()) {
            return newMap(16);
        }
        Long2LongOpenHashMap copy = newMap(times.size());
        if (times instanceof Long2LongOpenHashMap fast) {
            copy.putAll(fast);
        } else {
            copy.putAll(times);
        }
        return copy;
    }

    public ContinuumData() {
        this(newMap(16), true);
    }

    public ContinuumData(Map<Long, Long> times) {
        this(copyIntoFastMap(times), true);
    }

    private ContinuumData(Long2LongOpenHashMap times, boolean wrapDirectly) {
        this.chunkUnloadTimes = wrapDirectly ? times : copyIntoFastMap(times);
    }

    public static ContinuumData fromPackedArray(long[] packed) {
        if (packed == null || packed.length == 0) {
            return new ContinuumData();
        }
        if ((packed.length & 1) != 0) {
            LOGGER.warn("ContinuumData packed entries array has odd length ({}); ignoring trailing value.", packed.length);
        }
        if (packed.length < 2) {
            return new ContinuumData();
        }
        int pairs = packed.length / 2;
        Long2LongOpenHashMap times = newMap(pairs);
        for (int i = 0; i + 1 < packed.length; i += 2) {
            times.put(packed[i], packed[i + 1]);
        }
        return new ContinuumData(times, true);
    }

    public long[] toPackedArray() {
        long[] packed = new long[this.chunkUnloadTimes.size() * 2];
        int idx = 0;
        var iter = this.chunkUnloadTimes.long2LongEntrySet().fastIterator();
        while (iter.hasNext()) {
            Long2LongMap.Entry entry = iter.next();
            packed[idx++] = entry.getLongKey();
            packed[idx++] = entry.getLongValue();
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
        int sizeBefore = this.chunkUnloadTimes.size();
        this.chunkUnloadTimes.remove(pos.pack());
        if (this.chunkUnloadTimes.size() < sizeBefore) {
            this.setDirty();
        }
    }

    public void pruneStaleEntries(long currentGametime) {
        boolean changed = false;

        // 1. Time-based stale eviction (skip when world is younger than MAX_UNLOAD_AGE_TICKS to prevent underflow)
        if (currentGametime > MAX_UNLOAD_AGE_TICKS) {
            long cutoff = currentGametime - MAX_UNLOAD_AGE_TICKS;
            if (cutoff > 0) {
                changed |= this.chunkUnloadTimes.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < cutoff);
            }
        }

        // 2. Hard cap eviction (always runs, even in early worlds, keeping the newest entries)
        if (this.chunkUnloadTimes.size() > MAX_TRACKED_CHUNKS) {
            changed |= evictOldestToCap(MAX_TRACKED_CHUNKS);
        }

        if (changed) {
            this.setDirty();
        }
    }

    private boolean evictOldestToCap(int maxEntries) {
        int size = this.chunkUnloadTimes.size();
        if (size <= maxEntries) {
            return false;
        }
        if (maxEntries <= 0) {
            this.chunkUnloadTimes.clear();
            return true;
        }
        long[] timestamps = new long[size];
        int idx = 0;
        var iter = this.chunkUnloadTimes.long2LongEntrySet().fastIterator();
        while (iter.hasNext()) {
            timestamps[idx++] = iter.next().getLongValue();
        }
        Arrays.sort(timestamps);

        long capCutoff = timestamps[size - maxEntries];
        boolean changed = this.chunkUnloadTimes.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < capCutoff);

        int excess = this.chunkUnloadTimes.size() - maxEntries;
        if (excess > 0) {
            var tieIter = this.chunkUnloadTimes.long2LongEntrySet().fastIterator();
            while (tieIter.hasNext() && excess > 0) {
                if (tieIter.next().getLongValue() == capCutoff) {
                    tieIter.remove();
                    excess--;
                    changed = true;
                }
            }
        }
        return changed;
    }
}
