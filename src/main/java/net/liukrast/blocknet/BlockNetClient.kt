package net.liukrast.blocknet

import net.liukrast.blocknet.screen.BlockNetScreen
import net.liukrast.blocknet.setting.BlockNetConfigurable
import net.minecraft.client.Minecraft
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.Nameable
import net.neoforged.api.distmarker.Dist
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent

@Mod(value = BlockNetConstants.MOD_ID, dist = [Dist.CLIENT])
class BlockNetClient {
    init {
        NeoForge.EVENT_BUS.addListener(this::useItemOn)
    }

    private fun useItemOn(event: UseItemOnBlockEvent) {
        val level = event.level
        if (!level.isClientSide) return
        val player = event.player ?: return
        val pos = event.pos
        val be = level.getBlockEntity(pos)

        if (be !is BlockNetConfigurable) return
        if (!player.isHolding(be::allowsConfigMenu)) return
        if(!be.canOpenScreen(player)) return

        val displayName = (be as? Nameable)?.displayName ?: level.getBlockState(pos).block.name
        Minecraft.getInstance().setScreen(BlockNetScreen(displayName, pos, be))
        event.cancelWithResult(ItemInteractionResult.SUCCESS)
    }
}