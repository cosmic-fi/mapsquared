package io.github.cosmicfi.mapsquared.paper.util;

import org.checkerframework.checker.nullness.qual.Nullable;
import io.github.cosmicfi.mapsquared.common.util.ReflectionUtil;

public final class Folia {
    public static final boolean FOLIA;

    static {
        final @Nullable Class<?> regionizedServerCls = ReflectionUtil.findClass("io.papermc.paper.threadedregions.RegionizedServer");
        FOLIA = regionizedServerCls != null;
    }

    private Folia() {
    }
}
