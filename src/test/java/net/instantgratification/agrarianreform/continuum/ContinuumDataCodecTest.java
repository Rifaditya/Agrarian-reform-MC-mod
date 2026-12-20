package net.instantgratification.agrarianreform.continuum;

import com.mojang.serialization.JsonOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ContinuumDataCodecTest: Verifies O(n) packed serialization, legacy unboundedMap migration,
 * corrupt-input safety, and 100,000-entry decode performance for ContinuumData (BL-AR-013).
 */
public class ContinuumDataCodecTest {

    @Test
    @DisplayName("Empty and Populated NbtOps & JsonOps Round-Trip")
    void testEmptyAndPopulatedRoundTrip() {
        ContinuumData empty = ContinuumData.create();
        Tag encodedEmpty = ContinuumData.CODEC.encodeStart(NbtOps.INSTANCE, empty).getOrThrow();
        ContinuumData decodedEmpty = ContinuumData.CODEC.parse(NbtOps.INSTANCE, encodedEmpty).getOrThrow();
        assertTrue(decodedEmpty.getChunkUnloadTimes().isEmpty());

        ContinuumData populated = ContinuumData.create();
        ChunkPos c1 = new ChunkPos(12, -34);
        ChunkPos c2 = new ChunkPos(-500, 777);
        populated.setUnloadTime(c1, 123456L);
        populated.setUnloadTime(c2, 987654321L);

        Tag nbtTag = ContinuumData.CODEC.encodeStart(NbtOps.INSTANCE, populated).getOrThrow();
        assertInstanceOf(CompoundTag.class, nbtTag);
        assertInstanceOf(LongArrayTag.class, ((CompoundTag) nbtTag).get("entries"));

        ContinuumData fromNbt = ContinuumData.CODEC.parse(NbtOps.INSTANCE, nbtTag).getOrThrow();
        assertEquals(123456L, fromNbt.getUnloadTime(c1));
        assertEquals(987654321L, fromNbt.getUnloadTime(c2));
        assertEquals(2, fromNbt.getChunkUnloadTimes().size());

        var jsonEl = ContinuumData.CODEC.encodeStart(JsonOps.INSTANCE, populated).getOrThrow();
        ContinuumData fromJson = ContinuumData.CODEC.parse(JsonOps.INSTANCE, jsonEl).getOrThrow();
        assertEquals(123456L, fromJson.getUnloadTime(c1));
        assertEquals(987654321L, fromJson.getUnloadTime(c2));
    }

    @Test
    @DisplayName("Legacy CompoundTag Map Migrates in O(n) and Marks Dirty")
    void testLegacyMapMigration() {
        ChunkPos c1 = new ChunkPos(3, 4);
        ChunkPos c2 = new ChunkPos(-9, 15);
        long key1 = c1.toLong();
        long key2 = c2.toLong();

        CompoundTag legacy = new CompoundTag();
        legacy.putLong(Long.toString(key1), 42000L);
        legacy.putLong(Long.toString(key2), 84000L);
        legacy.putLong("not_a_chunk_key", 999L);

        ContinuumData migrated = ContinuumData.CODEC.parse(NbtOps.INSTANCE, legacy).getOrThrow();
        assertEquals(42000L, migrated.getUnloadTime(c1));
        assertEquals(84000L, migrated.getUnloadTime(c2));
        assertEquals(2, migrated.getChunkUnloadTimes().size());
        assertTrue(migrated.isDirty(), "Migrated legacy ContinuumData must mark dirty so next save upgrades to packed format");
    }

    @Test
    @DisplayName("Odd-Length Packed Array Guard Warns, Preserves Valid Pairs & Handles Length 1")
    void testCorruptOddPackedArrayGuard() {
        CompoundTag corrupt = new CompoundTag();
        corrupt.put("entries", new LongArrayTag(new long[]{111L, 222L, 999L}));

        ContinuumData decoded = ContinuumData.CODEC.parse(NbtOps.INSTANCE, corrupt).getOrThrow();
        assertEquals(1, decoded.getChunkUnloadTimes().size());
        assertEquals(222L, decoded.getChunkUnloadTimes().get(111L));

        ContinuumData single = ContinuumData.fromPackedArray(new long[]{999L});
        assertTrue(single.getChunkUnloadTimes().isEmpty());

        ContinuumData empty = ContinuumData.fromPackedArray(null);
        assertTrue(empty.getChunkUnloadTimes().isEmpty());
    }

    @Test
    @DisplayName("100,000-Entry Packed Encode/Decode & Legacy Decode Benchmark (< 2s)")
    void test100kEntriesDecodeLatency() {
        final int count = 100_000;
        ContinuumData large = ContinuumData.create();
        CompoundTag legacyLarge = new CompoundTag();
        for (int i = 0; i < count; i++) {
            ChunkPos pos = new ChunkPos(i % 500, i / 500);
            long time = 10_000L + i;
            large.setUnloadTime(pos, time);
            legacyLarge.putLong(Long.toString(pos.toLong()), time);
        }

        long t0 = System.nanoTime();
        Tag packedNbt = ContinuumData.CODEC.encodeStart(NbtOps.INSTANCE, large).getOrThrow();
        long tDecode = System.nanoTime();
        ContinuumData decodedPacked = ContinuumData.CODEC.parse(NbtOps.INSTANCE, packedNbt).getOrThrow();
        long decodeMs = (System.nanoTime() - tDecode) / 1_000_000L;
        long packedMs = (System.nanoTime() - t0) / 1_000_000L;

        assertEquals(count, decodedPacked.getChunkUnloadTimes().size());
        assertTrue(decodeMs < 500L, "100k packed decode took " + decodeMs + " ms (must stay O(n) < 500 ms)");
        assertTrue(packedMs < 2000L, "100k packed encode+decode took " + packedMs + " ms (must stay O(n) < 2000 ms)");

        long t1 = System.nanoTime();
        ContinuumData decodedLegacy = ContinuumData.CODEC.parse(NbtOps.INSTANCE, legacyLarge).getOrThrow();
        long legacyMs = (System.nanoTime() - t1) / 1_000_000L;

        assertEquals(count, decodedLegacy.getChunkUnloadTimes().size());
        assertTrue(legacyMs < 2000L, "100k legacy CompoundTag decode took " + legacyMs + " ms (must stay O(n) < 2000 ms)");
    }
}
