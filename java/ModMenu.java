package com.stsvita.backend;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.screens.mainMenu.MainMenuScreen;
import com.megacrit.cardcrawl.screens.mainMenu.MenuButton;

/** Game-thread modal. The original menu still draws behind it, but receives no presses. */
public final class ModMenu {
    public static final class Entry extends MenuButton {
        Entry(int index) { super(ClickResult.SETTINGS,index); }

        @Override public void buttonEffect() {
            panel=new ModMenu();
        }
    }

    private static ModMenu panel;

    public static float gameDelta(float delta) {
        var prefs=CardCrawlGame.saveSlotPref;
        if (CardCrawlGame.mode!=CardCrawlGame.GameMode.GAMEPLAY || !ModSelection.speedEnabled(prefs)) return delta;
        return delta*(ModSelection.savedRate(prefs)/100f);
    }

    // Run before any Workshop initialization, including after a native crash.
    public static void applyRecovery() {
        var request=Gdx.files.local(".disable-mods");
        if (!request.exists()) return;
        var prefs=CardCrawlGame.saveSlotPref;
        var options=new ModSelection(prefs);
        options.disableAll();
        options.save(prefs);
        request.delete();
        VitaNatives.log("[Mods] recovery disabled all mods");
    }

    public static void add(MainMenuScreen menu,int index) {
        panel=null;
        menu.buttons.add(new Entry(index));
    }

    private static final Color FRAME=new Color(0.68f,0.53f,0.30f,1);
    private static final Color INK=new Color(0.075f,0.12f,0.16f,0.99f);
    private static final Color ROW=new Color(0.13f,0.20f,0.25f,1);
    private static final Color HOVER=new Color(0.22f,0.32f,0.37f,1);
    private static final Color MUTED=new Color(0.73f,0.81f,0.83f,1);

    private final float scale=Math.min(Settings.scale,Math.min(Settings.WIDTH/1460f,Settings.HEIGHT/1020f));
    private final float cx=Settings.WIDTH/2f, cy=Settings.HEIGHT/2f;
    private final ModSelection draft=new ModSelection(CardCrawlGame.saveSlotPref);
    private final Hitbox[] rows=new Hitbox[ModCatalog.ITEMS.length];
    private final Hitbox[] rates=new Hitbox[ModSelection.RATES.length];
    private int speedRow;
    private final Hitbox cancel=box(-440,-205,300,110);
    private final Hitbox clear=box(0,-205,300,110);
    private final Hitbox save=box(440,-205,300,110);

    private ModMenu() {
        // Only player-facing features are in ModCatalog.
        for (int i=0;i<rows.length;i++) {
            int row=rows.length-1-i;
            int y=row<2 ? 240-row*110 : -55-(row-2)*110;
            if (ModSelection.SPEED.equals(ModCatalog.ITEMS[i].id)) {
                speedRow=i;
                rows[i]=box(-295,y,630,104);
                for (int j=0;j<rates.length;j++) rates[j]=box(140+j*230,y,210,88);
            } else rows[i]=box(0,y,1220,104);
        }
    }

    private Hitbox box(float x,float y,float width,float height) {
        Hitbox hb=new Hitbox(width*scale,height*scale);
        hb.move(cx+x*scale,cy+y*scale);
        return hb;
    }

    private boolean clicked(Hitbox hb) {
        hb.update();
        if (hb.hovered && InputHelper.justClickedLeft) hb.clickStarted=true;
        if (!hb.clicked) return false;
        hb.clicked=false;
        hb.clickStarted=false;
        CardCrawlGame.sound.playA("UI_CLICK_1",-0.1f);
        return true;
    }

    public static boolean update(MainMenuScreen menu) {
        if (panel==null) return false;
        if (menu.screen!=MainMenuScreen.CurScreen.MAIN_MENU || menu.isFadingOut) {
            panel=null;
            return false;
        }
        panel.poll();
        return true;
    }

    private void poll() {
        if (InputHelper.pressedEscape || clicked(cancel)) {
            InputHelper.pressedEscape=false;
            panel=null;
        } else if (clicked(save)) {
            boolean restart=draft.needsRestart(CardCrawlGame.saveSlotPref);
            draft.save(CardCrawlGame.saveSlotPref);
            panel=null;
            if (restart) VitaNatives.requestRestart();
        } else if (clicked(clear)) {
            draft.disableAll();
        } else {
            for (int i=0;i<rows.length;i++) if (clicked(rows[i])) draft.toggle(i);
            for (int j=0;j<rates.length;j++) if (clicked(rates[j])) {
                draft.rate=ModSelection.RATES[j];
                if (!draft.selected(speedRow)) draft.toggle(speedRow);
            }
        }
    }

