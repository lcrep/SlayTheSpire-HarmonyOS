package com.stsvita.backend;

import com.megacrit.cardcrawl.helpers.Prefs;

/** A draft is independent of the saved settings until the user chooses Save. */
final class ModSelection {
    static final class Mod {
        final String id, name, version, description;
        Mod(String id, String name, String version, String description) {
            this.id=id;
            this.name=name;
            this.version=version;
            this.description=description;
        }
    }

    private final boolean[] selected=new boolean[ModCatalog.ITEMS.length];

    private static final String PREFIX="HARMONY_MOD_";
    private static final String RESTART="room_restart";
    static final String SPEED="double_speed";
    private static final String RATE=PREFIX+"speed_percent";
    static final int[] RATES={150,200};
    int rate;

    static int savedRate(Prefs prefs) {
        int value=prefs.getInteger(RATE,200);
        for (int rate:RATES) if (rate==value) return rate;
        return 200;
    }

    static boolean speedEnabled(Prefs prefs) {
        return prefs!=null && prefs.getBoolean(PREFIX+SPEED,false);
    }

    static boolean restartEnabled(Prefs prefs) {
        return prefs==null || prefs.getBoolean(PREFIX+RESTART,true);
    }

    static boolean regentEnabled(Prefs prefs) {
        return prefs!=null && prefs.getBoolean(PREFIX+"sts2_regent",false);
    }

    ModSelection(Prefs prefs) {
        rate=savedRate(prefs);
        // Stable IDs keep choices independent of catalog order and version changes.
        for (int i=0;i<selected.length;i++) {
            String id=ModCatalog.ITEMS[i].id;
            selected[i]=id.equals(RESTART) ? restartEnabled(prefs) : prefs.getBoolean(PREFIX+id,false);
        }
    }

    boolean selected(int index) { return selected[index]; }

    boolean needsRestart(Prefs prefs) {
        for (int i=0;i<selected.length;i++) {
            String id=ModCatalog.ITEMS[i].id;
            if (!id.equals(RESTART) && !id.equals(SPEED) && selected[i]!=prefs.getBoolean(PREFIX+id,false)) return true;
        }
        return false;
    }

    void toggle(int index) {
        selected[index]=!selected[index];
    }

    void disableAll() {
        for (int i=0;i<selected.length;i++) selected[i]=false;
    }

    void save(Prefs prefs) {
        prefs.putInteger(RATE,rate);
        for (int i=0;i<selected.length;i++) prefs.putBoolean(PREFIX+ModCatalog.ITEMS[i].id,selected[i]);
        prefs.flush();
    }
}
