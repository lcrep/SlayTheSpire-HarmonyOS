import java.nio.file.*;
import java.util.jar.JarFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import static org.objectweb.asm.Opcodes.*;

/** Adapt the pinned desktop build in the local TeaVM overlay only. */
public final class MobileLayout {
    // In desktop UI units, scaled like the controls. Leave the background and
    // gameplay viewport full width.
    private static final float CORNER = 50f;
    private static final String SETTINGS = "com/megacrit/cardcrawl/core/Settings";

    // Keep the game's sorting, filters and localized output format. Replace the
    // two date conversion paths only, preserving their original branch frames.
    private static int historyDates(MethodNode m) {
        if (!m.name.equals("resetRunsDropdown")) return 0;
        int count=0;
        for (var n:m.instructions.toArray()) {
            if (!(n instanceof MethodInsnNode format) || !format.owner.equals("java/text/SimpleDateFormat")
                    || !format.name.equals("format")) continue;
            var field=n.getPrevious();
            while (field!=null && field.getOpcode()!=GETFIELD && field.getOpcode()>=0) field=field.getPrevious();
            if (!(field instanceof FieldInsnNode f) || !f.owner.endsWith("/screens/stats/RunData")
                    || !(f.getPrevious() instanceof VarInsnNode run) || run.getOpcode()!=ALOAD) continue;
            if (f.name.equals("local_time") && run.getPrevious() instanceof FieldInsnNode parser
                    && parser.name.equals("timestampFormatter")) m.instructions.remove(parser);
            else if (!f.name.equals("timestamp")) continue;
            while (run.getNext()!=n) m.instructions.remove(run.getNext());
            m.instructions.set(n,new MethodInsnNode(INVOKESTATIC,"com/stsvita/backend/HistoryDate","label",
                "(Ljava/text/SimpleDateFormat;L"+f.owner+";)Ljava/lang/String;",false));
            count++;
        }
        return count;
    }

    private static InsnList offset(int op) {
        InsnList code = new InsnList();
        code.add(new LdcInsnNode(CORNER));
        code.add(new FieldInsnNode(GETSTATIC, SETTINGS, "scale", "F"));
        code.add(new InsnNode(FMUL));
        code.add(new InsnNode(op));
        return code;
    }

    // On a touchscreen there is no hover frame before a press. Refresh both
    // toggles before updateInput decides whether a press is outside the popup.
    private static int cardPreview(MethodNode m) {
        if (!m.name.equals("update") || !m.desc.equals("()V")) return 0;
        AbstractInsnNode end=null;
        MethodInsnNode input=null;
        for (var n:m.instructions) {
            if (n instanceof MethodInsnNode call && call.name.equals("updateInput")
                    && call.desc.equals("()V")) input=call;
            if (n.getOpcode()==RETURN) {
                if (end!=null) throw new IllegalStateException("Unexpected popup control flow");
                end=n;
            }
        }
        if (end==null || input==null || !(input.getPrevious() instanceof VarInsnNode self)
                || self.getOpcode()!=ALOAD || self.var!=0) return 0;
        m.instructions.remove(self);
        m.instructions.remove(input);
        m.instructions.insertBefore(end,self);
        m.instructions.insertBefore(end,input);
        return 1;
    }

