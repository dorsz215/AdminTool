package com.dorsz.admintool.client;

import com.dorsz.admintool.AdminAction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Form for one action: one text field per placeholder, then Execute / Back.
 * Required arguments must be filled in; optional arguments ([optarg:...])
 * may be left empty and are then omitted from the sent command.
 */
public class ArgumentFormScreen extends Screen {
    private final Screen parent;
    private final AdminAction action;
    private final List<AdminAction.Argument> arguments;
    private final List<EditBox> fields = new ArrayList<>();

    public ArgumentFormScreen(Screen parent, AdminAction action) {
        super(Component.literal(action.name));
        this.parent = parent;
        this.action = action;
        this.arguments = action.arguments();
    }

    @Override
    protected void init() {
        // Keep values typed so far when the window is resized (init() runs
        // again then), but drop the old field widgets themselves — without
        // clearing the list, old empty fields would stay in front of the
        // new ones and Execute would read the stale values.
        List<String> previousValues = new ArrayList<>();
        for (EditBox field : fields) {
            previousValues.add(field.getValue());
        }
        fields.clear();

        int centerX = width / 2;
        int y = 62;
        for (int i = 0; i < arguments.size(); i++) {
            AdminAction.Argument arg = arguments.get(i);
            String label = arg.optional() ? arg.name() + " (opcjonalny)" : arg.name();
            EditBox field = new EditBox(font, centerX - 150, y, 300, 20, Component.literal(label));
            field.setMaxLength(128);
            if (i < previousValues.size()) {
                field.setValue(previousValues.get(i));
            }
            fields.add(field);
            addRenderableWidget(field);
            y += 32;
        }
        if (fields.isEmpty()) {
            y += 10;
        }

        addRenderableWidget(Button.builder(Component.literal("Wykonaj"), button -> {
                    // Block execution while a required argument is empty,
                    // and highlight the empty required fields in red.
                    boolean missingRequired = false;
                    for (int i = 0; i < arguments.size(); i++) {
                        EditBox field = fields.get(i);
                        field.setTextColor(0xFFE0E0E0);
                        if (!arguments.get(i).optional() && field.getValue().isBlank()) {
                            field.setTextColor(0xFFFF5555);
                            missingRequired = true;
                        }
                    }
                    if (missingRequired) {
                        for (int i = 0; i < arguments.size(); i++) {
                            if (!arguments.get(i).optional() && fields.get(i).getValue().isBlank()) {
                                setFocused(fields.get(i));
                                break;
                            }
                        }
                        return;
                    }
                    List<String> values = new ArrayList<>();
                    for (EditBox field : fields) {
                        values.add(field.getValue());
                    }
                    String command = action.buildCommand(values);
                    if (command.isBlank()) {
                        return;
                    }
                    Minecraft.getInstance().setScreenAndShow(null);
                    AdminToolClient.executeAsPlayer(command);
                })
                .bounds(centerX - 100, y + 8, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Wróć"),
                        button -> Minecraft.getInstance().setScreenAndShow(parent))
                .bounds(centerX - 100, y + 34, 200, 20).build());

        if (!fields.isEmpty()) {
            setFocused(fields.get(0));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(font, title, width / 2, 24, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal(action.template), width / 2, 40, 0xFFAAAAAA);
        int y = 62;
        for (AdminAction.Argument arg : arguments) {
            String label = arg.optional() ? arg.name() + " (opcjonalny):" : arg.name() + ":";
            graphics.text(font, Component.literal(label), width / 2 - 150, y - 11, 0xFFFFFFFF, false);
            y += 32;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
