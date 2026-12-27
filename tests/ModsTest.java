import java.net.*;
import java.nio.file.Path;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import static org.objectweb.asm.Opcodes.*;
import com.megacrit.cardcrawl.audio.SoundMaster;
import com.megacrit.cardcrawl.characters.CharacterManager;
import com.megacrit.cardcrawl.core.*;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.Prefs;
import com.megacrit.cardcrawl.helpers.controller.CInputAction;
import com.megacrit.cardcrawl.helpers.controller.CInputActionSet;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.screens.SingleCardViewPopup;
import com.megacrit.cardcrawl.screens.mainMenu.*;
import com.megacrit.cardcrawl.screens.stats.StatsScreen;
import com.megacrit.cardcrawl.screens.stats.RunData;
import com.stsvita.backend.*;

// Keep the patched menu construction, labels, hitboxes and preferences. Avoid GL, audio and disk.
public class ModsTest extends URLClassLoader {
    ModsTest(String out,String jar) throws Exception {
        super(new URL[]{Path.of(out).toUri().toURL(),Path.of(jar).toUri().toURL()},getPlatformClassLoader());
    }

    protected Class<?> findClass(String name) throws ClassNotFoundException {
        String shortName=name.substring(name.lastIndexOf('.')+1);
        if (!Set.of("CardCrawlGame","Settings","InputHelper","ImageMaster","FontHelper","MenuButton",
                "MainMenuScreen","CharacterManager","StatsScreen","SoundMaster","AbstractDungeon",
                "SingleCardViewPopup","CInputActionSet","CInputAction").contains(shortName))
            return super.findClass(name);
        try (var in=findResource(name.replace('.','/')+".class").openStream()) {
            var cls=new ClassNode();
            new ClassReader(in).accept(cls,0);
            for (var m:cls.methods) {
                if (shortName.equals("MenuButton") && m.name.equals("<clinit>")) {
                    // Replace localization lookup, keep the original scaled button spacing.
                    var first=m.instructions.getFirst();
                    while (!(first instanceof FieldInsnNode f && f.getOpcode()==PUTSTATIC && f.name.equals("TEXT"))) {
                        m.instructions.remove(first);
                        first=m.instructions.getFirst();
                    }
                    m.instructions.insertBefore(first,new IntInsnNode(BIPUSH,32));
                    m.instructions.insertBefore(first,new TypeInsnNode(ANEWARRAY,"java/lang/String"));
                    continue;
                }
                boolean popup=shortName.equals("SingleCardViewPopup");
                boolean ctor=!popup && m.name.equals("<init>") && m.desc.equals("()V");
                boolean previewStub=popup && Set.of("updateFade","allowUpgradePreview").contains(m.name);
                if (!ctor && !previewStub && !m.name.equals("<clinit>") &&
                    !Set.of("loadImage","getSmartWidth","playA","statScreenUnlocked","anySaveFileExists",
                            "ClearSCPFontTextures").contains(m.name)) continue;
                m.instructions.clear();
                m.localVariables=null;
                m.tryCatchBlocks.clear();
                if (ctor) {
                    m.visitVarInsn(ALOAD,0);
                    m.visitMethodInsn(INVOKESPECIAL,cls.superName,"<init>","()V",false);
                }
                switch (Type.getReturnType(m.desc).getSort()) {
                    case Type.VOID -> m.visitInsn(RETURN);
                    case Type.LONG -> { m.visitInsn(LCONST_0); m.visitInsn(LRETURN); }
                    case Type.FLOAT -> { m.visitLdcInsn(100f); m.visitInsn(FRETURN); }
                    case Type.BOOLEAN -> { m.visitInsn(ICONST_1); m.visitInsn(IRETURN); }
                    default -> { m.visitInsn(ACONST_NULL); m.visitInsn(ARETURN); }
                }
            }
            var cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);
            cls.accept(cw);
            byte[] bytes=cw.toByteArray();
            return defineClass(name,bytes,0,bytes.length);
        } catch (Exception e) { throw new ClassNotFoundException(name,e); }
    }

    public static void main(String[] args) throws Exception {
        for (int width:new int[]{1280,1920,2400}) try (var loader=new ModsTest(args[0],args[1])) {
            var run=loader.loadClass("ModClicks").getDeclaredMethod("run",int.class);
            run.setAccessible(true);
            run.invoke(null,width);
        }
    }
}

