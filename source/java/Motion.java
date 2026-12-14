package com.wrakeeb.callscheduler;

import android.animation.*;
import android.graphics.*;
import android.view.*;
import android.view.animation.PathInterpolator;
import android.widget.*;
import java.util.function.IntConsumer;

final class Motion {
    static final PathInterpolator EASE=new PathInterpolator(.2f,.76f,.16f,1);
    static int blend(int a,int b,float f){return Color.argb(255,Math.round(Color.red(a)+(Color.red(b)-Color.red(a))*f),Math.round(Color.green(a)+(Color.green(b)-Color.green(a))*f),Math.round(Color.blue(a)+(Color.blue(b)-Color.blue(a))*f));}
    static void enter(View v,float distance){
        if(!ValueAnimator.areAnimatorsEnabled())return;
        v.animate().cancel();v.setTranslationX(distance);v.setAlpha(.17f);
        v.animate().alpha(1).translationX(0).setDuration(230).setInterpolator(EASE).start();
    }
    static void update(TextView t,String next){
        if(next.contentEquals(t.getText()))return;
        t.animate().cancel();t.setText(next);
        if(ValueAnimator.areAnimatorsEnabled()){
            t.setAlpha(.45f);t.animate().alpha(1).setDuration(155).setInterpolator(EASE).start();
        }
    }
    static final class Slider extends LinearLayout {
        final MainActivity a;final Palette.Colors c;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        final int count;int active;float pos;ValueAnimator animator;
        Slider(MainActivity a,String[] labels,int index,IntConsumer onChange){
            super(a);this.a=a;c=a.c;count=labels.length;active=index;pos=index;
            setOrientation(HORIZONTAL);setGravity(Gravity.CENTER_VERTICAL);a.pad(this,4,4);
            setBackground(a.shape(c.raised,a.sun?30:16,0));setWillNotDraw(false);
            for(int i=0;i<count;i++){
                int k=i;TextView t=a.center(labels[i],14,600,i==index?c.onAccent:c.muted);
                t.setSelected(i==index);t.setMinHeight(a.d(45));a.pad(t,2,4);
                a.touch(t,0,a.sun?26:12,0,()->{
                    if(active==k)return;
                    active=k;
                    for(int j=0;j<count;j++)getChildAt(j).setSelected(j==k);
                    if(animator!=null)animator.cancel();
                    animator=ValueAnimator.ofFloat(pos,k);animator.setDuration(245);animator.setInterpolator(EASE);
                    animator.addUpdateListener(v->{
                        pos=(float)v.getAnimatedValue();invalidate();
                        for(int j=0;j<count;j++){
                            float f=Math.max(0,1-Math.abs(pos-j));
                            ((TextView)getChildAt(j)).setTextColor(blend(c.muted,c.onAccent,f));
                        }
                    });animator.start();onChange.accept(k);
                });
                addView(t,a.weight());
            }
        }
        @Override protected void onDraw(Canvas canvas){
            float x=getPaddingLeft(),w=(getWidth()-2*x)/count,r=a.d(a.sun?28:12);
            float l=x+pos*w;p.setColor(c.accent);
            canvas.drawRoundRect(l,x,l+w,getHeight()-x,r,r,p);
        }
    }
    static final class Knob extends View {
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final Palette.Colors c;
        boolean on;float pos;ValueAnimator animator;
        Knob(MainActivity a,boolean checked){super(a);c=a.c;on=checked;pos=on?1:0;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
        void flip(){
            on=!on;if(animator!=null)animator.cancel();
            animator=ValueAnimator.ofFloat(pos,on?1:0);animator.setDuration(220);animator.setInterpolator(EASE);
            animator.addUpdateListener(v->{pos=(float)v.getAnimatedValue();invalidate();});animator.start();
        }
        @Override protected void onDraw(Canvas canvas){
            float r=getHeight()/2f,w=getWidth();p.setColor(blend(c.border,c.accent,pos));
            canvas.drawRoundRect(0,0,w,getHeight(),r,r,p);p.setColor(blend(c.muted,c.onAccent,pos));
            canvas.drawCircle(r+(w-2*r)*pos,r,r*.75f,p);
        }
    }
}
