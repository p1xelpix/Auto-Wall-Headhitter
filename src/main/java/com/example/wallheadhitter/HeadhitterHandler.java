package com.example.wallheadhitter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

public class HeadhitterHandler {

    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.theWorld == null) return;

        // 1. Strict Server Check
        if (!isAllowedServer()) {
            return;
        }

        // 2. Only run while you are holding down your custom key
        if (WallHeadhitterMod.headhitterKey == null || !WallHeadhitterMod.headhitterKey.isKeyDown()) {
            if (!Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode())) {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), false);
            }
            return;
        }

        // 3. Headhitter Logic
        if (mc.gameSettings.keyBindForward.isKeyDown() && mc.thePlayer.onGround) {
            BlockPos headBlockPos = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY + 2.0, mc.thePlayer.posZ);
            boolean hasCeiling = !mc.theWorld.isAirBlock(headBlockPos);
            boolean isCollidingWall = mc.thePlayer.isCollidedHorizontally;

            if (hasCeiling && isCollidingWall) {
                mc.thePlayer.setSprinting(true);
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), true);
            } else {
                if (!Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode())) {
                    KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), false);
                }
            }
        }
    }

    private boolean isAllowedServer() {
        ServerData serverData = mc.getCurrentServerData();
        if (serverData == null || serverData.serverIP == null) {
            return false;
        }

        String ip = serverData.serverIP.toLowerCase();
        if (ip.contains(":")) {
            ip = ip.split(":")[0];
        }

        return ip.equals(WallHeadhitterMod.ALLOWED_SERVER) ||
               ip.endsWith("." + WallHeadhitterMod.ALLOWED_SERVER);
    }
}