    public static void render(SpriteBatch batch) {
        if (panel!=null) panel.draw(batch);
    }

    private static String workshopStatus() {
        return ModSelection.regentEnabled(CardCrawlGame.saveSlotPref)
            ? "储君已启用 · 修改后重启游戏生效" : "储君未启用 · 修改后重启游戏生效";
    }

    private void rect(SpriteBatch batch,Color color,float x,float y,float w,float h) {
        batch.setColor(color);
        batch.draw(ImageMaster.WHITE_SQUARE_IMG,x-w/2,y-h/2,w,h);
    }

    private void action(SpriteBatch batch,Hitbox hb,String text,boolean primary) {
        rect(batch,primary ? Settings.GOLD_COLOR : FRAME,hb.cX,hb.cY,hb.width,hb.height);
        rect(batch,hb.hovered ? HOVER : ROW,hb.cX,hb.cY,hb.width-6*scale,hb.height-6*scale);
        FontHelper.renderFontCentered(batch,FontHelper.buttonLabelFont,text,hb.cX,hb.cY,
            primary ? Settings.GOLD_COLOR : Settings.CREAM_COLOR);
    }

    private void draw(SpriteBatch batch) {
        batch.setColor(0,0,0,0.72f);
        batch.draw(ImageMaster.WHITE_SQUARE_IMG,0,0,Settings.WIDTH,Settings.HEIGHT);
        rect(batch,FRAME,cx,cy+55*scale,1320*scale,710*scale);
        rect(batch,INK,cx,cy+55*scale,1312*scale,702*scale);
        FontHelper.renderFontCentered(batch,FontHelper.panelNameFont,"Mods",cx,cy+348*scale,Settings.GOLD_COLOR);
        FontHelper.renderFontLeft(batch,FontHelper.tipBodyFont,"创意工坊",cx-594*scale,cy+38*scale,Settings.GOLD_COLOR);
        FontHelper.renderFontRightAligned(batch,FontHelper.tipBodyFont,workshopStatus(),
            cx+594*scale,cy+38*scale,MUTED);
        for (int i=0;i<rows.length;i++) {
            Hitbox hb=rows[i];
            var item=ModCatalog.ITEMS[i];
            boolean on=draft.selected(i);
            rect(batch,hb.hovered ? HOVER : ROW,cx,hb.cY,1220*scale,hb.height);
            batch.setColor(Color.WHITE);
            float x=cx-582*scale,y=hb.cY-30*scale;
            batch.draw(ImageMaster.OPTION_TOGGLE,x,y,60*scale,60*scale);
            if (on) batch.draw(ImageMaster.OPTION_TOGGLE_ON,x,y,60*scale,60*scale);
            FontHelper.renderFontLeft(batch,FontHelper.buttonLabelFont,item.name,cx-490*scale,hb.cY,
                on ? Settings.GOLD_COLOR : Settings.CREAM_COLOR);
            FontHelper.renderFontLeft(batch,FontHelper.tipBodyFont,
                item.version.isEmpty() ? "内置" : item.version,cx-184*scale,hb.cY,MUTED);
            if (i==speedRow) {
                for (int j=0;j<rates.length;j++) {
                    int rate=ModSelection.RATES[j];
                    action(batch,rates[j],rate==150 ? "1.5x" : (rate/100)+"x",draft.rate==rate);
                }
            } else FontHelper.renderFontLeft(batch,FontHelper.tipBodyFont,item.description,cx-34*scale,hb.cY,MUTED);
            String status=item.version.isEmpty() ? (on ? "开启" : "关闭") : (on ? "已选" : "未选");
            FontHelper.renderFontRightAligned(batch,FontHelper.tipBodyFont,status,
                cx+580*scale,hb.cY,on ? Settings.GREEN_TEXT_COLOR : MUTED);
        }
        action(batch,cancel,"取消",false);
        action(batch,clear,"全部禁用",false);
        action(batch,save,draft.needsRestart(CardCrawlGame.saveSlotPref) ? "保存并重启" : "保存",true);
        batch.setColor(Color.WHITE);
    }
}
