package draylar.tiered.api;

import java.util.List;

/**
 * Stub of TieredZ 1.3.7's tier, as its data files define it (ADR-007): only the accessor Wildcrest Companion
 * calls. It never reaches the jar: at run time TieredZ's own class answers.
 */
public class PotentialAttribute {

    public List<AttributeTemplate> getAttributes() {
        throw new UnsupportedOperationException("stub");
    }
}
