package com.flyqie.hitokoto_widget.util;

import java.util.Random;
import java.util.Set;

public class RandomUtils {

    private static Random random;

    public static <E> E randomElement(Set<E> set, E defaultValue) {
        if (set == null || set.size() == 0) {
            return defaultValue;
        }
        return (E) set.toArray(new Object[0])[nextInt(set.size())];
    }

    public static int nextInt(int bound) {
        return Math.abs(getRandom().nextInt()) % bound;
    }

    public static Random getRandom() {
        if (random == null) {
            synchronized (RandomUtils.class) {
                if (random == null) {
                    random = new Random();
                }
            }
        }
        return random;
    }
}
