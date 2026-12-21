package com.example.wallheadhitter;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class HeadhitterHandler {

    private final Minecraft mc = Minecraft.getMinecraft();
    private int placeCooldown = 0;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.theWorld == null || mc.playerController == null) return;

        // Only run on the allowed server
        if (!isAllowedServer()) {
            return;
        }

        // Only run while holding down the custom keybind
        if (WallHeadhitterMod.headhitterKey == null || !WallHeadhitterMod.headhitterKey.isKeyDown()) {
            placeCooldown = 0;
            return;
        }

        if (placeCooldown > 0) {
            placeCooldown--;
            return;
        }

        ItemStack held = mc.thePlayer.getCurrentEquippedItem();
        if (held == null || !(held.getItem() instanceof ItemBlock)) {
            return;
        }

        // Find a wall block in front of the player and place on its side face
        EnumFacing horizontalFacing = mc.thePlayer.getHorizontalFacing();
        BlockPos playerPos = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
        BlockPos wallBlockPos = playerPos.offset(horizontalFacing);

        if (!mc.theWorld.isAirBlock(wallBlockPos)) {
            EnumFacing sideToPlaceOn = horizontalFacing.getOpposite();
            BlockPos targetAirPos = wallBlockPos.offset(sideToPlaceOn);

            if (mc.theWorld.isAirBlock(targetAirPos) && canPlaceBlockAt(targetAirPos, held)) {
                Vec3 hitVec = new Vec3(
                    wallBlockPos.getX() + 0.5 + sideToPlaceOn.getFrontOffsetX() * 0.5,
                    wallBlockPos.getY() + 0.5,
                    wallBlockPos.getZ() + 0.5 + sideToPlaceOn.getFrontOffsetZ() * 0.5
                );

                boolean placed = mc.playerController.onPlayerRightClick(
                    mc.thePlayer,
                    mc.theWorld,
                    held,
                    wallBlockPos,
                    sideToPlaceOn,
                    hitVec
                );

                if (placed) {
                    mc.thePlayer.swingItem();
                    placeCooldown = 3; // Ticks between chained placements; adjust to taste
                }
            }
        }
    }

    private boolean canPlaceBlockAt(BlockPos pos, ItemStack stack) {
        Block block = ((ItemBlock) stack.getItem()).getBlock();
        return mc.theWorld.canBlockBePlaced(block, pos, false, EnumFacing.UP, mc.thePlayer, stack);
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
