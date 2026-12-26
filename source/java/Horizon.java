package com.wrakeeb.callscheduler;

import android.graphics.*;
import android.view.View;

// A signal trace beside the active caller. Drawn in the selected palette at any density.
final class Horizon extends View {
    private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final float[] bars={.12f,.25f,.17f,.43f,.7f,.35f,.89f,.64f,.24f,.44f,.22f,.11f};
    float progress=1;
    Horizon(MainActivity a){
        super(a);ink.setColor(a.c.accent);ink.setStrokeCap(Paint.Cap.ROUND);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    @Override protected void onDraw(Canvas canvas){
        float step=getWidth()/(float)bars.length,cy=getHeight()*.5f;
        ink.setStrokeWidth(step*.55f);
        for(int i=0;i<bars.length;i++){
            ink.setAlpha(i<progress*bars.length?245:82);
            float x=(i+.5f)*step,dy=cy*bars[i];
            canvas.drawLine(x,cy-dy,x,cy+dy,ink);
        }
    }
}
