package com.bettercontent.betterindustrialheat.mixin.create.client;

import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.simibubi.create.infrastructure.ponder.scenes.fluid.HosePulleyScenes", remap = false)
abstract class HosePulleyScenesMixin {
    @Inject(method = "infinite", at = @At("RETURN"), require = 1)
    private static void heatSync$finitePool(SceneBuilder scene, SceneBuildingUtil util, CallbackInfo ci) {
        // This schematic has a single layer of water at y=0, with the hose at (1, 2).
        for (int x = 4; x >= 0; x--) {
            scene.world().setBlocks(util.select().fromTo(x, 0, 0, x, 0, 4), Blocks.AIR.defaultBlockState(), false);
            scene.idle(6);
        }
        scene.idle(30);
    }
}