class ModClicks {
    static MainMenuScreen menu;
    static int flushes;
    static void check(boolean ok,String problem) { if (!ok) throw new AssertionError(problem); }
    static void tap(int x,int y) {
        InputHelper.mX=Math.round(Settings.WIDTH/2f+x*Settings.scale);
        InputHelper.mY=Math.round(Settings.HEIGHT/2f+y*Settings.scale);
        InputHelper.justClickedLeft=true;
        menu.update();
        InputHelper.justClickedLeft=false;
        InputHelper.justReleasedClickLeft=true;
        menu.update();
        InputHelper.justReleasedClickLeft=false;
    }

    static void testPreview() throws Exception {
        CInputActionSet.proceed=new CInputAction(0);
        CInputActionSet.cancel=new CInputAction(1);
        var popup=new SingleCardViewPopup();
        var cardField=SingleCardViewPopup.class.getDeclaredField("cardHb");
        cardField.setAccessible(true);
        var card=new Hitbox(550*Settings.scale,770*Settings.scale);
        card.move(Settings.WIDTH/2f,Settings.HEIGHT/2f);
        cardField.set(popup,card);
        var toggleField=SingleCardViewPopup.class.getDeclaredField("upgradeHb");
        toggleField.setAccessible(true);
        var toggle=(Hitbox)toggleField.get(popup);
        toggle.move(Settings.WIDTH/2f,70*Settings.scale);
        popup.isOpen=true;
        SingleCardViewPopup.isViewingUpgrade=false;
        for (int offset:new int[]{-80,65}) {
            // Finger lands on the checkbox or label without a prior hover frame.
            InputHelper.mX=Settings.WIDTH/2;
            InputHelper.mY=Settings.HEIGHT/2;
            popup.update();
            InputHelper.mX=Math.round(toggle.cX+offset*Settings.scale);
            InputHelper.mY=Math.round(toggle.cY);
            InputHelper.justClickedLeft=true;
            popup.update();
            InputHelper.justClickedLeft=false;
            check(popup.isOpen,"touch on upgrade closed the card");
            InputHelper.justReleasedClickLeft=true;
            popup.update();
            InputHelper.justReleasedClickLeft=false;
            check(popup.isOpen && SingleCardViewPopup.isViewingUpgrade==(offset<0),"preview did not toggle");
        }
        InputHelper.mX=InputHelper.mY=5;
        InputHelper.justClickedLeft=true;
        popup.update();
        InputHelper.justClickedLeft=false;
        check(!popup.isOpen,"tap outside after upgrade did not dismiss");
        System.out.println("PASS card preview "+Settings.WIDTH+" checkbox, label, outside tap");
    }

