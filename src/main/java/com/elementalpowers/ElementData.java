package com.elementalpowers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;

/** Immutable. selected = -1 means no element. XP is kept separately per element. */
public record ElementData(int selected, List<Integer> xp) {
    private static final int[] THRESHOLDS = {0, 50, 150, 350, 700};
    public static final ElementData EMPTY = new ElementData(-1, List.of());

    public static final Codec<ElementData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("selected").forGetter(ElementData::selected),
            Codec.INT.listOf().fieldOf("xp").forGetter(ElementData::xp)
    ).apply(i, ElementData::new));

    public int xpOf(int element) {
        return element >= 0 && element < xp.size() ? xp.get(element) : 0;
    }

    public int levelOf(int element) {
        int level = 1;
        while (level < THRESHOLDS.length && xpOf(element) >= THRESHOLDS[level]) level++;
        return level;
    }

    public static int nextThreshold(int level) {
        return level < THRESHOLDS.length ? THRESHOLDS[level] : -1;
    }

    public ElementData select(int element) {
        return new ElementData(element, xp);
    }

    public ElementData addXp(int amount) {
        if (selected < 0) return this;
        List<Integer> copy = new ArrayList<>(xp);
        while (copy.size() <= selected) copy.add(0);
        copy.set(selected, (int) Math.min(100000L, (long) copy.get(selected) + amount));
        return new ElementData(selected, List.copyOf(copy));
    }
}
