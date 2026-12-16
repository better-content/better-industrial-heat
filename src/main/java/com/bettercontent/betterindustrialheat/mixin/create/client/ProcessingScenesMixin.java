package com.bettercontent.betterindustrialheat.mixin.create.client;

import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Keep the animations and output filters, using two valid 3x3 steps instead of metal sizing. */
@Mixin(targets = "com.simibubi.create.infrastructure.ponder.scenes.ProcessingScenes", remap = false)
abstract class ProcessingScenesMixin {
    @Redirect(method = "basin", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/ItemEntry;asStack()Lnet/minecraft/world/item/ItemStack;"), require = 1)
    private static ItemStack heatSync$iceInput(ItemEntry<?> entry) {
        return new ItemStack(Items.ICE);
    }

    @ModifyArg(method = {"basin", "compacting"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;<init>(Lnet/minecraft/world/level/ItemLike;)V"), index = 0, require = 4)
    private static ItemLike heatSync$iceCompacting(ItemLike item) {
        if (item == Items.COPPER_INGOT) return Items.PACKED_ICE;
        if (item == Items.COPPER_BLOCK) return Items.BLUE_ICE;
        return item;
    }
}
