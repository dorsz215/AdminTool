package com.dorsz.admintool.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * Fill screen: opened after V was pressed on two blocks.
 * Shows both points and the selection volume, asks for the block,
 * then sends {@code fill x1 y1 z1 x2 y2 z2 <block>} as the player
 * (via AdminToolClient.executeAsPlayer), so the server checks the
 * player's own permissions. Vanilla /fill allows at most 32768 blocks
 * per command, so a larger selection is refused with an error instead
 * of being sent.
 */
public class FillScreen extends Screen {
    public static final long MAX_FILL_BLOCKS = 32768L;

    private final BlockPos point1;
    private final BlockPos point2;
    private final long volume;
    private final String defaultBlock;
    private EditBox blockField;

    public FillScreen(BlockPos point1, BlockPos point2, String defaultBlock) {
        super(Component.literal("Fill"));
        this.point1 = point1;
        this.point2 = point2;
        this.defaultBlock = defaultBlock == null || defaultBlock.isBlank() ? "minecraft:stone" : defaultBlock;
        long dx = Math.abs((long) point1.getX() - point2.getX()) + 1;
        long dy = Math.abs((long) point1.getY() - point2.getY()) + 1;
        long dz = Math.abs((long) point1.getZ() - point2.getZ()) + 1;
        this.volume = dx * dy * dz;
    }

    private static String posText(BlockPos pos) {
        return pos.getX() + " " + pos.getY() + " " + pos.getZ();
    }

    @Override
    protected void init() {
        int centerX = width / 2;

        // init() runs again on window resize — keep what the player typed.
        String typedBlock = blockField == null ? null : blockField.getValue();
        blockField = new EditBox(font, centerX - 150, 108, 300, 20, Component.literal("Blok"));
        blockField.setMaxLength(128);
        blockField.setValue(typedBlock == null ? defaultBlock : typedBlock);
        addRenderableWidget(blockField);

        addRenderableWidget(Button.builder(Component.literal("Wykonaj fill"), button -> {
                    String block = blockField.getValue().trim();
                    if (block.isEmpty()) {
                        blockField.setTextColor(0xFFFF5555);
                        setFocused(blockField);
                        return;
                    }
                    if (volume > MAX_FILL_BLOCKS) {
                        return;
                    }
                    String command = "fill " + posText(point1) + " " + posText(point2) + " " + block;
                    Minecraft.getInstance().setScreenAndShow(null);
                    AdminToolClient.executeAsPlayer(command);
                })
                .bounds(centerX - 100, 150, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Anuluj"),
                        button -> Minecraft.getInstance().setScreenAndShow(null))
                .bounds(centerX - 100, 176, 200, 20).build());

        setFocused(blockField);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(font, title, width / 2, 24, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Punkt 1: " + posText(point1)), width / 2, 44, 0xFFAAAAAA);
        graphics.centeredText(font, Component.literal("Punkt 2: " + posText(point2)), width / 2, 58, 0xFFAAAAAA);
        graphics.centeredText(font, Component.literal("Bloków w zaznaczeniu: " + volume), width / 2, 72, 0xFFFFFFFF);
        if (volume > MAX_FILL_BLOCKS) {
            graphics.centeredText(font,
                    Component.literal("Za duże zaznaczenie — limit /fill to 32768 bloków"),
                    width / 2, 86, 0xFFFF5555);
        }
        graphics.text(font, Component.literal("Blok:"), width / 2 - 150, 97, 0xFFFFFFFF, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
