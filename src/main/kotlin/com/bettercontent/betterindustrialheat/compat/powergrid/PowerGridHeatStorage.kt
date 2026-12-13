package com.bettercontent.betterindustrialheat.compat.powergrid

import com.bettercontent.betterindustrialheat.HeatSyncConfig
import com.bettercontent.betterindustrialheat.api.IHeatStorage
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour
import net.minecraft.core.Direction
import net.minecraft.world.level.block.entity.BlockEntity
import org.patryk3211.powergrid.electricity.base.ThermalBehaviour
import kotlin.math.min

class PowerGridHeatStorage(private val blockEntity: BlockEntity) : IHeatStorage {
    private fun thermal(): ThermalBehaviour? {
        val level = blockEntity.level ?: return null
        val pos = blockEntity.blockPos
        if (blockEntity.isRemoved || !level.isLoaded(pos) || level.getBlockEntity(pos) !== blockEntity) return null
        return BlockEntityBehaviour.get(blockEntity, ThermalBehaviour.TYPE)
    }

    override fun getHeat(): Float = thermal()?.let(::mappedHeat) ?: HeatSyncConfig.powerGridAmbientHeat().toFloat()

    private fun mappedHeat(thermal: ThermalBehaviour): Float {
        return PowerGridHeatMappingMath.temperatureToHeat(
            temperatureC = thermal.temperature,
            ambientTemperatureC = HeatSyncConfig.powerGridAmbientTemperature(),
            ambientHeat = HeatSyncConfig.powerGridAmbientHeat(),
            heatPerDegreeC = HeatSyncConfig.powerGridHeatPerDegree(),
            minHeat = HeatSyncConfig.pipeMinHeat(),
            maxHeat = getMaxHeat().toDouble()
        )
    }

    override fun getMaxHeat(): Float = HeatSyncConfig.powerGridMaxHeat().toFloat()

    override fun getThermalCapacity(): Float = getMaxHeat()

    override fun getThermalResistance(): Float = 1.0f

    override fun canConnect(side: Direction?): Boolean = thermal() != null

    override fun canAdd(side: Direction?): Boolean = canConnect(side)

    override fun canExtract(side: Direction?): Boolean = canConnect(side)

    override fun addHeat(amount: Float, simulate: Boolean): Float = transfer(amount, simulate, adding = true)

    override fun extractHeat(amount: Float, simulate: Boolean): Float = transfer(amount, simulate, adding = false)

    private fun transfer(amount: Float, simulate: Boolean, adding: Boolean): Float {
        if (!amount.isFinite() || amount <= 0f) return 0f
        val thermal = thermal() ?: return 0f
        val heat = mappedHeat(thermal)
        val available = if (adding) getMaxHeat() - heat else heat - HeatSyncConfig.pipeMinHeat().toFloat()
        val moved = min(amount, available.coerceAtLeast(0f))
        val next = PowerGridHeatMappingMath.applyHeatDelta(
            thermal.temperature, if (adding) moved else -moved, HeatSyncConfig.powerGridHeatPerDegree()
        )
        if (!next.isFinite() || next == thermal.temperature) return 0f
        if (!simulate) {
            thermal.temperature = next
            changed()
        }
        return moved
    }

    override fun setHeat(heat: Float) {
        val thermal = thermal() ?: return
        val clampedHeat = heat.coerceIn(HeatSyncConfig.pipeMinHeat().toFloat(), getMaxHeat())
        thermal.temperature = PowerGridHeatMappingMath.heatToTemperature(
            heat = clampedHeat,
            ambientTemperatureC = HeatSyncConfig.powerGridAmbientTemperature(),
            ambientHeat = HeatSyncConfig.powerGridAmbientHeat(),
            heatPerDegreeC = HeatSyncConfig.powerGridHeatPerDegree()
        )
        changed()
    }

    private fun changed() {
        blockEntity.setChanged()
        blockEntity.level?.sendBlockUpdated(blockEntity.blockPos, blockEntity.blockState, blockEntity.blockState, 3)
    }
}
