package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.util.HypixelLocation;
//? if >=1.21.9 {
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;

import java.util.ArrayList;
import java.util.List;
//?}
import net.minecraft.client.Minecraft;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

// Puts HypixelLocation in a zone by setting its private state, so the shipped mod needs no test hook.
final class TestZone {
    private TestZone() {}

    static void set(HypixelLocation.Zone zone, String skyblockArea) {
        try {
            write("zone", zone);
            write("lastLevel", Minecraft.getInstance().level);
            write("switchEndsAt", 0L);
            // The island, remembered as visited the way a location packet would, but only in memory.
            //? if >=1.21.9 {
            write("onSkyblock", skyblockArea != null);
            write("skyblockArea", skyblockArea);
            write("areaLevel", Minecraft.getInstance().level);
            if (skyblockArea != null && !ScaleMeConfig.seenSkyblockAreas.contains(skyblockArea)) {
                List<String> seen = new ArrayList<>(ScaleMeConfig.seenSkyblockAreas);
                seen.add(skyblockArea);
                ScaleMeConfig.seenSkyblockAreas = seen;
            }
            //?}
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
