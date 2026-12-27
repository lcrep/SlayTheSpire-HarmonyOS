package s2regents.spine42.attachments;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import s2regents.spine42.Slot;
import s2regents.spine42.utils.SpineUtils;

public class Sequence {
    private static int nextID;
    private final int id = nextID();
    private final TextureRegion[] regions;
    private int start;
    private int digits;
    private int setupIndex;

    public Sequence(int var1) {
        this.regions = new TextureRegion[var1];
    }

    protected Sequence(Sequence var1) {
        this.regions = new TextureRegion[var1.regions.length];
        SpineUtils.arraycopy(var1.regions, 0, this.regions, 0, this.regions.length);
        this.start = var1.start;
        this.digits = var1.digits;
        this.setupIndex = var1.setupIndex;
    }

    public void apply(Slot var1, HasTextureRegion var2) {
        int var3 = var1.getSequenceIndex();
        if (var3 == -1) {
            var3 = this.setupIndex;
        }

        if (var3 >= this.regions.length) {
            var3 = this.regions.length - 1;
        }

        TextureRegion var4 = this.regions[var3];
        if (var2.getRegion() != var4) {
            var2.setRegion(var4);
            var2.updateRegion();
        }
    }

    public String getPath(String var1, int var2) {
        StringBuilder var3 = new StringBuilder(var1.length() + this.digits);
        var3.append(var1);
        String var4 = Integer.toString(this.start + var2);

        for (int var5 = this.digits - var4.length(); var5 > 0; var5--) {
            var3.append('0');
        }

        var3.append(var4);
        return var3.toString();
    }

    public int getStart() {
        return this.start;
    }

    public void setStart(int var1) {
        this.start = var1;
    }

    public int getDigits() {
        return this.digits;
    }

    public void setDigits(int var1) {
        this.digits = var1;
    }

    public int getSetupIndex() {
        return this.setupIndex;
    }

    public void setSetupIndex(int var1) {
        this.setupIndex = var1;
    }

    public TextureRegion[] getRegions() {
        return this.regions;
    }

    public int getId() {
        return this.id;
    }

    private static synchronized int nextID() {
        return nextID++;
    }

    public static enum SequenceMode {
        hold,
        once,
        loop,
        pingpong,
        onceReverse,
        loopReverse,
        pingpongReverse;

        public static final Sequence.SequenceMode[] values = values();
    }
}
