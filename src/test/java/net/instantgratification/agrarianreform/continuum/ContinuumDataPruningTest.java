package net.instantgratification.agrarianreform.continuum;

import net.minecraft.world.level.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ContinuumDataPruningTest: Verifies 72-real-hour retention window, oldest-first bounded eviction,
 * same-tick tie breaking, early-world safety, and primitive Long2LongOpenHashMap sentinel handling (BL-AR-015).
 */
public class ContinuumDataPruningTest {

    @Test
    @DisplayName("Constants match 72 real hours (216 MC days) and 50,000 chunk cap")
    void testRetentionAndCapConstants() {
        assertEquals(5_184_000L, ContinuumData.MAX_UNLOAD_AGE_TICKS);
        assertEquals(216L * 24_000L, ContinuumData.MAX_UNLOAD_AGE_TICKS);
        assertEquals(50_000, ContinuumData.MAX_TRACKED_CHUNKS);
    }

    @Test
    @DisplayName("Early-world time pruning skips when gameTime <= MAX_UNLOAD_AGE_TICKS")
    void testEarlyWorldTimePruningSkipped() {
        ContinuumData data = ContinuumData.create();
        ChunkPos origin = new ChunkPos(0, 0);
        ChunkPos far = new ChunkPos(-123, 456);
        data.setUnloadTime(origin, 0L);
        data.setUnloadTime(far, 1_000L);
        data.setDirty(false);

        data.pruneStaleEntries(1_000_000L);

        assertEquals(2, data.getChunkUnloadTimes().size());
        assertEquals(0L, data.getUnloadTime(origin));
        assertEquals(1_000L, data.getUnloadTime(far));
        assertFalse(data.isDirty(), "No entries evicted means dirty flag must stay false");
    }

    @Test
    @DisplayName("Time-based pruning removes strictly older entries and preserves boundary timestamp")
    void testTimeBasedPruningBoundary() {
        ContinuumData data = ContinuumData.create();
        ChunkPos stale = new ChunkPos(1, 1);
        ChunkPos boundary = new ChunkPos(2, 2);
        ChunkPos fresh = new ChunkPos(3, 3);
        long now = ContinuumData.MAX_UNLOAD_AGE_TICKS + 10_000L;

        data.setUnloadTime(stale, 9_999L);
        data.setUnloadTime(boundary, 10_000L);
        data.setUnloadTime(fresh, now - 100L);
        data.setDirty(false);

        data.pruneStaleEntries(now);

        assertEquals(2, data.getChunkUnloadTimes().size());
        assertEquals(-1L, data.getUnloadTime(stale));
        assertEquals(10_000L, data.getUnloadTime(boundary));
        assertEquals(now - 100L, data.getUnloadTime(fresh));
        assertTrue(data.isDirty());
    }

    @Test
    @DisplayName("Early-world 100,000 inserts evict oldest 50,000 and keep newest 50,000")
    void testBoundedEvictionKeepsNewestEntries() {
        ContinuumData data = ContinuumData.create();
        final int total = 100_000;
        for (int i = 0; i < total; i++) {
            ChunkPos pos = new ChunkPos(i % 500, i / 500);
            data.setUnloadTime(pos, 1_000L + i);
        }
        data.setDirty(false);

        // Early world: time pruning must skip, yet cap eviction must still enforce MAX_TRACKED_CHUNKS
        data.pruneStaleEntries(200_000L);

        assertEquals(ContinuumData.MAX_TRACKED_CHUNKS, data.getChunkUnloadTimes().size());
        assertTrue(data.isDirty());

        for (int i = 0; i < total; i++) {
            ChunkPos pos = new ChunkPos(i % 500, i / 500);
            if (i < total - ContinuumData.MAX_TRACKED_CHUNKS) {
                assertEquals(-1L, data.getUnloadTime(pos), "Oldest chunk index " + i + " must be evicted");
            } else {
                assertEquals(1_000L + i, data.getUnloadTime(pos), "Newest chunk index " + i + " must be preserved");
            }
        }
    }

    @Test
    @DisplayName("Same-tick tie breaking strictly caps 60,000 entries at 50,000 without wiping")
    void testSameTickTieBreakEviction() {
        ContinuumData data = ContinuumData.create();
        for (int i = 0; i < 60_000; i++) {
            data.setUnloadTime(new ChunkPos(i % 300, i / 300), 1_000L);
        }
        data.setDirty(false);

        data.pruneStaleEntries(2_000L);

        assertEquals(ContinuumData.MAX_TRACKED_CHUNKS, data.getChunkUnloadTimes().size());
        assertTrue(data.isDirty());
    }

    @Test
    @DisplayName("Removing entry with stored -1L value removes key and marks dirty")
    void testRemoveNegativeOneSentinelValue() {
        ContinuumData data = ContinuumData.create();
        ChunkPos pos = new ChunkPos(0, 0);
        data.setUnloadTime(pos, -1L);
        data.setDirty(false);
        assertEquals(1, data.getChunkUnloadTimes().size());

        data.remove(pos);

        assertTrue(data.getChunkUnloadTimes().isEmpty());
        assertTrue(data.isDirty());

        data.setDirty(false);
        data.remove(pos);
        assertFalse(data.isDirty());
    }

    @Test
    @DisplayName("Copy constructor preserves entries and handles empty maps safely")
    void testCopyConstructorPreservesEntries() {
        Map<Long, Long> source = new HashMap<>();
        source.put(0L, 42L);
        source.put(-99L, 123L);
        ContinuumData copied = new ContinuumData(source);
        source.clear();

        assertEquals(2, copied.getChunkUnloadTimes().size());
        assertEquals(42L, copied.getChunkUnloadTimes().get(0L));
        assertEquals(123L, copied.getChunkUnloadTimes().get(-99L));

        ContinuumData fromEmpty = new ContinuumData(new HashMap<>());
        assertTrue(fromEmpty.getChunkUnloadTimes().isEmpty());
    }
}