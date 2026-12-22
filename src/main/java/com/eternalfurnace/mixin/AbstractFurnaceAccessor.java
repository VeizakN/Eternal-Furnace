package com.eternalfurnace.mixin;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractFurnaceBlockEntity.class)
public interface AbstractFurnaceAccessor {

    @Accessor("litTime")
    int getLitTime();

    @Accessor("litTime")
    void setLitTime(int value);

    @Accessor("litDuration")
    int getLitDuration();

    @Accessor("litDuration")
    void setLitDuration(int value);

    @Accessor("cookingProgress")
    int getCookingProgress();

    @Accessor("cookingProgress")
    void setCookingProgress(int value);

    @Accessor("cookingTotalTime")
    int getCookingTotalTime();

    @Accessor("cookingTotalTime")
    void setCookingTotalTime(int value);

    @Accessor("items")
    NonNullList<ItemStack> getFurnaceItems();

    /** The furnace's own recipe cache, so Hellfire never adds a full recipe search per tick. */
    @Accessor("quickCheck")
    RecipeManager.CachedCheck<Container, ? extends AbstractCookingRecipe> getQuickCheck();

    @Invoker("canBurn")
    boolean invokeCanBurn(RegistryAccess registryAccess, Recipe<?> recipe, NonNullList<ItemStack> items, int maxStackSize);
}
