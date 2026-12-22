package com.eternalfurnace.mixin;

import com.eternalfurnace.EternalFurnaceConfig;
import com.eternalfurnace.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Injects into AbstractFurnaceBlockEntity.serverTick to implement Hellfire Netherrack behaviour:
 * - Only affects vanilla Furnace (not Blast Furnace or Smoker).
 * - Existing vanilla fuel burns normally and is never shortened by Hellfire Netherrack.
 * - Once vanilla fuel runs out, Hellfire keeps litTime positive while the current recipe can be
 *   smelted, and slows it down by the configured factor (1.8 by default).
 */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class FurnaceBlockEntityMixin {

    /**
     * litDuration while Hellfire is the heat source. No vanilla fuel burns for a single tick, so it
     * doubles as a marker, and litTime / litDuration = 1 / 1 draws a full flame in the GUI.
     */
    private static final int HELLFIRE_BURN_TICKS = 1;

    /**
     * Runs after vanilla has captured its previous lit state and decremented litTime, but before it
     * reads the furnace inventory. This lets vanilla's own end-of-tick comparison update LIT.
     */
    @Inject(
            method = "serverTick",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;items:Lnet/minecraft/core/NonNullList;",
                    opcode = Opcodes.GETFIELD,
                    ordinal = 0
            )
    )
    private static void eternalfurnace$applyHellfireAfterFuelTick(
            Level level, BlockPos pos, BlockState state,
            AbstractFurnaceBlockEntity blockEntity, CallbackInfo ci) {

        // Match the exact vanilla block entity type, not subclasses used by other mods.
        if (blockEntity.getType() != BlockEntityType.FURNACE) return;

        AbstractFurnaceAccessor accessor = (AbstractFurnaceAccessor) blockEntity;

        // At this injection point vanilla has already reduced litTime by one. A positive value is
        // therefore genuine remaining fuel and must not be shortened or replaced.
        if (accessor.getLitTime() > 0) return;

        boolean hasHellfire = level.getBlockState(pos.below()).is(ModBlocks.HELLFIRE_NETHERRACK.get());
        boolean marked = accessor.getLitDuration() == HELLFIRE_BURN_TICKS;
        // litDuration is not saved with the chunk; a still-lit block covers the tick after loading.
        if (!hasHellfire && !marked && !state.getValue(AbstractFurnaceBlock.LIT)) return;

        AbstractCookingRecipe recipe = blockEntity.getItem(0).isEmpty()
                ? null
                : accessor.getQuickCheck().getRecipeFor(blockEntity, level).orElse(null);

        if (hasHellfire) {
            // Like ordinary fuel, never burn for an input that can't be smelted or a full output.
            if (recipe == null || !accessor.invokeCanBurn(level.registryAccess(), recipe,
                    accessor.getFurnaceItems(), blockEntity.getMaxStackSize())) return;

            // One tick is enough because vanilla's decrement has already happened this tick.
            accessor.setLitTime(HELLFIRE_BURN_TICKS);
            accessor.setLitDuration(HELLFIRE_BURN_TICKS);
            changeCookingTime(accessor, EternalFurnaceConfig.slowCookTime(normalCookTime(recipe)));
            return;
        }

        // Restore vanilla timing when Hellfire is removed. Rescaling progress prevents a progress
        // value above the shorter vanilla total, which would otherwise never finish because vanilla
        // completes a recipe only when progress == total.
        if (recipe != null) {
            int normalCookTime = normalCookTime(recipe);
            if (marked || accessor.getCookingTotalTime() == EternalFurnaceConfig.slowCookTime(normalCookTime)) {
                changeCookingTime(accessor, normalCookTime);
            }
        }
        if (marked) accessor.setLitDuration(0);
    }

    private static int normalCookTime(AbstractCookingRecipe recipe) {
        return Math.max(1, recipe.getCookingTime());
    }

    private static void changeCookingTime(AbstractFurnaceAccessor accessor, int newTotalTime) {
        int oldTotalTime = accessor.getCookingTotalTime();
        if (oldTotalTime == newTotalTime) return;

        int oldProgress = Math.max(0, accessor.getCookingProgress());
        int newProgress = 0;
        if (oldTotalTime > 0 && oldProgress > 0) {
            long proportionalProgress = (long) oldProgress * newTotalTime / oldTotalTime;
            newProgress = (int) Math.min(newTotalTime - 1L, proportionalProgress);
        }

        accessor.setCookingProgress(newProgress);
        accessor.setCookingTotalTime(newTotalTime);
    }
}
