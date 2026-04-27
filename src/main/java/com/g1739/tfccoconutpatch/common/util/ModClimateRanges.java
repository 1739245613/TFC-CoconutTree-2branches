package com.g1739.tfccoconutpatch.common.util;

import com.g1739.tfccoconutpatch.TFCCoconutPatch;
import net.dries007.tfc.util.RegisteredDataManager;
import net.dries007.tfc.util.climate.ClimateRange;

public final class ModClimateRanges
{
    public static final RegisteredDataManager.Entry<ClimateRange> COCONUT_TREE = ClimateRange.MANAGER.register(TFCCoconutPatch.id("plant/coconut_tree"));

    private ModClimateRanges()
    {
    }
}
