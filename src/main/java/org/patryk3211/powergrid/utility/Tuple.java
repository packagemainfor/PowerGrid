package org.patryk3211.powergrid.utility;

/**
 * Replacement for net.minecraft.util.Tuple, which was removed in 26.2.
 */
public record Tuple<A, B>(A a, B b) {
    public A getA() {
        return a;
    }

    public B getB() {
        return b;
    }
}
