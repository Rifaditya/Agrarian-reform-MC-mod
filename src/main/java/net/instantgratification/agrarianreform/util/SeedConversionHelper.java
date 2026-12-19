package net.instantgratification.agrarianreform.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * SeedConversionHelper: Pure guards for seed-to-grass dirt conversion (MC 1.20.1).
 *
 * Keeps fluid-submersion and blacklist tag checks decoupled from the Fabric
 * entrypoint so headless tests can exercise real production logic.
 */
public final class SeedConversionHelper {

    private SeedConversionHelper() {
    }

    public static boolean isEligibleSeed(boolean isChickenFood, boolean isBlacklisted) {
        return isChickenFood && !isBlacklisted;
    }

    public static boolean isEligibleGrassSeed(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return isEligibleSeed(isChickenFood(stack), stack.is(AgrarianTags.GRASS_SEED_BLACKLIST));
    }

    public static boolean isChickenFood(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.is(AgrarianTags.CHICKEN_FOOD)
                || stack.is(AgrarianTags.C_SEEDS)
                || stack.is(ItemTags.VILLAGER_PLANTABLE_SEEDS)
                || stack.is(Items.WHEAT_SEEDS)
                || stack.is(Items.MELON_SEEDS)
                || stack.is(Items.PUMPKIN_SEEDS)
                || stack.is(Items.BEETROOT_SEEDS)
                || stack.is(Items.TORCHFLOWER_SEEDS)
                || stack.is(Items.PITCHER_POD);
    }

    public static boolean isSubmergedForGrassGrowth(boolean fluidAtPos, boolean fluidAbove, boolean fluidAtClickedFace) {
        return fluidAtPos || fluidAbove || fluidAtClickedFace;
    }

    public static boolean isSubmergedForGrassGrowth(BlockGetter level, BlockPos pos, Direction clickedFace) {
        if (level == null || pos == null) {
            return false;
        }
        if (!level.getFluidState(pos).isEmpty()) {
            return true;
        }
        if (!level.getFluidState(pos.above()).isEmpty()) {
            return true;
        }
        return clickedFace != null && clickedFace != Direction.UP
                && !level.getFluidState(pos.relative(clickedFace)).isEmpty();
    }

    public static boolean canConvertDirtToGrass(
            BlockState state,
            ItemStack stack,
            BlockGetter level,
            BlockPos pos,
            Direction clickedFace
    ) {
        if (clickedFace == Direction.DOWN || state == null || !state.is(Blocks.DIRT)) {
            return false;
        }
        if (!isEligibleGrassSeed(stack)) {
            return false;
        }
        return !isSubmergedForGrassGrowth(level, pos, clickedFace);
    }
}
