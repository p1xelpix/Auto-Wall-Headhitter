package com.example.wallheadhitter;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = WallHeadhitterMod.MODID, version = WallHeadhitterMod.VERSION, clientSideOnly = true)
public class WallHeadhitterMod {
    public static final String MODID = "wallheadhitter";
    public static final String VERSION = "1.0";

    // Target server restriction
    public static final String ALLOWED_SERVER = "tunx.io.vn";

    // Keybinding that shows up in Options > Controls (defaults to R, change it to whatever you want)
    public static KeyBinding headhitterKey;

    @EventHandler
    public void init(FMLInitializationEvent event) {
        headhitterKey = new KeyBinding("Wall Headhitter", Keyboard.KEY_R, "Wall Headhitter");
        ClientRegistry.registerKeyBinding(headhitterKey);

        MinecraftForge.EVENT_BUS.register(new HeadhitterHandler());
    }
}