    private static boolean moveCorners(String name, MethodNode m, AbstractInsnNode n) {
        if (name.equals("screens/mainMenu/MainMenuScreen")) {
            if (m.name.equals("<init>") && n instanceof FieldInsnNode f && f.name.equals("nameEditHb")
                    && f.getOpcode()==GETFIELD && f.getNext() instanceof LdcInsnNode x
                    && Float.valueOf(200f).equals(x.cst)) {
                x.cst = 200f + CORNER;
                return true;
            }
            // All icon, name, hover and hint variants share x - 500 * slider.
            // Keep their original offscreen endpoint when the menu slides away.
            if (m.name.equals("renderNameEdit") && n instanceof LdcInsnNode d
                    && Float.valueOf(500f).equals(d.cst)
                    && n.getNext().getNext() instanceof FieldInsnNode bg && bg.name.equals("bg")
                    && bg.getNext() instanceof FieldInsnNode slider && slider.name.equals("slider")
                    && slider.getNext().getOpcode()==FMUL && slider.getNext().getNext().getOpcode()==FSUB) {
                m.instructions.insertBefore(n, offset(FADD));
                m.instructions.insert(n, offset(FADD));
                return true;
            }
        }
        // The name anchors the title, HP, gold, potions and their hitboxes.
        // Shift it once for both the plain and key/endless layouts.
        boolean panel = name.equals("ui/panels/TopPanel");
        if (panel && m.name.equals("setPlayerName") && n instanceof FieldInsnNode field
                && field.owner.endsWith("/TopPanel") && field.getOpcode()==PUTFIELD && field.name.equals("nameX")) {
            m.instructions.insertBefore(n, offset(FADD));
            return true;
        }
        // The key slot, its three overlays, endless emblem and key pickup effect
        // use the same independent sprite centre.
        if (((panel && m.name.equals("renderName")) ||
                (name.equals("vfx/ObtainKeyEffect") && m.name.equals("<init>")))
                && n instanceof LdcInsnNode x && Float.valueOf(46f).equals(x.cst)
                && n.getPrevious() instanceof LdcInsnNode origin && Float.valueOf(-32f).equals(origin.cst)
                && n.getNext() instanceof FieldInsnNode scale && scale.owner.equals(SETTINGS)
                && scale.name.equals("scale") && scale.getNext().getOpcode()==FMUL) {
            x.cst = 46f + CORNER;
            return true;
        }
        if (!panel) return false;
        // Align the timer hitbox with the right-aligned timer on ultrawide screens.
        if (m.name.equals("<init>") && n instanceof LdcInsnNode x && Float.valueOf(1610f).equals(x.cst)
                && n.getPrevious() instanceof FieldInsnNode hb && hb.name.equals("timerHb")
                && n.getNext() instanceof FieldInsnNode scale && scale.name.equals("scale")
                && scale.getNext().getOpcode()==FMUL) {
            InsnList right = new InsnList();
            right.add(new FieldInsnNode(GETSTATIC, SETTINGS, "WIDTH", "I"));
            right.add(new InsnNode(I2F));
            m.instructions.insertBefore(n, right);
            x.cst = 310f + CORNER;
            m.instructions.insert(scale.getNext(),new InsnNode(FSUB));
            return true;
        }
        if (!(n instanceof FieldInsnNode width) || !width.owner.equals(SETTINGS)
                || !width.name.equals("WIDTH") || width.getOpcode()!=GETSTATIC
                || n.getNext().getOpcode()!=I2F) return false;
        AbstractInsnNode next = n.getNext().getNext();
        // Shared anchors drive both drawing and Hitbox.move. Leave the bar itself untouched.
        boolean icon = m.name.equals("<clinit>") && next instanceof FieldInsnNode w && w.name.equals("ICON_W");
        boolean timer = m.name.equals("render") && next instanceof LdcInsnNode d
                && (Float.valueOf(380f).equals(d.cst) || Float.valueOf(320f).equals(d.cst));
        if (!icon && !timer && !m.name.equals("renderControllerUi")) return false;
        m.instructions.insert(n.getNext(),offset(FSUB));
        return true;
    }

