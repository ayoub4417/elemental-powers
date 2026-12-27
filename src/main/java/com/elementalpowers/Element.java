package com.elementalpowers;

import com.elementalpowers.ability.*;

/** To deepen an element, edit only its Abilities class. */
public enum Element {
    FIRE("Fire", new FireAbilities()),
    ICE("Ice", new IceAbilities()),
    LIGHTNING("Lightning", new LightningAbilities()),
    WATER("Water", new WaterAbilities()),
    WIND("Wind", new WindAbilities()),
    SHADOW("Shadow", new ShadowAbilities());

    public final String title;
    public final Abilities abilities;

    Element(String title, Abilities abilities) {
        this.title = title;
        this.abilities = abilities;
    }

    public static Element byId(int id) {
        return id >= 0 && id < values().length ? values()[id] : null;
    }
}
