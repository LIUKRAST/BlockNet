package net.liukrast.blocknet.network;

import io.netty.buffer.ByteBuf;
import net.liukrast.blocknet.BlockNetConstants;
import net.liukrast.blocknet.api.BlockNetAccess;
import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.liukrast.blocknet.api.BlockNetTarget;
import net.liukrast.blocknet.api.setting.BlockNetSettings;
import net.liukrast.blocknet.platform.Services;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The packets of the settings screen. The server remembers the screen open for each player, with the way it was
 * reached: changes are accepted only for that screen, and only while the way is still valid.
 */
public final class BlockNetNetworking {
    /**
     * The version of the packets, checked by NeoForge when a player joins.
     */
    public static final String PROTOCOL = "2";

    private static final int NOT_AN_ANSWER = -1;
    private static final Map<UUID, Open> OPEN = new HashMap<>();
    private static int nextSession;

    private BlockNetNetworking() {}

    /**
     * A screen open on the server.
     */
    private record Open(int session, BlockNetTarget target, BlockNetConfigurable configurable, BlockNetAccess access) {}

    public record Update(int session, String key, Tag value, int sequence) implements CustomPacketPayload {
        public static final Type<Update> TYPE = new Type<>(BlockNetConstants.id("update"));
        public static final StreamCodec<ByteBuf, Update> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Update::session,
                ByteBufCodecs.stringUtf8(BlockNetSettings.MAX_KEY_LENGTH), Update::key,
                ByteBufCodecs.TAG, Update::value,
                ByteBufCodecs.VAR_INT, Update::sequence,
                Update::new);

        @Override
        public Type<Update> type() {
            return TYPE;
        }
    }

    public record Close(int session) implements CustomPacketPayload {
        public static final Type<Close> TYPE = new Type<>(BlockNetConstants.id("close"));
        public static final StreamCodec<ByteBuf, Close> CODEC = ByteBufCodecs.VAR_INT.map(Close::new, Close::session);

        @Override
        public Type<Close> type() {
            return TYPE;
        }
    }

    public record State(int session, BlockNetTarget target, boolean open, CompoundTag values, List<String> editable, int sequence)
            implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(BlockNetConstants.id("state"));
        public static final StreamCodec<ByteBuf, State> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, State::session,
                BlockNetTarget.STREAM_CODEC, State::target,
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

    public record Denied(int session) implements CustomPacketPayload {
        public static final Type<Denied> TYPE = new Type<>(BlockNetConstants.id("denied"));
        public static final StreamCodec<ByteBuf, Denied> CODEC = ByteBufCodecs.VAR_INT.map(Denied::new, Denied::session);

        @Override
        public Type<Denied> type() {
            return TYPE;
        }
    }

    public static boolean open(ServerPlayer player, BlockNetTarget target, BlockNetAccess access) {
        BlockNetConfigurable configurable = target.find(player.level());
        if (configurable == null || !canUse(player, configurable, access)) return false;
        Open open = new Open(nextSession++, target, configurable, access);
        OPEN.put(player.getUUID(), open);
        Services.PLATFORM.sendToPlayer(player, stateFor(player, open, true, NOT_AN_ANSWER));
        return true;
    }

    public static void close(ServerPlayer player) {
        Open open = OPEN.remove(player.getUUID());
        if (open != null) Services.PLATFORM.sendToPlayer(player, new Denied(open.session));
    }

    /**
     * Closes the screens that can't be used anymore. Called each tick for each player.
     */
    public static void tick(ServerPlayer player) {
        Open open = OPEN.get(player.getUUID());
        if (open != null && !isValid(player, open)) close(player);
    }

    public static void loggedOut(UUID player) {
        OPEN.remove(player);
    }

    private static boolean canUse(ServerPlayer player, BlockNetConfigurable configurable, BlockNetAccess access) {
        return access.isValid(player, configurable) && configurable.canOpenScreen(player);
    }

    private static boolean isValid(ServerPlayer player, Open open) {
        // A new instance means the block was replaced: the client shows settings that don't exist anymore
        return open.target.find(player.level()) == open.configurable && canUse(player, open.configurable, open.access);
    }

    public static void onUpdate(Update payload, ServerPlayer player) {
        Open open = OPEN.get(player.getUUID());
        if (open == null || open.session != payload.session) {
            Services.PLATFORM.sendToPlayer(player, new Denied(payload.session));
            return;
        }
        if (!isValid(player, open)) {
            close(player);
            return;
        }
        BlockNetConfigurable configurable = open.configurable;
        if (configurable.canConfigure(player)
                && configurable.getSettings().applyFromClient(player, payload.key(), payload.value(), player.registryAccess())) {
            configurable.onSettingsChanged();
            for (ServerPlayer other : player.level().getServer().getPlayerList().getPlayers()) {
                Open shown = other == player ? null : OPEN.get(other.getUUID());
                if (shown != null && shown.target.equals(open.target)) refresh(other, shown, NOT_AN_ANSWER);
            }
        }
        refresh(player, open, payload.sequence());
    }

    public static void onClose(Close payload, ServerPlayer player) {
        Open open = OPEN.get(player.getUUID());
        if (open != null && open.session == payload.session) OPEN.remove(player.getUUID());
    }

    private static void refresh(ServerPlayer player, Open open, int sequence) {
        if (isValid(player, open)) Services.PLATFORM.sendToPlayer(player, stateFor(player, open, false, sequence));
        else close(player);
    }

    private static State stateFor(ServerPlayer player, Open open, boolean opening, int sequence) {
        BlockNetSettings settings = open.configurable.getSettings();
        CompoundTag values = settings.valuesFor(player, player.registryAccess());
        List<String> editable = new ArrayList<>();
        if (open.configurable.canConfigure(player)) {
            settings.all().forEach((key, setting) -> {
                if (values.contains(key) && setting.canEdit(player)) editable.add(key);
            });
        }
        return new State(open.session, open.target, opening, values, editable, sequence);
    }


    public static @Nullable BlockNetTarget openTarget(ServerPlayer player) {
        Open open = OPEN.get(player.getUUID());
        return open == null ? null : open.target;
    }
}
