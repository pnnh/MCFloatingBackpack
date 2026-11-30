package pnnh.mcfloatingbackpack.oxygen;

import java.util.UUID;

import pnnh.mcfloatingbackpack.pipe.Cooldown;

/** 069: notice cooldown for the oxygen pipe (same cadence as liquid pipes). */
public final class OxygenCooldowns {
    public record NoticeKey(UUID player, OxygenPlanner.Notice notice) {
    }

    public static final int NOTICE_TICKS = 20;

    private static final Cooldown<NoticeKey> NOTICES = new Cooldown<>();

    private OxygenCooldowns() {
    }

    public static boolean noticeMayGo(UUID player, OxygenPlanner.Notice notice, long nowTick) {
        return NOTICES.tryAcquire(new NoticeKey(player, notice), nowTick, NOTICE_TICKS);
    }

    public static void forget(UUID player) {
        NOTICES.forget(key -> key.player().equals(player));
    }
}
