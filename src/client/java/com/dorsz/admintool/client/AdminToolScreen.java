package com.dorsz.admintool.client;

import com.dorsz.admintool.AdminAction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Main menu: lists the saved actions, with buttons to add or delete one. */
public class AdminToolScreen extends Screen {
    public AdminToolScreen() {
        super(Component.literal("AdminTool"));
    }

    @Override
    protected void init() {
        List<AdminAction> actions = AdminToolClient.STORE.getActions();
        int centerX = width / 2;
        int y = 58;
        for (AdminAction action : actions) {
            String label = action.name;
            String preview = action.template.length() > 40
                    ? action.template.substring(0, 40) + "..."
                    : action.template;
            Button actionButton = Button.builder(Component.literal(label + "  —  " + preview),
                            button -> Minecraft.getInstance().setScreenAndShow(
                                    new ArgumentFormScreen(this, action)))
                    .bounds(centerX - 150, y, 280, 20).build();
            addRenderableWidget(actionButton);
            Button deleteButton = Button.builder(Component.literal("X"),
                            button -> {
                                AdminToolClient.STORE.remove(action);
                                AdminToolClient.STORE.save();
                                Minecraft.getInstance().setScreenAndShow(new AdminToolScreen());
                            })
                    .bounds(centerX + 136, y, 20, 20).build();
            addRenderableWidget(deleteButton);
            y += 26;
        }

        addRenderableWidget(Button.builder(Component.literal("Dodaj akcję"),
                        button -> Minecraft.getInstance().setScreenAndShow(new AddActionScreen(this)))
                .bounds(centerX - 100, y + 8, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Zamknij"),
                        button -> Minecraft.getInstance().setScreenAndShow(null))
                .bounds(centerX - 100, y + 34, 200, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(font, title, width / 2, 24, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Kliknij akcję, żeby wypełnić argumenty"),
                width / 2, 40, 0xFFAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
