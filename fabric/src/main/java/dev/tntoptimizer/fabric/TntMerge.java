package dev.tntoptimizer.fabric;

/** PrimedTnt mixin'inin dışarıya açtığı arayüz (özdeş TNT birleştirme). */
public interface TntMerge {
    int tntopt$getMerged();

    void tntopt$setMerged(int v);

    int tntopt$fuse();
}
