package net.liukrast.blocknet.network;

import io.netty.buffer.ByteBuf;
import net.liukrast.blocknet.BlockNetConstants;
import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.liukrast.blocknet.api.setting.BlockNetSettings;
import net.liukrast.blocknet.client.SettingsSession;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class BlockNetNetworking {
    private static final int NOT_AN_ANSWER = -1;

    private BlockNetNetworking() {}

    public record Update(BlockPos pos, String key, Tag value, int sequence) implements CustomPacketPayload {
        public static final Type<Update> TYPE = new Type<>(BlockNetConstants.id("update"));
        public static final StreamCodec<ByteBuf, Update> CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Update::pos,
                ByteBufCodecs.stringUtf8(BlockNetSettings.MAX_KEY_LENGTH), Update::key,
                ByteBufCodecs.TAG, Update::value,
                ByteBufCodecs.VAR_INT, Update::sequence,
                Update::new);

        @Override
        public Type<Update> type() {
            return TYPE;
        }
    }

    public record State(BlockPos pos, boolean open, CompoundTag values, List<String> editable, int sequence) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(BlockNetConstants.id("state"));
        public static final StreamCodec<ByteBuf, State> CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, State::pos,
                ByteBufCodecs.BOOL, State::open,
                ByteBufCodecs.COMPOUND_TAG, State::values,
                ByteBufCodecs.stringUtf8(BlockNetSettings.MAX_KEY_LENGTH).apply(ByteBufCodecs.list()), State::editable,
                ByteBufCodecs.VAR_INT, State::sequence,
                State::new);

        @Override
        public Type<State> type() {
            return TYPE;
        }
    }

    public record Denied(BlockPos pos) implements CustomPacketPayload {
        public static final Type<Denied> TYPE = new Type<>(BlockNetConstants.id("denied"));
        public static final StreamCodec<ByteBuf, Denied> CODEC = BlockPos.STREAM_CODEC.map(Denied::new, Denied::pos);

        @Override
        public Type<Denied> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(Update.TYPE, Update.CODEC, BlockNetNetworking::onUpdate);
        registrar.playToClient(State.TYPE, State.CODEC, (payload, context) -> SettingsSession.onState(payload));
        registrar.playToClient(Denied.TYPE, Denied.CODEC, (payload, context) -> SettingsSession.onDenied(payload));
    }

    public static boolean canUse(Player player, BlockNetConfigurable configurable) {
        return configurable.canReach(player) && player.isHolding(configurable::allowsConfigMenu);
    }

    public static boolean open(ServerPlayer player, BlockPos pos) {
        BlockNetConfigurable configurable = find(player, pos);
        if (configurable == null) return false;
        PacketDistributor.sendToPlayer(player, stateFor(player, pos, configurable, true, NOT_AN_ANSWER));
        return true;
    }

    private static void onUpdate(Update payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        BlockPos pos = payload.pos();
        BlockNetConfigurable configurable = find(player, pos);
        if (configurable != null && configurable.canConfigure(player)
                && configurable.getSettings().applyFromClient(player, payload.key(), payload.value(), player.registryAccess())) {
            configurable.onSettingsChanged();
            for (ServerPlayer other : player.serverLevel().getChunkSource().chunkMap.getPlayers(new ChunkPos(pos), false)) {
                if (other != player) refresh(other, pos, NOT_AN_ANSWER);
            }
        }
        refresh(player, pos, payload.sequence());
    }

    private static void refresh(ServerPlayer player, BlockPos pos, int sequence) {
        BlockNetConfigurable configurable = find(player, pos);
        PacketDistributor.sendToPlayer(player, configurable == null ? new Denied(pos) : stateFor(player, pos, configurable, false, sequence));
    }

    private static State stateFor(ServerPlayer player, BlockPos pos, BlockNetConfigurable configurable, boolean open, int sequence) {
        CompoundTag values = configurable.getSettings().valuesFor(player, player.registryAccess());
        List<String> editable = new ArrayList<>();
        if (configurable.canConfigure(player)) {
            configurable.getSettings().all().forEach((key, setting) -> {
                if (values.contains(key) && setting.canEdit(player)) editable.add(key);
            });
        }
        return new State(pos, open, values, editable, sequence);
    }

    private static @Nullable BlockNetConfigurable find(ServerPlayer player, BlockPos pos) {
        return player.level().isLoaded(pos)
                && player.level().getBlockEntity(pos) instanceof BlockNetConfigurable configurable
                && canUse(player, configurable)
                && configurable.canOpenScreen(player) ? configurable : null;
    }
}
