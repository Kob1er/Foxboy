package mod.foxboy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;

public class FoxboyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.foxboy.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.foxboy"));
        KeyBinding next = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.foxboy.skin", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.foxboy"));
        KeyBinding scream = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.foxboy.scream", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.foxboy"));
        EntityRendererRegistry.register(Story.ECHO, EchoRenderer::new);
        KeyBinding charm = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.foxboy.charm", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Z, "category.foxboy"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (scream.wasPressed()) {
                if (client.player != null) ClientPlayNetworking.send(Story.SCREAM, PacketByteBufs.empty());
            }
            while (charm.wasPressed()) {
                if (client.player != null) ClientPlayNetworking.send(Cute.CHARM, PacketByteBufs.empty());
            }
            while (next.wasPressed()) {
                if (client.player != null) ClientPlayNetworking.send(Foxboy.SKIN, PacketByteBufs.empty());
            }
            while (toggle.wasPressed()) {
                if (client.player != null) ClientPlayNetworking.send(Foxboy.TOGGLE, PacketByteBufs.empty());
            }
        });
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer playerRenderer) {
                helper.register(new FoxFeature(playerRenderer));
            }
        });
    }
}
