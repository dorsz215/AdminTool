package com.dorsz.admintool.client;

import com.dorsz.admintool.ActionStore;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import com.mojang.blaze3d.platform.InputConstants;

public class AdminToolClient implements ClientModInitializer {
    public static final ActionStore STORE = new ActionStore();

    private static KeyMapping openMenuKey;
    private static KeyMapping fillPointKey;

    /** First fill point, set with V while looking at a block. Null = none yet. */
    public static BlockPos fillPoint1 = null;

    @Override
    public void onInitializeClient() {
        STORE.load();

        openMenuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.admintool.open_menu",
                        InputConstants.KEY_R, KeyMapping.Category.MISC),
                KeyMappingContext.IN_GAME);

        fillPointKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.admintool.fill_point",
                        InputConstants.KEY_V, KeyMapping.Category.MISC),
                KeyMappingContext.IN_GAME);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openMenuKey.consumeClick() && client.player != null) {
                client.setScreenAndShow(new AdminToolScreen());
            }
            if (fillPointKey.consumeClick() && client.player != null) {
                onFillPointKey(client);
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> {
            dispatcher.register(ClientCommands.literal("admintool")
                    .executes(ctx -> {
                        Minecraft client = ctx.getSource().getClient();
                        client.execute(() -> client.setScreenAndShow(new AdminToolScreen()));
                        return 1;
                    }));
        });
    }

    /** V while looking at a block: first press sets point 1, second opens the fill screen. */
    private static void onFillPointKey(Minecraft client) {
        HitResult hit = client.hitResult;
        // Looking at the sky is also a BlockHitResult, but of type MISS —
        // only a real BLOCK hit may set a fill point.
        if (!(hit instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK) {
            client.player.sendSystemMessage(
                    Component.literal("Fill: patrz na blok, żeby zaznaczyć punkt"));
            return;
        }
        BlockPos pos = blockHit.getBlockPos();
        if (fillPoint1 == null) {
            fillPoint1 = pos;
            client.player.sendSystemMessage(
                    Component.literal("Fill punkt 1: " + pos.getX() + " " + pos.getY() + " " + pos.getZ()));
            return;
        }
        BlockPos point1 = fillPoint1;
        BlockPos point2 = pos;
        fillPoint1 = null;
        client.setScreenAndShow(new FillScreen(point1, point2, defaultFillBlock(client)));
    }

    /** Block held in the main hand as an id (e.g. minecraft:stone), or minecraft:stone. */
    private static String defaultFillBlock(Minecraft client) {
        if (client.player != null) {
            ItemStack held = client.player.getMainHandItem();
            if (held.getItem() instanceof BlockItem blockItem) {
                return BuiltInRegistries.BLOCK.getKey(blockItem.getBlock()).toString();
            }
        }
        return "minecraft:stone";
    }

    /**
     * Runs a command exactly as if the player typed it in chat.
     * The command is sent to the server as a normal player chat command
     * (ServerboundChatCommandPacket), so the server checks the player's
     * own permissions. If the player has no permission for the command,
     * the server rejects it — nothing here bypasses permissions and
     * nothing is executed through the server console.
     */
    public static void executeAsPlayer(String command) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.player.connection == null) {
            return;
        }
        String cmd = command == null ? "" : command.strip();
        if (cmd.startsWith("/")) {
            cmd = cmd.substring(1);
        }
        if (cmd.isEmpty()) {
            return;
        }
        client.player.connection.sendCommand(cmd);
    }
}
