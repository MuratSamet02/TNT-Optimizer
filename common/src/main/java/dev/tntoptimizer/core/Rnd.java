package dev.tntoptimizer.core;

/** Platformdan bağımsız rastgele sayı kaynağı. */
@FunctionalInterface
public interface Rnd {
    float nextFloat();
}
