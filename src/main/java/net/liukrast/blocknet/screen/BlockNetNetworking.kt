package net.liukrast.blocknet.screen

import net.liukrast.blocknet.setting.BlockNetConfigurable
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.neoforged.neoforge.server.ServerLifecycleHooks
import net.swzo.brass.ui.kit.net.BrassActionContext
import net.swzo.brass.ui.kit.net.BrassActionResult
import net.swzo.brass.ui.kit.net.BrassActionSet
import net.swzo.brass.ui.kit.net.BrassActions
import net.swzo.brass.ui.kit.net.brassAction
import net.swzo.brass.ui.kit.net.err
import net.swzo.brass.ui.kit.net.ok
import java.util.*

data class BlockNetSnapshot(val values: Map<String, Any?>)
data class BlockNetUpdate(val pos: BlockPos, val values: Map<String, Any?>)

private fun withBlockEntity(
    ctx: BrassActionContext,
    pos: BlockPos,
    block: (player: ServerPlayer, be: BlockNetConfigurable) -> BrassActionResult
): BrassActionResult {
    val server = ServerLifecycleHooks.getCurrentServer() ?: return err("server.missing")
    val id = ctx.playerId ?: return err("player.missing")
    val player = server.playerList.getPlayer(UUID.fromString(id)) ?: return err("player.missing")

    val level = player.serverLevel()

    if(player.distanceToSqr(pos.center) > 64) return err("player.too_far")
    if(!level.isLoaded(pos)) return err("level.not_loaded")
    val be = level.getBlockEntity(pos)
    if(be !is BlockNetConfigurable) return err("block.not_configurable")

    if(!player.isHolding(be::allowsConfigMenu)) return err("player.no_wrench")
    return block(player, be)
}

@BrassActionSet
object BlockNetActions : BrassActions {
    val query = brassAction<BlockPos>(
        id = "blocknet.query",
        permission = "blocknet.query",
        minOpLevel = 0
    ) { ctx, pos ->
        withBlockEntity(ctx, pos) {
            _, be -> ok(BlockNetSnapshot(be.getSettings().mapValues { v -> v.value.get() }))
        }
    }

    val update = brassAction<BlockNetUpdate>(
        id = "blocknet.update",
        permission = "blocknet.update",
        minOpLevel = 0
    ) {
        ctx, packet ->
        withBlockEntity(ctx, packet.pos) {
            _, be ->
            if(!be.setSettings(packet.values)) return@withBlockEntity err("block.not_configurable")
            ok()
        }
    }
}