    // Adapt the in-run settings, save/continue and frame lifecycle of the pinned build.
    private static int restartHooks(ClassNode cls, MethodNode m) {
        String root="com/megacrit/cardcrawl/";
        String hook="com/stsvita/backend/RoomRestart";
        int count=0;
        if (cls.name.equals(root+"dungeons/AbstractDungeon") && m.name.equals("reset") && m.desc.equals("()V")) {
            // SaveFile prefers nextRoom over currMapNode, even on the next run's Neow save.
            for (var n:m.instructions.toArray()) {
                if (n instanceof FieldInsnNode f && f.getOpcode()==PUTSTATIC && f.owner.equals(cls.name)
                        && f.name.equals("currMapNode") && f.getPrevious().getOpcode()==ACONST_NULL) {
                    var clear=new InsnList();
                    clear.add(new InsnNode(ACONST_NULL));
                    clear.add(new FieldInsnNode(PUTSTATIC,cls.name,"nextRoom",f.desc));
                    m.instructions.insert(n,clear);
                    count++;
                }
            }
        } else if (cls.name.equals(root+"saveAndContinue/SaveAndContinue") && m.name.equals("save")) {
            for (var n:m.instructions.toArray()) {
                if (n instanceof MethodInsnNode call && call.owner.equals("com/google/gson/Gson")
                        && call.name.equals("toJson")) {
                    InsnList capture=new InsnList();
                    capture.add(new InsnNode(DUP));
                    capture.add(new VarInsnNode(ALOAD,0));
                    capture.add(new MethodInsnNode(INVOKESTATIC,hook,"capture",
                            "(Ljava/lang/String;L"+root+"saveAndContinue/SaveFile;)V",false));
                    m.instructions.insert(n,capture);
                    count++;
                }
            }
        } else if (cls.name.equals(root+"screens/options/SettingsScreen")) {
            if (m.name.equals("render") && m.desc.equals("(Lcom/badlogic/gdx/graphics/g2d/SpriteBatch;)V")) {
                var guard=new InsnList();
                var normal=new LabelNode();
                guard.add(new MethodInsnNode(INVOKESTATIC,hook,"hideSettings","()Z",false));
                guard.add(new JumpInsnNode(IFEQ,normal));
                guard.add(new InsnNode(RETURN));
                guard.add(normal);
                guard.add(new FrameNode(F_SAME,0,null,0,null));
                m.instructions.insert(guard);
                count++;
            }
            if (m.name.equals("open") && m.desc.equals("(Z)V")) {
                m.instructions.insert(new MethodInsnNode(INVOKESTATIC,hook,"onOpen","()V",false));
                return 1;
            }
            for (var n:m.instructions.toArray()) {
                if (!(n instanceof MethodInsnNode call) || !call.owner.equals(root+"screens/options/OptionsPanel")) continue;
                if (m.name.equals("update") && call.name.equals("update") && call.desc.equals("()V")) {
                    m.instructions.set(n,new MethodInsnNode(INVOKESTATIC,hook,"update","(L"+call.owner+";)V",false));
                    count++;
                } else if (m.name.equals("render") && call.name.equals("render")
                        && call.desc.equals("(Lcom/badlogic/gdx/graphics/g2d/SpriteBatch;)V")) {
                    var draw=new InsnList();
                    draw.add(new VarInsnNode(ALOAD,1));
                    draw.add(new MethodInsnNode(INVOKESTATIC,hook,"render",call.desc,false));
                    m.instructions.insert(n,draw);
                    count++;
                }
            }
        } else if (cls.name.equals(root+"core/CardCrawlGame")) {
            for (var n:m.instructions.toArray()) {
                if (m.name.equals("create") && n instanceof FieldInsnNode f && f.getOpcode()==PUTSTATIC
                        && f.name.equals("saveSlotPref")) {
                    m.instructions.insert(n,new MethodInsnNode(INVOKESTATIC,"com/stsvita/backend/ModMenu","applyRecovery","()V",false));
                    count++;
                }
                if (!(n instanceof MethodInsnNode call)) continue;
                if (m.name.equals("render") && call.owner.equals(root+"core/ExceptionHandler")
                        && call.name.equals("handleException")) {
                    m.instructions.insertBefore(n,new MethodInsnNode(INVOKESTATIC,"com/stsvita/backend/VitaNatives","gameFailed","()V",false));
                    count++;
                }
                // The desktop render guard returns before glClear on a >100ms frame.
                // Harmony still swaps that buffer, which can show the old settings page.
                // Use the backend's capped delta (1/30s) only for this guard.
                if (m.name.equals("render") && m.desc.equals("()V")
                        && call.owner.equals("com/badlogic/gdx/Graphics")
                        && call.name.equals("getRawDeltaTime") && call.desc.equals("()F")
                        && n.getNext() instanceof LdcInsnNode limit && Float.valueOf(0.1f).equals(limit.cst)
                        && limit.getNext().getOpcode()==FCMPL && limit.getNext().getNext().getOpcode()==IFLE) {
                    call.name="getDeltaTime";
                    count++;
                } else if (m.name.equals("update") && call.owner.equals(cls.name) && call.name.equals("updateFade")) {
                    m.instructions.insertBefore(n,new MethodInsnNode(INVOKESTATIC,hook,"beginReset","()V",false));
                    count++;
                } else if (m.name.equals("create") && call.name.equals("retroactiveUnlock")) {
                    m.instructions.insert(n,new MethodInsnNode(INVOKESTATIC,hook,"addProfile","()V",false));
                    count++;
                } else if (m.name.equals("render") && call.name.equals("end") && call.owner.endsWith("/SpriteBatch")) {
                    m.instructions.insertBefore(n,new InsnNode(DUP));
                    m.instructions.insertBefore(n,new MethodInsnNode(INVOKESTATIC,hook,"cover","(L"+call.owner+";)V",false));
                    count++;
                } else if (m.name.equals("update") && call.owner.equals(root+"screens/mainMenu/MainMenuScreen")
                        && call.name.equals("update") && call.desc.equals("()V")) {
                    m.instructions.set(n,new MethodInsnNode(INVOKESTATIC,hook,"updateMenu","(L"+call.owner+";)V",false));
                    count++;
                } else if (m.name.equals("loadPlayerSave") && call.owner.equals(root+"saveAndContinue/SaveAndContinue")
                        && call.name.equals("loadSaveFile") && call.getOpcode()==INVOKESTATIC) {
                    m.instructions.set(n,new MethodInsnNode(INVOKESTATIC,hook,"load",call.desc,false));
                    count++;
                }
            }
        }
        return count;
    }