    static void testHistory() throws Exception {
        // Loading the patched class also verifies its branch frames without starting graphics.
        Class.forName("com.megacrit.cardcrawl.screens.runHistory.RunHistoryScreen",false,
            ModClicks.class.getClassLoader()).getDeclaredMethods();
        var run=new RunData();
        var format=new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.ROOT);
        run.local_time="20250104130000";
        run.timestamp="1735999999";
        check(HistoryDate.label(format,run).equals("2025-01-04 13:00"),"adjacent timestamp fields");
        run.local_time="20250230130000";
        String fallback=format.format(new Date(1735999999000L));
        check(HistoryDate.label(format,run).equals(fallback),"invalid calendar date");
        run.local_time=null;
        check(HistoryDate.label(format,run).equals(fallback),"legacy timestamp");
        run.timestamp="broken";
        check(HistoryDate.label(format,run).equals("?"),"preserve dropdown row on bad timestamp");
        System.out.println("PASS run history local time, legacy time, invalid dates and placeholder");
    }

    static void run(int width) throws Exception {
        Settings.WIDTH=width;
        Settings.HEIGHT=width==1280 ? 720 : 1080;
        Settings.scale=Settings.HEIGHT/1080f;
        Settings.isTouchScreen=true;
        var prefs=new Prefs() { @Override public void flush() { flushes++; } };
        CardCrawlGame.saveSlotPref=prefs;
        CardCrawlGame.characterManager=new CharacterManager();
        CardCrawlGame.sound=new SoundMaster();
        menu=new MainMenuScreen();
        menu.screen=MainMenuScreen.CurScreen.MAIN_MENU;
        menu.statsScreen=new StatsScreen();
        menu.buttons=new ArrayList<>();
        var setup=MainMenuScreen.class.getDeclaredMethod("setMainMenuButtons");
        setup.setAccessible(true);
        setup.invoke(menu);
        check(menu.buttons.stream().noneMatch(b->b.result==MenuButton.ClickResult.PATCH_NOTES),"patch notes");
        var button=menu.buttons.get(2);
        var label=MenuButton.class.getDeclaredField("label");
        label.setAccessible(true);
        check(button instanceof ModMenu.Entry && "Mods".equals(label.get(button)),"missing Mods");
        check(menu.buttons.get(1).result==MenuButton.ClickResult.SETTINGS,"settings moved");
        check(menu.buttons.get(menu.buttons.size()-1).result==MenuButton.ClickResult.RESUME_GAME,"resume moved");
        for (int i=1;i<menu.buttons.size();i++) {
            var prev=menu.buttons.get(i-1).hb;
            var next=menu.buttons.get(i).hb;
            check(prev.y+prev.height<=next.y+0.01f,"overlapping menu buttons");
        }
        String restart="HARMONY_MOD_room_restart";
        String regent="HARMONY_MOD_sts2_regent";
        button.buttonEffect();
        var panel=ModMenu.class.getDeclaredField("panel");
        var rows=ModMenu.class.getDeclaredField("rows");
        panel.setAccessible(true);
        rows.setAccessible(true);
        check(((Hitbox[])rows.get(panel.get(null))).length==3,"dependency rows should be hidden");
        tap(0,-55); // Regent
        tap(440,-205);
        check(flushes==1 && prefs.getBoolean(restart,false) && prefs.getBoolean(regent,false),"enable Regent");
        check(VitaNatives.restarts==1,"enable Regent must restart");
        for (String id:List.of("modthespire","basemod","stslib"))
            check(!prefs.getBoolean("HARMONY_MOD_"+id,false),"saved hidden preference "+id);
        button.buttonEffect();
        CardCrawlGame.mode=CardCrawlGame.GameMode.GAMEPLAY;
        check(ModMenu.gameDelta(0.02f)==0.02f,"speed must default off");
        tap(0,130);
        check(ModMenu.gameDelta(0.02f)==0.02f,"unsaved speed");
        tap(0,240); // Restart
        tap(440,-205);
        check(!prefs.getBoolean(restart,true) && prefs.getBoolean(regent,false),"independent switches");
        check(VitaNatives.restarts==1,"built-in toggle must not restart");
        check(ModMenu.gameDelta(0.02f)==0.04f,"gameplay speed");
        CardCrawlGame.mode=CardCrawlGame.GameMode.CHAR_SELECT;
        check(ModMenu.gameDelta(0.02f)==0.02f,"menu speed");
        CardCrawlGame.mode=CardCrawlGame.GameMode.GAMEPLAY;
        RoomRestart.capture("ignored",null); // disabled hook must not touch the save
        button.buttonEffect();
        tap(0,240);
        tap(0,130);
        tap(-440,-205);
        check(ModMenu.gameDelta(0.02f)==0.04f,"cancel speed");
        check(flushes==2 && !prefs.getBoolean(restart,true),"cancel wrote settings");
        button.buttonEffect();
        tap(0,240);
        InputHelper.pressedEscape=true;
        menu.update();
        check(!InputHelper.pressedEscape && !ModMenu.update(menu) && flushes==2,"escape did not cancel");
        button.buttonEffect();
        tap(0,-205);
        tap(440,-205);
        check(!prefs.getBoolean(regent,true) && !prefs.getBoolean(restart,true),"disable all");
        check(ModMenu.gameDelta(0.02f)==0.02f,"disable speed");
        check(VitaNatives.restarts==2,"disable Regent must restart");
        button.buttonEffect();
        tap(0,240);
        tap(440,-205);
        check(prefs.getBoolean(restart,false) && !ModMenu.update(menu),"restart re-enable or modal dismissal");
        for (int i=0;i<2;i++) {
            button.buttonEffect();
            tap(140+i*230,130);
            tap(440,-205);
            float factor=i==0 ? 1.5f : 2f;
            check(ModMenu.gameDelta(0.02f)==0.02f*factor,"saved speed "+factor);
            check(ModMenu.gameDelta(1f/30f)<=0.1f,"stall guard");
        }
        button.buttonEffect();
        tap(140,130);
        tap(-440,-205);
        check(ModMenu.gameDelta(0.02f)==0.04f && VitaNatives.restarts==2,"cancel rate or unexpected restart");
        prefs.putInteger("HARMONY_MOD_speed_percent",300);
        check(ModMenu.gameDelta(0.02f)==0.04f,"unsupported rate must fall back to 2x");
        System.out.println("PASS Mods "+width+"x"+Settings.HEIGHT+" two speeds, defaults, save, cancel, disable all");
        testPreview();
        testHistory();
    }
}
