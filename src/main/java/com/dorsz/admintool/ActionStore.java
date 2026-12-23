package com.dorsz.admintool;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Persists the saved actions to config/admintool/actions.json.
 * On first run a single example action (tempban) is created.
 */
public class ActionStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<AdminAction>>() {
    }.getType();

    private final Path file;
    private final List<AdminAction> actions = new ArrayList<>();

    public ActionStore() {
        this(FabricLoader.getInstance().getConfigDir().resolve("admintool").resolve("actions.json"));
    }

    public ActionStore(Path file) {
        this.file = file;
    }

    public synchronized void load() {
        actions.clear();
        // The example action is added only on a genuine first run, i.e.
        // when the config file does not exist yet. If the file exists —
        // even if it is empty, so the user deleted every action — the
        // example must NOT come back after a restart.
        boolean fileExisted = Files.exists(file);
        if (fileExisted) {
            try (Reader reader = Files.newBufferedReader(file)) {
                List<AdminAction> loaded = GSON.fromJson(reader, LIST_TYPE);
                if (loaded != null) {
                    for (AdminAction action : loaded) {
                        if (action != null && action.name != null && !action.name.isBlank()
                                && action.template != null && !action.template.isBlank()) {
                            actions.add(action);
                        }
                    }
                }
            } catch (Exception e) {
                // Corrupt config: keep the (empty) list instead of crashing
                // or silently re-adding the example action.
                actions.clear();
            }
        }
        if (!fileExisted) {
            actions.add(new AdminAction("tempban",
                    "tempban [argument:gracz] [argument:czas] [argument:opis]"));
            save();
        }
    }

    public synchronized void save() {
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(actions, writer);
            }
        } catch (Exception ignored) {
            // Saving must never crash the game.
        }
    }

    public synchronized List<AdminAction> getActions() {
        return new ArrayList<>(actions);
    }

    public synchronized void add(AdminAction action) {
        actions.removeIf(existing -> existing.name.equalsIgnoreCase(action.name));
        actions.add(action);
    }

    public synchronized void remove(AdminAction action) {
        actions.removeIf(existing -> existing.name.equals(action.name)
                && existing.template.equals(action.template));
    }
}
