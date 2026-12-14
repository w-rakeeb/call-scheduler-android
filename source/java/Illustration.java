package com.wrakeeb.callscheduler;

import android.content.Context;
import android.graphics.*;
import android.view.View;

final class Illustration extends View {
    final Palette.Colors colors;final Glyph g;
    static final int[][] STARS={{24,40,4},{174,60,3},{17,92,2},{155,14,2}};
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    Illustration(Context context,Palette.Colors c,boolean history){
        super(context);colors=c;g=new Glyph(history?Glyph.Mark.RESTORE:Glyph.Mark.PHONE,c.accent);
    }
    void circle(Canvas canvas,float x,float y,float r,int fill){
        p.setStyle(Paint.Style.FILL);p.setColor(fill);canvas.drawCircle(x,y,r,p);
    }
    void stroke(int color,float width){p.setColor(color);p.setStrokeCap(Paint.Cap.ROUND);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);}
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);canvas.scale(getWidth()/198f,getHeight()/142f);
        Palette.Colors c=colors;
        circle(canvas,99,70,66,c.surface);stroke(c.border,1);
        canvas.drawCircle(99,70,65,p);
        circle(canvas,99,70,51,c.wash);
        for(int i=0;i<12;i++){
            canvas.save();canvas.rotate(i*30,99,70);stroke(i%3==0?c.accent:c.muted,i%3==0?2:1.3f);
            canvas.drawLine(99,11,99,i%3==0?16:13,p);canvas.restore();
        }
        g.setBounds(70,41,128,99);g.draw(canvas);
        circle(canvas,139,105,26,c.background);circle(canvas,139,105,22,c.accent);
        stroke(c.onAccent,2.7f);canvas.drawLine(139,93,139,105,p);canvas.drawLine(139,105,148,110,p);
        for(int[] pt:STARS){
            int x=pt[0],y=pt[1],r=pt[2];stroke(c.accent,1.7f);canvas.drawLine(x-r,y,x+r,y,p);canvas.drawLine(x,y-r,x,y+r,p);
        }
    }
}
