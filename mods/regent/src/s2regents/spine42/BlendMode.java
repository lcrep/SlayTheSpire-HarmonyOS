package s2regents.spine42;

import com.badlogic.gdx.graphics.g2d.Batch;

public enum BlendMode {
    normal(770, 1, 771, 1),
    additive(770, 1, 1, 1),
    multiply(774, 774, 771, 771),
    screen(1, 1, 769, 769);

    public final int source;
    public final int sourcePMA;
    public final int destColor;
    public final int sourceAlpha;
    public static final BlendMode[] values = values();

    private BlendMode(int var3, int var4, int var5, int var6) {
        this.source = var3;
        this.sourcePMA = var4;
        this.destColor = var5;
        this.sourceAlpha = var6;
    }

    public void apply(Batch var1, boolean var2) {
        var1.setBlendFunction(var2 ? this.sourcePMA : this.source, this.destColor);
    }
}
