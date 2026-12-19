package net.instantgratification.agrarianreform.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * SeedConversionHelper: Pure guards for seed-to-grass dirt conversion.
 *
 * Keeps fluid-submersion and blacklist tag checks decoupled from the Fabric
 * entrypoint so headless tests can exercise real production logic.
 *
 * Verified against: BlockGetter.java, FluidState.java (26.3)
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
        return stack != null && !stack.isEmpty() && stack.is(ItemTags.CHICKEN_FOOD);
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
