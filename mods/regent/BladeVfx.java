package com.stsvita.backend;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

/** A single visual sword follows the Regent. Gameplay remains in the Workshop cards. */
public final class BladeVfx {
    private static TextureRegion blade, glow, shine, outline, decoration, hilt, ornate;
    private static TextureRegion star, spike, ray, trail;
    private static float time, age, flash, strike, targetX, targetY, power;
    private static boolean active;
    private static boolean texturesUnavailable;

    public static void reset() {
        active=false;
        time=age=flash=strike=targetX=targetY=power=0;
    }

    public static void forge(int damage) {
        active=true;
        power=Math.min(1f,Math.max(0,damage)/200f);
        flash=1;
    }

    public static void attack(int damage, AbstractMonster target) {
        if (!active) forge(damage);
        if (target==null) {
            for (AbstractMonster m:AbstractDungeon.getMonsters().monsters) {
                if (!m.isDeadOrEscaped()) { target=m; break; }
            }
        }
        if (target==null) return;
        targetX=target.hb.cX;
        targetY=target.hb.cY;
        strike=1;
    }

    private static TextureRegion load(String name) {
        var texture=ImageMaster.loadImage("sts2_regent/images/blade/"+name+".png");
        if (texture==null) {
            texturesUnavailable=true;
            VitaNatives.log("[BladeVfx] Cannot load "+name+".png, skipping sword visuals this session");
            return null;
        }
        return new TextureRegion(texture);
    }

    // Cubic control points from the Godot Path2D, with Y inverted for libGDX.
    private static final float[] X={-17,-17,103,140,177,19,19,19,-119,-159,-199,-18,-18};
    private static final float[] Y={120,120,72,283,494,629,629,629,682,459,236,120,120};
    private static float curve(float[] points,float phase) {
        int i=(int)phase*3;
        float t=phase-(int)phase,u=1-t;
        return u*u*u*points[i]+3*u*t*(u*points[i+1]+t*points[i+2])+t*t*t*points[i+3];
    }

    // Godot layer centres are relative to the guard, with +Y down. SpriteBatch
    // measures the pivot from the bottom left. Keep the texture UVs upright.
    private static void layer(Batch batch, TextureRegion sprite, float x,float y,
                              float cx,float cy,float w,float h,float scale,float angle) {
        float originX=w*.5f-cx, originY=h*.5f+cy;
        batch.draw(sprite,x-originX,y-originY,originX,originY,w,h,scale,scale,angle);
    }

