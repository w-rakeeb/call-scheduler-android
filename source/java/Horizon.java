package com.wrakeeb.callscheduler;

import android.graphics.*;
import android.view.View;

// Landscape for the Daybreak clock, drawn at device resolution.
final class Horizon extends View {
    final Palette.Colors c;final boolean dark;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path path=new Path();
    final Shader skyGradient,glow;
    static final float[] DEPTH={.56f,.32f,.12f};
    float progress;
    Horizon(MainActivity a){
        super(a);c=a.c;dark=a.dark;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        int sky=Motion.blend(c.surface,c.accent,dark?.07f:.11f);
        skyGradient=new LinearGradient(0,0,0,174,sky,Motion.blend(c.background,c.accent,.43f),Shader.TileMode.CLAMP);
        glow=new RadialGradient(248,108,110,new int[]{c.accent,c.accent&0x58ffffff,c.accent&0x00ffffff},new float[]{0,.47f,1},Shader.TileMode.CLAMP);
    }
    @Override protected void onDraw(Canvas g){
        int w=getWidth(),h=getHeight();if(w==0||h==0)return;
        if(!g.isHardwareAccelerated()){
            path.reset();float r=getResources().getDisplayMetrics().density*26;
            path.addRoundRect(0,0,w,h,r,r,Path.Direction.CW);g.clipPath(path);
        }
        g.scale(w/330f,h/174f);
        p.setShader(skyGradient);
        g.drawRect(0,0,330,174,p);p.setShader(null);
        float y=108-progress*30,x=248;
        g.save();g.translate(0,y-108);p.setShader(glow);
        g.drawCircle(x,108,110,p);p.setShader(null);g.restore();
        p.setStyle(Paint.Style.STROKE);p.setColor((c.accent&0xffffff)|0x55000000);p.setStrokeWidth(.7f);
        for(int i=1;i<4;i++)g.drawCircle(x,y,39+i*15,p);
        p.setStyle(Paint.Style.FILL);p.setColor(Motion.blend(c.accent,Color.WHITE,dark?.23f:.51f));
        g.drawCircle(x,y,34,p);
        for(int i=0;i<3;i++){
            path.reset();path.moveTo(-5,115+i*8);
            if(i==0){path.cubicTo(87,148,138,72,202,109);path.cubicTo(244,136,289,86,338,89);}
            if(i==1){path.cubicTo(73,101,116,151,191,129);path.cubicTo(245,113,290,115,338,100);}
            if(i==2){path.cubicTo(75,171,116,103,208,139);path.cubicTo(269,164,286,124,338,128);}
            path.lineTo(338,180);path.lineTo(-5,180);path.close();
            p.setColor(Motion.blend(c.background,c.accent,DEPTH[i]));g.drawPath(path,p);
        }
        p.setColor(c.accent);
        for(int j=0;j<24;j++){
            double angle=Math.toRadians(201+j*5.5);
            g.drawCircle(x+73*(float)Math.cos(angle),y+73*(float)Math.sin(angle),j%4==0?1.5f:.7f,p);
        }
    }
}
