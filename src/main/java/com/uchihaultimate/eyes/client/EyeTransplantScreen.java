package com.uchihaultimate.eyes.client;

import com.uchihaultimate.eyes.ClientEyeCache;
import com.uchihaultimate.eyes.Eye;
import com.uchihaultimate.eyes.EyeItems;
import com.uchihaultimate.eyes.EyeSide;
import com.uchihaultimate.eyes.EyeType;
import com.uchihaultimate.core.EyeData;
import com.uchihaultimate.network.InstallEyePacket;
import com.uchihaultimate.network.UUNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** Interface de transplante: mostra os dois olhos e permite instalar/substituir o olho segurado. */
public class EyeTransplantScreen extends Screen {
    private static final int W = 300;
    private static final int H = 190;

    private final InteractionHand hand;
    private final Eye held;
    private int left;
    private int top;

    public EyeTransplantScreen(InteractionHand hand) {
        super(Component.translatable("screen.uchiha_ultimate.transplant"));
        this.hand = hand;
        Minecraft mc = Minecraft.getInstance();
        this.held = mc.player == null ? null : EyeItems.describe(mc.player.getItemInHand(hand));
    }

    private EyeData eyes() {
        Minecraft mc = Minecraft.getInstance();
        EyeData eyes = mc.player == null ? null : ClientEyeCache.get(mc.player.getUUID());
        return eyes == null ? new EyeData() : eyes;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        if (held == null) return;
        EyeData eyes = eyes();
        for (EyeSide side : EyeSide.values()) {
            Eye current = eyes.get(side);
            boolean same = current.type != EyeType.REMOVED && current.equals(held);
            String key = current.type == EyeType.REMOVED ? "screen.uchiha_ultimate.install" : "screen.uchiha_ultimate.replace";
            int bx = side == EyeSide.LEFT ? left + 16 : left + W - 16 - 124;
            Button button = Button.builder(Component.translatable(key), b -> {
                UUNetwork.CH.sendToServer(new InstallEyePacket(hand == InteractionHand.OFF_HAND, side == EyeSide.RIGHT));
                onClose();
            }).bounds(bx, top + H - 34, 124, 20).build();
            button.active = !same;
            addRenderableWidget(button);
        }
    }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || EyeItems.describe(mc.player.getItemInHand(hand)) == null) onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF050505);
        g.fill(left, top, left + W, top + H, 0xFF14090B);
        g.fill(left, top, left + W, top + 22, 0xFF3A0A0E);
        g.fill(left + 6, top + 24, left + W - 6, top + 25, 0xFF7A1A22);
        g.drawCenteredString(font, title, left + W / 2, top + 7, 0xFFE6D2D2);

        if (held != null) {
            ItemStack stack = minecraft.player.getItemInHand(hand);
            g.drawCenteredString(font, Component.translatable("screen.uchiha_ultimate.holding", stack.getHoverName()), left + W / 2, top + 30, 0xFFC8B4B4);
            g.renderItem(stack, left + W / 2 - 8, top + 42);
        }

        EyeData eyes = eyes();
        for (EyeSide side : EyeSide.values()) {
            Eye eye = eyes.get(side);
            int cx = side == EyeSide.LEFT ? left + 16 + 62 : left + W - 16 - 62;
            int cy = top + 98;
            EyePainter.drawEye(g, cx, cy, 26, 16, eye.type);
            g.drawCenteredString(font, Component.translatable("eye_side.uchiha_ultimate." + side.id), cx, top + 68, 0xFFE6D2D2);
            g.drawCenteredString(font, Component.translatable("eye.uchiha_ultimate." + eye.type.id), cx, top + 124, 0xFFB89898);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}
