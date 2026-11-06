package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.util.HypixelLocation;
import net.minecraft.client.Minecraft;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

// Puts HypixelLocation in a zone by setting its private state, so the shipped mod needs no test hook.
final class TestZone {
    private TestZone() {}

    static void set(HypixelLocation.Zone zone) {
        try {
            write("zone", zone);
            write("lastLevel", Minecraft.getInstance().level);
            write("switchEndsAt", 0L);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("HypixelLocation changed, update TestZone", e);
        }
    }

    //? if >=1.21.9 {
    // Shows the notice the way a location packet would, once for each zone entered.
    static void showNotice() {
        try {
            write("noticeShown", false);
            Method showNotice = HypixelLocation.class.getDeclaredMethod("showNotice");
            showNotice.setAccessible(true);
            showNotice.invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("HypixelLocation changed, update TestZone", e);
        }
    }
    //?}

    private static void write(String name, Object value) throws ReflectiveOperationException {
        Field field = HypixelLocation.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }
}
