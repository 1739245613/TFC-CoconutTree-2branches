package com.g1739.tfccoconutpatch.common.util;

import com.g1739.tfccoconutpatch.TFCCoconutPatch;
import net.dries007.tfc.util.climate.ClimateRange;
import net.dries007.tfc.util.data.DataManager;

public final class ModClimateRanges
{
    public static final DataManager.Reference<ClimateRange> COCONUT_TREE = ClimateRange.MANAGER.getReference(TFCCoconutPatch.id("plant/coconut_tree"));

    private ModClimateRanges()
    {
    }
}
