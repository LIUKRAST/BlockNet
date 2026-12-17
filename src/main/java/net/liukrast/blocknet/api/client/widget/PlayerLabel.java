package net.liukrast.blocknet.api.client.widget;

import net.liukrast.blocknet.api.client.BlockNetTheme;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.SkullBlockEntity;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * The face and the name of a player, also when offline.
 */
public class PlayerLabel extends AbstractWidget {
    private static final int FACE = 12;

    private Supplier<PlayerSkin> skin;

    /**
     * Creates a label.
     *
     * @param id the id of the player
     */
    public PlayerLabel(UUID id) {
        super(0, 0, 60, 16, Component.literal(id.toString().substring(0, 8)));
        PlayerSkin fallback = DefaultPlayerSkin.get(id);
        skin = () -> fallback;
        Minecraft minecraft = Minecraft.getInstance();
        var online = minecraft.getConnection() == null ? null : minecraft.getConnection().getPlayerInfo(id);
        if (online != null) show(online.getProfile());
        else SkullBlockEntity.fetchGameProfile(id).thenAcceptAsync(profile -> profile.ifPresent(this::show), minecraft);
    }

    private void show(GameProfile profile) {
        setMessage(Component.literal(profile.getName()));
        skin = Minecraft.getInstance().getSkinManager().lookupInsecure(profile);
    }

    @Override
    protected boolean isValidClickButton(int button) {
        return false;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        PlayerFaceRenderer.draw(graphics, skin.get(), getX(), getY() + (height - FACE) / 2, FACE);
        var font = Minecraft.getInstance().font;
        int from = getX() + FACE + 4;
        if (font.width(getMessage()) <= getRight() - from) graphics.drawString(font, getMessage(), from, getY() + (height - 8) / 2, BlockNetTheme.current().text());
        else renderScrollingString(graphics, font, getMessage(), from, getY(), getRight(), getBottom(), BlockNetTheme.current().text());
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, getMessage());
    }
}
