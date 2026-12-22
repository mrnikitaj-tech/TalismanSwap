package ru.talismanswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class TalismanSwapClient implements ClientModInitializer {
    public static Config config;
    public static KeyBinding swapKey;
    public static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("talismanswap", "main"));
        swapKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.talismanswap.swap", GLFW.GLFW_KEY_R, category));
        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.talismanswap.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            // Несколько нажатий за один тик = один свап, иначе предмет вернётся назад
            boolean swap = false;
            while (swapKey.wasPressed()) swap = true;
            if (swap) Swapper.swap(client, config);

            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ConfigScreen());
            }
        });
    }
}
