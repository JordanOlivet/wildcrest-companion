package draylar.tiered.data;

import draylar.tiered.api.PotentialAttribute;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/**
 * Stub of TieredZ 1.3.7's loader of the tiers' data files (ADR-007): only the accessor Wildcrest Companion calls.
 * It never reaches the jar: at run time TieredZ's own class answers.
 */
public class AttributeDataLoader {

    public Map<ResourceLocation, PotentialAttribute> getItemAttributes() {
        throw new UnsupportedOperationException("stub");
    }
}
