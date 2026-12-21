package com.example.wallheadhitter;

import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = WallHeadhitterMod.MODID, version = WallHeadhitterMod.VERSION, clientSideOnly = true)
public class WallHeadhitterMod {
    public static final String MODID = "wallheadhitter";
    public static final String VERSION = "1.0";

    // Target server restriction
    public static final String ALLOWED_SERVER = "tunx.io.vn";
    public static boolean enabled = true;

    @EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new HeadhitterHandler());

        // Register toggle command: /headhitter
        ClientCommandHandler.instance.registerCommand(new CommandBase() {
            @Override
            public String getCommandName() {
                return "headhitter";
            }

            @Override
            public String getCommandUsage(ICommandSender sender) {
                return "/headhitter";
            }

            @Override
            public int getRequiredPermissionLevel() {
                return 0;
            }

            @Override
            public void processCommand(ICommandSender sender, String[] args) {
                enabled = !enabled;
                if (Minecraft.getMinecraft().thePlayer != null) {
                    Minecraft.getMinecraft().thePlayer.addChatMessage(
                        new ChatComponentText("\u00a7a[Headhitter] \u00a7fStatus: " + (enabled ? "\u00a7aON" : "\u00a7cOFF"))
                    );
                }
            }
        });
    }
}