    private static int modHooks(ClassNode cls, MethodNode m) {
        String main="com/megacrit/cardcrawl/screens/mainMenu/MainMenuScreen";
        String button="com/megacrit/cardcrawl/screens/mainMenu/MenuButton";
        String mods="com/stsvita/backend/ModMenu";
        String batch="Lcom/badlogic/gdx/graphics/g2d/SpriteBatch;";
        if (cls.name.equals(button) && m.name.equals("setLabel") && m.desc.equals("()V")) {
            // Use the actual label when the game measures the button's touch target.
            var code=new InsnList();
            var normal=new LabelNode();
            code.add(new VarInsnNode(ALOAD,0));
            code.add(new TypeInsnNode(INSTANCEOF,mods+"$Entry"));
            code.add(new JumpInsnNode(IFEQ,normal));
            code.add(new VarInsnNode(ALOAD,0));
            code.add(new LdcInsnNode("Mods"));
            code.add(new FieldInsnNode(PUTFIELD,button,"label","Ljava/lang/String;"));
            code.add(new InsnNode(RETURN));
            code.add(normal);
            code.add(new FrameNode(F_SAME,0,null,0,null));
            m.instructions.insert(code);
            return 1;
        }
        if (!cls.name.equals(main)) return 0;
        if (m.name.equals("setMainMenuButtons") && m.desc.equals("()V")) {
            int changes=0;
            // Reuse the game's running button index, including when a save can be resumed.
            for (var n:m.instructions.toArray()) {
                if (!(n instanceof FieldInsnNode f) || !f.owner.equals(button+"$ClickResult")
                        || !(f.name.equals("PATCH_NOTES") || f.name.equals("SETTINGS")) || !(n.getNext() instanceof VarInsnNode idx)
                        || idx.getOpcode()!=ILOAD || !(idx.getNext() instanceof IincInsnNode inc)
                        || inc.var!=idx.var || inc.incr!=1) continue;
                var end=inc.getNext().getNext();
                if (!(end instanceof MethodInsnNode add) || !add.name.equals("add")
                        || end.getNext().getOpcode()!=POP) continue;
                if (f.name.equals("PATCH_NOTES")) {
                    // Remove buttons.add(new MenuButton(PATCH_NOTES,index++)) including the index increment.
                    var start=n.getPrevious().getPrevious().getPrevious().getPrevious();
                    if (start.getOpcode()!=ALOAD || start.getNext().getOpcode()!=GETFIELD
                            || start.getNext().getNext().getOpcode()!=NEW || n.getPrevious().getOpcode()!=DUP)
                        throw new IllegalStateException("Unexpected patch button");
                    var after=end.getNext().getNext();
                    while (start!=after) {
                        var next=start.getNext();
                        m.instructions.remove(start);
                        start=next;
                    }
                    changes++;
                    continue;
                }
                var code=new InsnList();
                code.add(new VarInsnNode(ALOAD,0));
                code.add(new VarInsnNode(ILOAD,idx.var));
                code.add(new IincInsnNode(idx.var,1));
                code.add(new MethodInsnNode(INVOKESTATIC,mods,"add","(L"+main+";I)V",false));
                m.instructions.insert(end.getNext(),code);
                changes++;
            }
            return changes;
        } else if (m.name.equals("update") && m.desc.equals("()V")) {
            var guard=new InsnList();
            var normal=new LabelNode();
            guard.add(new VarInsnNode(ALOAD,0));
            guard.add(new MethodInsnNode(INVOKESTATIC,mods,"update","(L"+main+";)Z",false));
            guard.add(new JumpInsnNode(IFEQ,normal));
            guard.add(new InsnNode(RETURN));
            guard.add(normal);
            guard.add(new FrameNode(F_SAME,0,null,0,null));
            m.instructions.insert(guard);
            return 1;
        } else if (m.name.equals("render") && m.desc.equals("("+batch+")V")) {
            int count=0;
            for (var n:m.instructions.toArray()) if (n.getOpcode()==RETURN) {
                m.instructions.insertBefore(n,new VarInsnNode(ALOAD,1));
                m.instructions.insertBefore(n,new MethodInsnNode(INVOKESTATIC,mods,"render",m.desc,false));
                count++;
            }
            return count;
        }
        return 0;
    }

