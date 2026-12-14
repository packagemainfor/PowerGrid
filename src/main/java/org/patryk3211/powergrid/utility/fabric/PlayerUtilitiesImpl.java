package org.patryk3211.powergrid.utility.fabric;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class PlayerUtilitiesImpl {
    public static boolean isFake(Player player) {
        return false;
    }

    public static boolean cancelBreak(Level world, BlockPos pos, Player player) {
        var state = world.getBlockState(pos);
        var blockEntity = world.getBlockEntity(pos);
        return !PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(world, player, pos, state, blockEntity);
    }

    public static float getReachDistance(Player player) {
        return (float) player.blockInteractionRange();
    }
}
