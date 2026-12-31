package com.mrcrayfish.guns.client;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import com.mrcrayfish.guns.client.ClientSettings;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/**
 * Author: MrCrayfish
 */
public class KeyBinds
{
    public static final KeyMapping KEY_RELOAD = new KeyMapping("key.cgm.reload", GLFW.GLFW_KEY_R, "key.categories.cgm");
    public static final KeyMapping KEY_UNLOAD = new KeyMapping("key.cgm.unload", GLFW.GLFW_KEY_U, "key.categories.cgm");
    public static final KeyMapping KEY_ATTACHMENTS = new KeyMapping("key.cgm.attachments", GLFW.GLFW_KEY_Z, "key.categories.cgm");

    public static void register()
    {
        KeyBindingHelper.registerKeyBinding(KEY_RELOAD);
        KeyBindingHelper.registerKeyBinding(KEY_UNLOAD);
        KeyBindingHelper.registerKeyBinding(KEY_ATTACHMENTS);
    }

    public static KeyMapping getAimMapping()
    {
        Minecraft mc = Minecraft.getInstance();
        return ClientSettings.flipControls ? mc.options.keyAttack : mc.options.keyUse;
    }

    public static KeyMapping getShootMapping()
    {
        Minecraft mc = Minecraft.getInstance();
        return ClientSettings.flipControls ? mc.options.keyUse : mc.options.keyAttack;
    }
}