    private static void patch(JarFile game, Path out, String name, int expected) throws Exception {
        String file = "com/megacrit/cardcrawl/" + name + ".class";
        ClassNode cls = new ClassNode();
        try (var stream = game.getInputStream(game.getJarEntry(file))) {
            new ClassReader(stream).accept(cls,0);
        }
        int count = 0;
        for (var method : cls.methods) {
            if (name.equals("screens/runHistory/RunHistoryScreen")) count+=historyDates(method);
            if (name.equals("screens/SingleCardViewPopup")) count+=cardPreview(method);
            count+=restartHooks(cls,method);
            count+=modHooks(cls,method);
            for (var n : method.instructions.toArray()) {
                if (moveCorners(name,method,n)) count++;
                // Both the initial preferences and options screen must use the same fallback.
                if (n instanceof LdcInsnNode key && "Touchscreen Enabled".equals(key.cst)
                        && n.getNext().getOpcode() == ICONST_0
                        && n.getNext().getNext() instanceof MethodInsnNode call
                        && call.name.equals("getBoolean") && call.desc.equals("(Ljava/lang/String;Z)Z")) {
                    method.instructions.set(n.getNext(),new InsnNode(ICONST_1));
                    count++;
                }
                if (name.equals("ui/buttons/EndTurnButton") && method.name.equals("<init>")
                        && n instanceof LdcInsnNode size && Float.valueOf(110f).equals(size.cst)
                        && size.getNext() instanceof FieldInsnNode scale && scale.name.equals("scale")) {
                    size.cst = 126f;
                    count++;
                }
                if (name.equals("helpers/input/InputHelper") && method.name.equals("updateFirst")
                        && method.desc.equals("()V") && n.getOpcode()==RETURN) {
                    method.instructions.insertBefore(n,new MethodInsnNode(INVOKESTATIC,
                        "com/stsvita/backend/HarmonyTouch","afterPoll","()V",false));
                    count++;
                }
            }
        }
        if (count!=expected) throw new IllegalStateException(name+" unexpected matches "+count);
        ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cls.accept(cw);
        Path dest=out.resolve(file);
        Files.createDirectories(dest.getParent());
        Files.write(dest,cw.toByteArray());
    }
    public static void main(String[] args) throws Exception {
        try (var game = new JarFile(args[0])) {
            Path out = Path.of(args[1]);
            patch(game,out,"screens/mainMenu/MainMenuScreen",16);
            patch(game,out,"screens/runHistory/RunHistoryScreen",2);
            patch(game,out,"screens/mainMenu/MenuButton",1);
            patch(game,out,"screens/SingleCardViewPopup",1);
            patch(game,out,"ui/panels/TopPanel",17);
            patch(game,out,"vfx/ObtainKeyEffect",1);
            patch(game,out,"core/Settings",2);
            patch(game,out,"core/CardCrawlGame",8);
            patch(game,out,"dungeons/AbstractDungeon",1);
            patch(game,out,"saveAndContinue/SaveAndContinue",1);
            patch(game,out,"screens/options/SettingsScreen",4);
            patch(game,out,"screens/options/GiantToggleButton",1);
            patch(game,out,"ui/buttons/EndTurnButton",1);
            patch(game,out,"helpers/input/InputHelper",2);
        }
    }
}
