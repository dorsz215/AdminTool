package com.dorsz.admintool.client;

import com.dorsz.admintool.AdminAction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Screen for adding a new action: name + command template.
 * Placeholders in the template:
 * <ul>
 *   <li>{@code [arg:name]} or {@code [argument:name]} — required argument</li>
 *   <li>{@code [optarg:name]} — optional argument, omitted when left empty</li>
 * </ul>
 * Plain words and numbers (e.g. the {@code 1} in
 * {@code give [arg:gracz] [arg:item] 1 [optarg:json]}) stay unchanged.
 */
public class AddActionScreen extends Screen {
    private final Screen parent;
    private EditBox nameField;
    private EditBox templateField;
    private EditBox argNameField;

    public AddActionScreen(Screen parent) {
        super(Component.literal("Dodaj akcję"));
        this.parent = parent;
    }

    /** Appends a placeholder of the given kind to the template field. */
    private void appendArgument(String kind) {
        String argName = argNameField.getValue().trim();
        if (argName.isEmpty()) {
            argName = "arg" + (AdminAction.argumentNames(templateField.getValue()).size() + 1);
        }
        String placeholder = "[" + kind + ":" + argName + "]";
        String current = templateField.getValue();
        templateField.setValue(current.isEmpty() ? placeholder : current + " " + placeholder);
        argNameField.setValue("");
        setFocused(templateField);
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        nameField = new EditBox(font, centerX - 150, 70, 300, 20, Component.literal("Nazwa akcji"));
        nameField.setMaxLength(64);
        addRenderableWidget(nameField);

        templateField = new EditBox(font, centerX - 150, 116, 300, 20,
                Component.literal("np. give [arg:gracz] [arg:item] 1 [optarg:json]"));
        templateField.setMaxLength(256);
        addRenderableWidget(templateField);

        argNameField = new EditBox(font, centerX - 150, 162, 300, 20, Component.literal("nazwa argumentu"));
        argNameField.setMaxLength(32);
        addRenderableWidget(argNameField);

        addRenderableWidget(Button.builder(Component.literal("Dodaj argument"),
                        button -> appendArgument("argument"))
                .bounds(centerX - 150, 188, 145, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Dodaj opcjonalny argument"),
                        button -> appendArgument("optarg"))
                .bounds(centerX + 5, 188, 145, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Zapisz"), button -> {
                    String name = nameField.getValue().trim();
                    String template = templateField.getValue().trim();
                    if (name.isEmpty() || template.isEmpty()) {
                        return;
                    }
                    AdminToolClient.STORE.add(new AdminAction(name, template));
                    AdminToolClient.STORE.save();
                    Minecraft.getInstance().setScreenAndShow(new AdminToolScreen());
                })
                .bounds(centerX - 100, 220, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Wróć"),
                        button -> Minecraft.getInstance().setScreenAndShow(parent))
                .bounds(centerX - 100, 246, 200, 20).build());

        setFocused(nameField);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(font, title, width / 2, 24, 0xFFFFFFFF);
        graphics.text(font, Component.literal("Nazwa:"), width / 2 - 150, 58, 0xFFFFFFFF, false);
        graphics.text(font, Component.literal("Komenda (szablon):"), width / 2 - 150, 104, 0xFFFFFFFF, false);
        graphics.text(font, Component.literal("Nowy argument:"), width / 2 - 150, 150, 0xFFFFFFFF, false);
        graphics.centeredText(font,
                Component.literal("[arg:nazwa] = wymagany, [optarg:nazwa] = opcjonalny"),
                width / 2, 276, 0xFFAAAAAA);
        graphics.centeredText(font,
                Component.literal("np. give [arg:gracz] [arg:item] 1 [optarg:json]"),
                width / 2, 290, 0xFFAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