    private static void drawSword(Batch batch,float x,float y,float size,float angle) {
        int src=batch.getBlendSrcFunc(), dst=batch.getBlendDstFunc();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA,GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(.70f,.90f,.85f,.92f);
        layer(batch,blade,x,y,0,-535,200,944,size,angle);

        // The shine and outline are black-backed intensity masks, not RGBA sprites.
        batch.setBlendFunction(GL20.GL_SRC_ALPHA,GL20.GL_ONE);
        batch.setColor(.08f,.26f,.91f,.28f);
        layer(batch,shine,x,y,-48,-497,96,944,size,angle);
        batch.setColor(.37f,.68f,1,.89f);
        layer(batch,outline,x,y,3,-545.5f,326,959,size,angle);
        batch.setColor(.10f,.50f,.92f,.04f+.36f*flash);
        layer(batch,glow,x,y,3,-550,378,992,size,angle);
        for (int i=0;i<7;i++) {
            float phase=time*1.8f+i*2.4f;
            batch.setColor(.58f,.91f,1,.34f+.26f*MathUtils.sin(phase));
            layer(batch,star,x,y,45*MathUtils.cos(phase*.6f),-300-53*i,17,20,size,angle);
        }

        // The flare is centred on the blade side of the guard. Rotate the
        // two cross rays around this point even during the attack swing.
        // NSovereignBladeVfx.Forge selects Hilt2 at 30% of the 200 damage cap.
        boolean useOrnate=power>=.30f;
        float flare=(useOrnate?100:155)*size;
        float lightX=x-MathUtils.sinDeg(angle)*flare;
        float lightY=y+MathUtils.cosDeg(angle)*flare;
        float pulse=.94f+.06f*MathUtils.sin(4*time);
        // Keep the cutout of star_center behind the guard and the hot white
        // core just inside the blade. The broader blue halo stays translucent.
        batch.setColor(.23f,.73f,1,.68f*pulse);
        layer(batch,star,lightX,lightY,0,20,645,570,size,angle);
        batch.setColor(.45f,.89f,1,.92f*pulse);
        layer(batch,star,lightX,lightY,0,36,390,355,size,angle);
        batch.setColor(.92f,.99f,1,pulse);
        layer(batch,star,lightX,lightY,0,54,238,250,size,angle);
        layer(batch,ray,x,y,0,-100,14,1050,size,angle);
        layer(batch,spike,lightX,lightY,0,0,55,632,size,angle+90);
        batch.setColor(.72f,.94f,1,.95f*pulse);
        layer(batch,spike,lightX,lightY,0,0,39,480,size,angle+72);

        batch.setBlendFunction(GL20.GL_SRC_ALPHA,GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(1,1,1,1);
        layer(batch,decoration,x,y,0,-781,83,159,size,angle);
        if (useOrnate) {
            layer(batch,ornate,x,y,0,-7,423,485,size,angle);
        } else {
            layer(batch,hilt,x,y,6,60,495,396,size,angle);
        }
        batch.setBlendFunction(src,dst);
    }

    public static void render(AbstractPlayer p, SpriteBatch batch) {
        if (!active || texturesUnavailable || p!=AbstractDungeon.player ||
                AbstractDungeon.getCurrRoom().phase!=AbstractRoom.RoomPhase.COMBAT) return;
        if (blade==null) {
            blade=load("blade");
            glow=load("blade_glow");
            shine=load("blade_shine");
            outline=load("outline_mask");
            decoration=load("decoration");
            hilt=load("hilt");
            ornate=load("hilt_2");
            star=load("star_center");
            spike=load("spike");
            ray=load("spike_2");
            trail=load("trail");
            if (texturesUnavailable) return;
            VitaNatives.log("[BladeVfx] Sword textures ready");
        }
        float dt=Math.min(.05f,Gdx.graphics.getDeltaTime());
        time+=dt;
        age=Math.min(1,age+dt*4);
        flash=Math.max(0,flash-dt*2);
        strike=Math.max(0,strike-dt/.65f);
        float s=Settings.scale, phase=(time*.32f)%4;
        float x=p.hb.cX+s*(222+curve(X,phase)*.22f);
        float y=p.hb.cY+s*(229+curve(Y,phase)*.08f);
        float angle=-90+2.25f*MathUtils.sin(time*2);
        float size=s*.223f*(.9f+1.1f*power)*age*(1+.2f*flash);
        float hit=0;
        if (strike>0) {
            float t=1-strike;
            float f=Math.min(1,Math.min(t/.38f,strike/.44f));
            f=f*f*(3-2*f);
            float slash=Math.min(1,Math.max(0,(t-.32f)/.26f));
            x+=(targetX-450*size-x)*f;
            y+=(targetY-y+(1-2*slash)*65*s)*f+80*s*4*f*(1-f);
            angle+=f*(30-105*slash);
            hit=Math.max(0,1-Math.abs(t-.46f)*7);
        }
        float saved=batch.getPackedColor();
        if (strike>0) {
            batch.setColor(1,.58f,.15f,.65f);
            batch.draw(trail,x-1050,y-130,1050,130,1100,260,size,size,angle+90);
        }
        drawSword(batch,x,y,size,angle);
        float burst=Math.max(flash,hit);
        if (burst>0) {
            float cx=hit>flash?targetX:x, cy=hit>flash?targetY:y;
            batch.setColor(1,.78f,.3f,burst);
            for (int i=0;i<10;i++) {
                float a=i*2.4f,r=(1-burst)*(70+i*8)*s;
                layer(batch,star,cx+r*(float)Math.cos(a),cy+r*(float)Math.sin(a),
                      0,0,15,44,s*burst,-a*57.3f);
            }
        }
        batch.setColor(saved);
    }
}
