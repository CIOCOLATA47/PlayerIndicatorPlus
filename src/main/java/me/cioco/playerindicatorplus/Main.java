package me.cioco.playerindicatorplus;

import me.cioco.playerindicatorplus.config.PlayerIndicatorConfig;
import me.cioco.playerindicatorplus.gui.PlayerIndicatorScreen;
import me.cioco.playerindicatorplus.render.PlayerIndicatorPipelines;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.Identifier;

public class Main implements ModInitializer {

    public static final PlayerIndicatorConfig config = new PlayerIndicatorConfig();

    public static final KeyMapping.Category CATEGORY_PLAYERINDICATOR =
            KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath("playerindicatorplus", "key_category")
            );

    public static KeyMapping toggleKeyBinding;
    public static KeyMapping guiKeyBinding;

    @Override
    public void onInitialize() {

        config.loadConfiguration();

        PlayerIndicatorPipelines.register();

        toggleKeyBinding = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.playerindicator.toggle",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_H,
                CATEGORY_PLAYERINDICATOR
        ));

        guiKeyBinding = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.playerindicator.open_gui",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_J,
                CATEGORY_PLAYERINDICATOR
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            if (toggleKeyBinding != null && toggleKeyBinding.consumeClick()) {
                PlayerIndicatorConfig.toggled = !PlayerIndicatorConfig.toggled;
                config.saveConfiguration();

                if (client.gui.screen() instanceof PlayerIndicatorScreen screen) {
                    screen.refreshGlobalToggle();
                }

                Component status = Component.literal("PlayerIndicator: ")
                        .append(Component.literal(PlayerIndicatorConfig.toggled ? "Enabled" : "Disabled")
                                .withStyle(PlayerIndicatorConfig.toggled ? ChatFormatting.GREEN : ChatFormatting.RED));
                client.player.sendSystemMessage(status);
            }

            if (guiKeyBinding != null && guiKeyBinding.consumeClick()) {
                client.setScreenAndShow(new PlayerIndicatorScreen(client.gui.screen()));
            }
        });
    }
}