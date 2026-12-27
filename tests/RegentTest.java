import java.nio.file.*;
import java.lang.reflect.Proxy;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.megacrit.cardcrawl.characters.AbstractPlayer.PlayerClass;
import com.megacrit.cardcrawl.cards.AbstractCard.CardColor;
import com.megacrit.cardcrawl.helpers.CardLibrary.LibraryType;
import sts2regent.character.RegentCharacter.Meta;
import com.stsvita.backend.RegentRuntime;
import com.stsvita.backend.BladeVfx;
import s2regents.spine42.AnimationState;
import s2regents.spine42.AnimationStateData;
import s2regents.spine42.Skeleton;
import s2regents.spine42.SkeletonBinary;
import s2regents.spine42.attachments.AttachmentLoader;
import s2regents.spine42.attachments.MeshAttachment;
import s2regents.spine42.attachments.RegionAttachment;

/** Verify the actual linked bytecode in an isolated JVM before running TeaVM. */
class RegentTest {
    static void checkRoomReset(Path root,String owner,String method) throws Exception {
        var type=new ClassNode();
        new ClassReader(Files.readAllBytes(root.resolve("com/megacrit/cardcrawl/"+owner+".class")))
            .accept(type,ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        var code=type.methods.stream().filter(m->m.name.equals(method)).findFirst().orElseThrow().instructions;
        var first=code.getFirst();
        while (first!=null && first.getOpcode()<0) first=first.getNext();
        if (!(first instanceof MethodInsnNode call) || !call.owner.equals("com/stsvita/backend/BladeVfx")
                || !call.name.equals("reset")) throw new AssertionError("Missing early blade reset in "+method);

        var active=BladeVfx.class.getDeclaredField("active");
        active.setAccessible(true);
        BladeVfx.forge(80);
        if (!active.getBoolean(null)) throw new AssertionError("Forge did not activate sword");
        BladeVfx.reset();
        if (active.getBoolean(null)) throw new AssertionError("Sword survived room change");
    }

    // Read the real rig and advance its timelines without creating GPU textures.
    static void checkRig() throws Exception {
        var loader=(AttachmentLoader)Proxy.newProxyInstance(AttachmentLoader.class.getClassLoader(),
            new Class<?>[]{AttachmentLoader.class},(proxy,method,args)->{
                String name=(String)args[1];
                if (method.getReturnType()==RegionAttachment.class)
                    return new RegionAttachment(name) { public void updateRegion() {} };
                if (method.getReturnType()==MeshAttachment.class)
                    return new MeshAttachment(name) { public void updateRegion() {} };
                return method.getReturnType().getConstructor(String.class).newInstance(name);
            });
        try (var stream=RegentTest.class.getResourceAsStream("/sts2_regent/images/character/rig/monster.skel")) {
            if (stream==null) throw new AssertionError("Missing Regent skeleton");
            var data=new SkeletonBinary(loader).readSkeletonData(stream);
            for (String name:new String[]{"idle_loop","cast","attack_sovereign","die"}) {
                if (data.findAnimation(name)==null) throw new AssertionError("Missing animation "+name);
            }
            for (var animation:data.getAnimations()) {
                var skeleton=new Skeleton(data);
                var state=new AnimationState(new AnimationStateData(data));
                state.setAnimation(0,animation.getName(),false);
                // Long clips exercise curve indices beyond the signed byte range.
                int frames=(int)Math.ceil(animation.getDuration()*60);
                for (int frame=0;frame<=frames;frame++) {
                    state.update(frame==0 ? 0f : 1f/60);
                    state.apply(skeleton);
                    skeleton.updateWorldTransform(Skeleton.Physics.update);
                    for (var bone:skeleton.getBones()) {
                        if (!Float.isFinite(bone.getWorldX()) || !Float.isFinite(bone.getWorldY()))
                            throw new AssertionError("Invalid bone position in "+animation.getName());
                    }
                }
            }
        }
        System.out.println("PASS Regent skeleton, idle, cast, sword attack and death timelines");
    }

    // Record draw calls without a GPU. At -90 degrees, the local top of the
    // blade must project to the right of the guard, with its base touching it.
    static void checkSword(int damage,String expectedHilt) throws Exception {
        var sprites=new java.util.IdentityHashMap<TextureRegion,String>();
        for (String name:new String[]{"blade","hilt","ornate","outline","shine","spike"}) {
            var field=BladeVfx.class.getDeclaredField(name);
            field.setAccessible(true);
            var region=new TextureRegion();
            sprites.put(region,name);
            field.set(null,region);
        }
        var drawn=new java.util.ArrayList<String>();
        int[] blend={GL20.GL_SRC_ALPHA,GL20.GL_ONE_MINUS_SRC_ALPHA};
        Batch batch=(Batch)Proxy.newProxyInstance(Batch.class.getClassLoader(),new Class<?>[]{Batch.class},(proxy,method,a)->{
            switch (method.getName()) {
                case "getBlendSrcFunc": return blend[0];
                case "getBlendDstFunc": return blend[1];
                case "setBlendFunction": blend[0]=(int)a[0]; blend[1]=(int)a[1]; break;
                case "draw":
                    String name=sprites.get(a[0]);
                    if (name==null) break;
                    drawn.add(name);
                    if (name.equals("blade")) {
                        float base=-(float)a[4], tip=base+(float)a[6];
                        if (base<0 || base>80 || tip<950) throw new AssertionError("Reversed or detached blade");
                    } else if ((name.equals("outline") || name.equals("shine")) && blend[1]!=GL20.GL_ONE) {
                        throw new AssertionError("Opaque blade mask");
                    }
            }
            return null;
        });
        BladeVfx.forge(damage);
        var draw=BladeVfx.class.getDeclaredMethod("drawSword",Batch.class,float.class,float.class,float.class,float.class);
        draw.setAccessible(true);
        draw.invoke(null,batch,0f,0f,1f,-90f);
        if (!drawn.equals(java.util.List.of("blade","shine","outline","spike","spike",expectedHilt))
                || blend[1]!=GL20.GL_ONE_MINUS_SRC_ALPHA) throw new AssertionError("Sword at "+damage+": "+drawn);
        BladeVfx.reset();
    }

    public static void main(String[] args) throws Exception {
        checkRig();
        var root=Path.of(args[0]);
        checkRoomReset(root,"dungeons/AbstractDungeon","setCurrMapNode");
        checkRoomReset(root,"characters/AbstractPlayer","preBattlePrep");
        System.out.println("PASS Regent blade reset before room change and battle setup");
        try (var files=Files.walk(root)) {
            for (var file:files.filter(p->p.toString().endsWith(".class")).toList()) {
                String name=root.relativize(file).toString().replace('\\','.').replace('/','.').replace(".class","");
                if (!name.startsWith("LinkRegent")) {
                    Class.forName(name,false,RegentTest.class.getClassLoader()).getDeclaredMethods();
                }
            }
        }
        if (PlayerClass.valueOf("REGENT")!=Meta.REGENT || Meta.REGENT.ordinal()!=4 ||
            CardColor.valueOf("REGENT_ORANGE")!=Meta.CARD_COLOR ||
            LibraryType.valueOf("REGENT_ORANGE")!=Meta.LIBRARY_COLOR) {
            throw new AssertionError("Regent enum bindings");
        }
        RegentRuntime.enabled=true;
        for (PlayerClass hero:PlayerClass.values()) {
            if (RegentRuntime.skipVanillaUnlocks(hero)!=(hero==Meta.REGENT))
                throw new AssertionError("Settlement unlock routing for "+hero);
        }
        RegentRuntime.enabled=false;
        if (RegentRuntime.skipVanillaUnlocks(Meta.REGENT)) throw new AssertionError("Disabled Regent");
        checkSword(59,"hilt");
        checkSword(60,"ornate");
        System.out.println("PASS Regent blade orientation, additive masks and 59/60 hilt transition");
        basemod.BaseMod.initialize();
        com.evacipated.cardcrawl.mod.stslib.StSLib.initialize();
        sts2regent.RegentMod.initialize();
        var tokens=com.stsvita.backend.RegentRuntime.class.getDeclaredMethod("cardTokens",String.class);
        tokens.setAccessible(true);
        String preview="获得 [S] [S] 。 NL 获得 [S] [S] [S] 。 NL 获得 [W] 与 [S] 。";
        if (!"获得 [B] [B] 。 NL 获得 [B] [B] [B] 。 NL 获得 [W] 与 [B] 。".equals(tokens.invoke(null,preview))) {
            throw new AssertionError("Venerate, upgraded Venerate and mixed energy/star icons");
        }
        System.out.println("PASS Regent class verification, enum bindings and initializers");
    }
}
