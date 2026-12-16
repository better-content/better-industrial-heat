package com.bettercontent.betterindustrialheat.mixin.create.client;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.simibubi.create.infrastructure.ponder.scenes.SteamScenes", remap = false)
abstract class SteamScenesMixin {
    @Inject(method = {"engine", "whistle"}, at = @At("HEAD"), require = 2)
    private static void heatSync$activeBoiler(SceneBuilder scene, SceneBuildingUtil util, CallbackInfo ci) {
        scene.world().modifyBlocks(util.select().layer(1), state -> state.is(Blocks.CAMPFIRE)
            ? AllBlocks.BLAZE_BURNER.getDefaultState().setValue(BlazeBurnerBlock.HEAT_LEVEL,
                BlazeBurnerBlock.HeatLevel.KINDLED) : state, false);
    }
}
