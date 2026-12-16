package com.bettercontent.betterindustrialheat.mixin.create.client;

import com.simibubi.create.AllItems;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "com.simibubi.create.infrastructure.ponder.scenes.CrafterScenes", remap = false)
abstract class CrafterScenesMixin {
    @ModifyArg(method = "setup", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;<init>(Lnet/minecraft/world/level/ItemLike;)V"), index = 0, require = 1)
    private static ItemLike heatSync$pistonMetal(ItemLike item) {
        return item == Items.IRON_INGOT ? AllItems.BRASS_INGOT.get() : item;
    }
}
