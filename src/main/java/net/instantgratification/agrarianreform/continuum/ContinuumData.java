package net.instantgratification.agrarianreform.continuum;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.instantgratification.agrarianreform.AgrarianReformFabric;

import java.util.Arrays;
import java.util.Map;

/**
 * ContinuumData: The Persistent Memory (MC 1.21.1)
 * 
 * Manages the serialization and deserialization of chunk unload timestamps.
 * This ensures that 'The Continuum' persists across server restarts.
 *
 * Verified against: SavedData.java (1.21.1)
 */
public class ContinuumData extends SavedData {

    public static final String DATA_KEY = AgrarianReformFabric.MOD_ID + "_continuum";

    public static final SavedData.Factory<ContinuumData> FACTORY = new SavedData.Factory<>(
            ContinuumData::create,
            ContinuumData::createFromNbt,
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

    public static ContinuumData create() {
        return new ContinuumData();
    }

    public static ContinuumData createFromNbt(CompoundTag tag, HolderLookup.Provider registries) {
        Long2LongOpenHashMap times = newMap(16);
        if (tag.contains("UnloadTimes", Tag.TAG_COMPOUND)) {
            CompoundTag timesTag = tag.getCompound("UnloadTimes");
            times = newMap(timesTag.size());
            for (String key : timesTag.getAllKeys()) {
                try {
                    times.put(Long.parseLong(key), timesTag.getLong(key));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return new ContinuumData(times, true);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag timesTag = new CompoundTag();
        var iter = this.chunkUnloadTimes.long2LongEntrySet().fastIterator();
        while (iter.hasNext()) {
            Long2LongMap.Entry entry = iter.next();
            timesTag.putLong(String.valueOf(entry.getLongKey()), entry.getLongValue());
        }
        tag.put("UnloadTimes", timesTag);
        return tag;
    }

    public Map<Long, Long> getChunkUnloadTimes() {
        return this.chunkUnloadTimes;
    }

    public void setUnloadTime(final ChunkPos pos, final long time) {
        this.chunkUnloadTimes.put(pos.toLong(), time);
        this.setDirty();
    }

    public long getUnloadTime(final ChunkPos pos) {
        return this.chunkUnloadTimes.getOrDefault(pos.toLong(), -1L);
    }

    public void remove(final ChunkPos pos) {
        int sizeBefore = this.chunkUnloadTimes.size();
        this.chunkUnloadTimes.remove(pos.toLong());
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
