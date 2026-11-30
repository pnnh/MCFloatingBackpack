package pnnh.mcfloatingbackpack.oxygen;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import pnnh.mcfloatingbackpack.oxygen.OxygenPlanner.Notice;

/** 069: personal chat lines for the oxygen pipe. */
public final class OxygenNotices {
    private OxygenNotices() {
    }

    public static String key(Notice notice) {
        return "message.mcfloatingbackpack.oxygen." + switch (notice) {
            case NO_BACKPACK -> "no_backpack";
            case BACKPACK_PROTECTED -> "backpack_protected";
            case NO_TANK -> "no_tank";
            case FULL -> "full";
            case EMPTY -> "empty";
            case AIR_FULL -> "air_full";
        };
    }

    public static void send(ServerPlayer player, Notice notice) {
        if (notice == null) {
            return;
        }
        long now = player.getServer() == null ? player.level().getGameTime() : player.getServer().getTickCount();
        if (!OxygenCooldowns.noticeMayGo(player.getUUID(), notice, now)) {
            return;
        }
        player.sendSystemMessage(Component.translatable("message.mcfloatingbackpack.prefix")
                .withStyle(ChatFormatting.GOLD)
                .append(Component.literal(" "))
                .append(Component.translatable(key(notice)).withStyle(ChatFormatting.YELLOW)));
    }
}
