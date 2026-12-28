package com.wrakeeb.callscheduler;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.res.*;
import android.database.Cursor;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.*;
import android.telecom.PhoneAccountHandle;
import android.text.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.function.*;
import org.json.*;
import static com.wrakeeb.callscheduler.Glyph.Mark.*;

public final class MainActivity extends Activity {
    static final int W=-1,H=-2;
    Engine engine;Store store;SharedPreferences prefs;
    Palette theme;Palette.Colors c;boolean dark;
    final Map<Palette,Typeface> fonts=new HashMap<>();
    int page,tab,filter;String query="";
    boolean searching,advanced,resumed;
    LinearLayout root,body;ScrollView scroller;Dialog sheet;
    EditText nameField,numberField,extField,noteField;
    Plan draft;long selected;String original;
    int[] exportIds;boolean exportTemplates,exportHistory;
    ZoneId zone=ZoneId.systemDefault();
    final Handler handler=new Handler(Looper.getMainLooper());
    final SharedPreferences.OnSharedPreferenceChangeListener changes=(p,k)->{
        if(resumed&&page==0&&("history".equals(k)||"testAt".equals(k)))handler.post(()->{if(resumed&&page==0)render(true);});
    };
    @Override public void onCreate(Bundle b){
        super.onCreate(b);engine=new Engine(this);store=engine.store;prefs=store.prefs;
        if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
        getOnBackInvokedDispatcherCompat();
        if(b!=null){
            protectExport=b.getBoolean("protect");exportIds=b.getIntArray("exportIds");
            exportTemplates=b.getBoolean("templates");exportHistory=b.getBoolean("events");photoNumber=b.getString("photo");
            page=b.getInt("page");tab=b.getInt("tab");selected=b.getLong("selected");draft=Store.decode(b.getString("draft"));
            original=b.getString("original");advanced=b.getBoolean("advanced");
        }
        if(b!=null)pattern=Store.decode(b.getString("pattern"));if(page==4&&pattern==null)page=1; if(page==1&&draft==null)page=0;
        privacy();engine.restore();ScheduleWidget.refresh(this);
    }
    void getOnBackInvokedDispatcherCompat(){
        if(Build.VERSION.SDK_INT>=33)getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,this::back);
    }
    // Android 8–12 legacy entry point. Android 13+ registers OnBackInvokedCallback above.
    @android.annotation.SuppressLint("GestureBackNavigation")
    @Override public void onBackPressed(){back();}
    @Override protected void onSaveInstanceState(Bundle b){
        capture();super.onSaveInstanceState(b);b.putInt("page",page);b.putInt("tab",tab);
        b.putBoolean("protect",protectExport);if(exportIds!=null)b.putIntArray("exportIds",exportIds);
        b.putBoolean("templates",exportTemplates);b.putBoolean("events",exportHistory);b.putString("photo",photoNumber);
        b.putLong("selected",selected);b.putString("original",original);b.putBoolean("advanced",advanced);
        if(pattern!=null)b.putString("pattern",Store.encode(pattern));if(draft!=null)b.putString("draft",Store.encode(draft));
    }
    @Override public void onResume(){
        super.onResume();resumed=true;privacy();prefs.registerOnSharedPreferenceChangeListener(changes);
        if(locked()){lockScreen();authenticate(false);}else openAfterUnlock();
    }
    @Override public void onPause(){handler.removeCallbacks(ticker);capture();resumed=false;prefs.unregisterOnSharedPreferenceChangeListener(changes);super.onPause();}
    void back(){
        if(locked()){finish();return;}
        if(page==7){home();return;}
        if(page==4){leaveRepeat(false);return;}
        if(page==1){
            capture();if(!Store.encode(draft).equals(original)||selected!=(draft.id==0?draft.anchor:draft.due)){
                confirm("Discard changes?","Your edits will be lost.","Discard",this::home);
            }else home();
        }else if(page==3||page==5||page==6){page=2;render(false);}
        else if(page==2||searching)home();
        else finish();
    }
    void home(){page=0;draft=null;searching=false;query="";render(false);}
    void capture(){
        if(page!=1||draft==null||numberField==null)return;
        draft.title=value(nameField);draft.number=value(numberField);draft.ext=value(extField);draft.note=value(noteField);
    }
    String value(EditText e){return e.getText().toString().trim();}
    int d(float dp){return Math.round(dp*getResources().getDisplayMetrics().density);}
    LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    LinearLayout.LayoutParams weight(){return new LinearLayout.LayoutParams(0,H,1);}
    LinearLayout box(boolean horizontal){
        LinearLayout l=new LinearLayout(this);l.setOrientation(horizontal?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        if(horizontal)l.setGravity(Gravity.CENTER_VERTICAL);return l;
    }
    void pad(View v,int x,int y){v.setPadding(d(x),d(y),d(x),d(y));}
    void space(LinearLayout parent,int height){parent.addView(new Space(this),lp(1,d(height)));}
    void gap(LinearLayout parent,int width){parent.addView(new Space(this),lp(d(width),1));}
    GradientDrawable shape(int fill,int r,int border){
        GradientDrawable g=new GradientDrawable();g.setColor(fill);g.setCornerRadius(d(r));
        if(border!=0)g.setStroke(Math.max(1,d(.8f)),border);return g;
    }
    void touch(View v,int fill,int r,int border,Runnable action){
        v.setBackground(new RippleDrawable(ColorStateList.valueOf((c.ink&0xffffff)|0x22000000),shape(fill,r,border),shape(Color.WHITE,r,0)));
        v.setFocusable(true);v.setOnClickListener(x->action.run());
    }
    Typeface weighted(Typeface family,int weight){
        return Build.VERSION.SDK_INT>=28?Typeface.create(family,weight,false):Typeface.create(family,weight>=600?Typeface.BOLD:Typeface.NORMAL);
    }
    Typeface font(Palette p,int weight,boolean display){
        if(sun&&p==theme)p=display?Palette.GEIST:Palette.INTER;
        if(!p.hasSpecimen()||p.displayOnly&&!display)return weighted(Typeface.DEFAULT,weight);
        Typeface family=fonts.get(p);
        if(family==null){
            try{family=p.font!=0?getResources().getFont(p.font):Typeface.createFromAsset(getAssets(),p.fontAsset);}catch(RuntimeException unavailable){family=getResources().getFont(R.font.inter);}
            fonts.put(p,family);
        }
        return p.displayOnly?family:weighted(family,weight);
    }
    TextView text(String s,int size,int weight,int color){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTypeface(font(theme,weight,size>=21));
        t.setTextColor(color);t.setIncludeFontPadding(false);t.setGravity(Gravity.CENTER_VERTICAL);
        t.setLineSpacing(0,1.07f);return t;
    }
    void single(TextView t){t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.END);}
    TextView center(String s,int size,int weight,int color){
        TextView t=text(s,size,weight,color);t.setGravity(Gravity.CENTER);return t;
    }
    ImageView icon(Glyph.Mark m,int color,int size){
        ImageView i=new ImageView(this);if(m==GITHUB){i.setImageResource(R.drawable.github);i.setImageTintList(ColorStateList.valueOf(color));}else i.setImageDrawable(new Glyph(m,color));i.setLayoutParams(lp(d(size),d(size)));return i;
    }
    ImageView tool(Glyph.Mark m,String title,Runnable act){
        ImageView v=icon(m,c.ink,48);pad(v,11,11);v.setContentDescription(title);touch(v,0,23,0,act);return v;
    }
    TextView button(String title,Glyph.Mark m,boolean primary,Runnable act){
        int fg=primary?c.onAccent:c.ink;
        TextView b=center(title,16,620,fg);b.setMinHeight(d(54));pad(b,14,12);
        if(m!=null){
            Glyph g=new Glyph(m,fg);g.setBounds(0,0,d(21),d(21));b.setCompoundDrawables(g,null,null,null);
            b.setCompoundDrawablePadding(d(8));b.setGravity(Gravity.CENTER);
        }
        touch(b,primary?c.accent:c.raised,16,primary?0:c.border,act);return b;
    }
    void footer(String title,Glyph.Mark mark,Runnable act){
        LinearLayout f=box(true);pad(f,18,12);
        if(page==1){
            f.setBaselineAligned(false);
            LinearLayout run=box(true);run.setGravity(Gravity.CENTER);run.setMinimumHeight(d(55));pad(run,6,10);
            if(getResources().getConfiguration().fontScale<=1.15f&&getResources().getConfiguration().screenWidthDp>=350){
                run.addView(icon(BOLT,c.accent,19));gap(run,6);
            }
            run.addView(center("Run now",15,640,c.accent));run.setContentDescription("Run now");
            touch(run,c.wash,sun?32:17,0,()->{capture();keyboardOff();runNow(draft);});
            f.addView(run,new LinearLayout.LayoutParams(0,H,.42f));gap(f,10);
            mark=null;
        }
        LinearLayout b=box(true);b.setGravity(Gravity.CENTER);b.setMinimumHeight(d(55));pad(b,8,10);
        if(mark!=null){b.addView(icon(mark,c.onAccent,22));gap(b,9);}
        footerLabel=center(title,16,650,c.onAccent);b.addView(footerLabel);touch(b,c.accent,sun?32:17,0,act);b.setContentDescription(title);
        f.addView(b,page==1?new LinearLayout.LayoutParams(0,H,.58f):lp(W,H));root.addView(f);
    }
    LinearLayout card(LinearLayout parent){
        LinearLayout l=box(false);l.setBackground(shape(c.surface,sun?25:19,sun?0:c.border));parent.addView(l,lp(W,H));return l;
    }
    void rule(LinearLayout l){View v=new View(this);v.setBackgroundColor(c.border);LinearLayout.LayoutParams params=lp(W,Math.max(1,d(.6f)));params.setMargins(d(16),0,d(16),0);l.addView(v,params);}
    void heading(String title){
        space(body,19);TextView t=text(title,14,600,c.accent);pad(t,3,0);body.addView(t);space(body,9);
    }
    void description(LinearLayout l,String s){TextView t=text(s,13,420,c.muted);pad(t,4,10);l.addView(t);}
    LinearLayout row(LinearLayout l,Glyph.Mark m,String title,String detail,Glyph.Mark end,Runnable click){
        LinearLayout r=box(true);pad(r,15,14);r.setMinimumHeight(d(56));
        if(m!=null){r.addView(icon(m,c.accent,21));gap(r,13);}
        LinearLayout labels=box(false);TextView main=text(title,16,550,c.ink);
        main.setMaxLines(2);main.setEllipsize(TextUtils.TruncateAt.END);labels.addView(main);
        if(detail!=null&&!detail.isEmpty()){space(labels,4);TextView t=text(detail,13,430,c.muted);t.setMaxLines(3);t.setEllipsize(TextUtils.TruncateAt.END);labels.addView(t);r.setTag(t);}
        r.addView(labels,weight());
        if(end!=null){gap(r,8);r.addView(icon(end,end==CHECK?c.accent:c.muted,19));}
        if(click!=null)touch(r,0,17,0,click);l.addView(r,lp(W,H));return r;
    }
    void toggle(LinearLayout l,String title,String detail,boolean on,Runnable click){
        LinearLayout r=row(l,null,title,detail,null,null);
        Motion.Knob knob=new Motion.Knob(this,on);gap(r,6);r.addView(knob,lp(d(48),d(28)));
        if(Build.VERSION.SDK_INT>=30)r.setStateDescription(on?"On":"Off");
        touch(r,0,18,0,()->{knob.flip();if(Build.VERSION.SDK_INT>=30)r.setStateDescription(knob.on?"On":"Off");click.run();});
    }
    LinearLayout segments(String[] labels,int index,IntConsumer cb){return new Motion.Slider(this,labels,index,cb);}
    EditText input(String hint,String value,int type,int max){
        EditText e=new EditText(this);e.setInputType(type);e.setHint(hint);e.setHintTextColor(c.muted);
        e.setTextColor(c.ink);e.setTextSize(16);e.setTypeface(font(theme,460,false));e.setBackground(null);
        e.setMinHeight(d(53));pad(e,15,9);e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});
        e.setText(value);e.setSelection(e.length());return e;
    }
    void keyboardOff(){
        View v=getCurrentFocus();if(v!=null)getSystemService(InputMethodManager.class).hideSoftInputFromWindow(v.getWindowToken(),0);
    }
    void message(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    void render(boolean retain){
        if(locked())return;
        zone=(page==1||page==4)&&draft!=null?draft.zone():ZoneId.systemDefault();
        handler.removeCallbacks(ticker);countdown=null;
        if(page==0)ScheduleWidget.refresh(this);
        int scroll=retain&&scroller!=null?scroller.getScrollY():0;
        capture();numberField=null;
        sun=prefs.getBoolean("sun",true);
        theme=Palette.fromPreference(prefs.getString(sun?"sunTheme":"theme",null));
        int mode=prefs.getInt("mode",2);
        dark=mode==2||mode==0&&(getResources().getConfiguration().uiMode&48)==32;
        c=dark?theme.dark:theme.light;
        root=box(false);root.setBackgroundColor(c.background);root.setFocusableInTouchMode(true);
        if(Build.VERSION.SDK_INT>=30)root.setOnApplyWindowInsetsListener((v,in)->{
            Insets x=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
            int inset=Math.max(0,(v.getResources().getDisplayMetrics().widthPixels-x.left-x.right-d(640))/2);
            v.setPadding(x.left+inset,x.top,x.right+inset,x.bottom);return in;
        });
        getWindow().setBackgroundDrawable(new ColorDrawable(c.background));
        if(Build.VERSION.SDK_INT>=30){
            int light=WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS|WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
            getWindow().getInsetsController().setSystemBarsAppearance(dark?0:light,light);
        }
        else{
            getWindow().setStatusBarColor(c.background);getWindow().setNavigationBarColor(c.background);
            getWindow().getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }
        LinearLayout header=box(true);header.setPadding(d(page==0?18:5),d(9),d(8),d(10));
        if(page==0&&!sun){
            ImageView logo=icon(PHONE,c.accent,41);pad(logo,10,10);logo.setBackground(shape(c.wash,14,0));header.addView(logo);gap(header,11);
        }else if(page!=0)header.addView(tool(BACK,"Back",this::back));else gap(header,2);
        String name=page==7?"Planner":page==5?"Quick guide":page==6?"About":page==4?"Repeat":page==0?(sun?(tab==0?"Calls":"History"):"Call Scheduler"):page==1?(draft.id==0?"New call":"Edit call"):page==2?"Settings":"Appearance";
        TextView title=pageTitle=text(name,sun?29:23,660,c.ink);title.setLetterSpacing(-.028f);title.setMaxLines(2);header.addView(title,weight());
        if(page==0){
            header.addView(tool(CALENDAR,"Planner",()->{focusDay=LocalDate.now();dayOffset=0;go(7);}));
            header.addView(tool(KEYPAD,"Keypad",this::keypad));
            header.addView(tool(searching?CLOSE:SEARCH,searching?"Close search":"Search",()->{searching=!searching;query="";render(false);}));
            header.addView(tool(SETTINGS,"Settings",()->{page=2;render(false);}));
        }else if(page==1&&draft.id!=0)header.addView(tool(TRASH,"Delete schedule",()->delete(draft)));
        root.addView(header);
        scroller=new ScrollView(this);scroller.setVerticalScrollBarEnabled(false);scroller.setFillViewport(true);
        body=box(false);body.setPadding(d(18),d(4),d(18),d(12));scroller.addView(body,new ScrollView.LayoutParams(W,H));
        if(page==0)tabs();
        root.addView(scroller,new LinearLayout.LayoutParams(W,0,1));
        if(page==0)dashboard();else if(page==1)editor();else if(page==2)settings();else if(page==4)repeatPage();else if(page==7)planner();else if(page==5)guide();else if(page==6)about();else appearance();
        if(stage==null){stage=new FrameLayout(this);setContentView(stage);}
        while(stage.getChildCount()>1)stage.removeViewAt(0);
        View prior=stage.getChildAt(0);
        if(prior!=null){prior.animate().cancel();prior.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);}
        stage.addView(root,new FrameLayout.LayoutParams(W,W));root.requestApplyInsets();root.requestFocus();
        if(prior!=null&&previous==3&&page==3&&android.animation.ValueAnimator.areAnimatorsEnabled()){
            root.setAlpha(0f);root.animate().alpha(1).setDuration(190).setInterpolator(Motion.EASE).withEndAction(()->stage.removeView(prior)).start();
        }else if(prior!=null)stage.removeView(prior);
        if(scroll>0)restoreScroll(scroll);
        if(!retain&&page!=previous)Motion.enter(body,d(page>previous?18:-14));

        previous=page;
    }
    void restoreScroll(int y){
        ScrollView v=scroller;v.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener(){
            public boolean onPreDraw(){v.getViewTreeObserver().removeOnPreDrawListener(this);v.scrollTo(0,y);return true;}
        });
    }
    void tabs(){
        if(!sun){
            LinearLayout bar=box(true);pad(bar,18,5);
            bar.addView(segments(new String[]{"Scheduled","History"},tab,k->{tab=k;filter=0;historyBar=null;refreshList();}),weight());
            root.addView(bar);
        }
        if(searching){
            EditText e=input("Search names, numbers or notes",query,InputType.TYPE_CLASS_TEXT,100);
            e.setBackground(shape(c.surface,15,c.border));LinearLayout.LayoutParams p=lp(W,H);p.setMargins(d(18),d(8),d(18),d(7));root.addView(e,p);
            e.addTextChangedListener(new TextWatcher(){
                public void beforeTextChanged(CharSequence s,int a,int b,int z){}
                public void onTextChanged(CharSequence s,int a,int b,int z){}
                public void afterTextChanged(Editable s){query=s.toString();body.removeAllViews();listContent();}
            });
            e.post(()->{e.requestFocus();getSystemService(InputMethodManager.class).showSoftInput(e,0);});
        }
    }
    String time(long ts){return inZone(ts,zone);}
    LocalDate date(long ts){return Plan.local(ts,zone).toLocalDate();}
    String day(long ts){
        LocalDate dt=date(ts);LocalDate today=LocalDate.now(zone);
        if(dt.equals(today))return "Today";if(dt.equals(today.plusDays(1)))return "Tomorrow";
        return dt.format(DateTimeFormatter.ofPattern(dt.getYear()==today.getYear()?"EEE, MMM d":"MMM d, yyyy"));
    }
    boolean matches(Plan p){return (p.title+" "+p.number+" "+p.note).toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT));}
    LinearLayout historyBar;
    void dashboard(){historyBar=null;listContent();if(sun)dock();else footer("Schedule call",PLUS,()->edit(null));}
    void listContent(){
        space(body,9);int count=0;
        if(tab==0){
            showUndo();
            List<Plan> all=store.list();
            Plan active=searching?null:all.stream().filter(p->p.retrying()&&!p.number.isEmpty()).findFirst().orElse(null);
            Plan featured=sun&&!searching&&active==null&&!all.isEmpty()&&all.get(0).enabled?all.get(0):null;
            if(active!=null)live(active);
            else if(featured!=null)nextContact(featured);
            if(!searching)favoriteRail();
            boolean queueLabel=false;
            if(active==null&&!searching)completedSession();
            if((engine.voice()&&!engine.phone())||!engine.exact()||!engine.notifications()){
                row(card(body),SLIDERS,"Finish setup","Check permissions for scheduled calls",CHEVRON,()->{page=2;render(false);});space(body,12);
            }
            for(Plan p:all)if(matches(p)){
                if(p==active||p==featured){count++;continue;}
                if(sun){
                    if(!queueLabel&&!searching){
                        queueLabel=true;space(body,8);
                        LinearLayout caption=box(true);pad(caption,2,2);
                        caption.addView(text("Call list",19,640,c.ink),weight());
                        TextView saved=text("Templates",14,550,c.accent);saved.setMinHeight(d(44));
                        touch(saved,0,12,0,this::templates);caption.addView(saved);body.addView(caption);space(body,5);
                    }
                    queued(p);count++;continue;
                }
                LinearLayout l=card(body);LinearLayout top=box(true);top.setPadding(d(16),d(14),d(6),d(14));
                LinearLayout labels=box(false);
                labels.addView(text(p.enabled?day(p.due):"Paused",14,550,c.muted));space(labels,2);
                labels.addView(text(time(p.due),getResources().getConfiguration().screenWidthDp<350?24:29,650,p.enabled?c.accent:c.muted));top.addView(labels,weight());
                top.addView(tool(p.enabled?PAUSE:PLAY,p.enabled?"Pause":"Resume",()->pause(p)));
                top.addView(tool(MORE,"Schedule options",()->options(p)));l.addView(top);rule(l);
                row(l,p.auto?PHONE:BELL,p.name(),callInfo(p),CHEVRON,()->edit(p));
                ability(l,p);touch(top,0,18,0,()->edit(p));swipe(top,p);space(body,12);count++;
            }
        }else{
            if(historyBar==null||historyBar.getContext()!=this)historyBar=segments(new String[]{"All","Activity","Errors"},filter,k->{filter=k;refreshList();});
            body.addView(historyBar);space(body,12);
            JSONArray h=store.history();LinearLayout list=null;
            Map<String,List<JSONObject>> groups=new LinkedHashMap<>();grouping(h,groups);
            for(List<JSONObject> group:groups.values()){
                JSONObject o=group.get(0);Plan p=Store.decode(o.optString("plan"));boolean err=o.optBoolean("error");
                if(list==null)list=card(body);else rule(list);
                String status=o.optString("status");long at=o.optLong("at");
                long attempts=group.stream().filter(x->x.optString("status").contains("Dial requested")||x.optString("status").contains("Reminder sent")).count();
                String caption=eventLabel(o);
                if(p.unit==Plan.WAKE&&attempts>0)caption=day(at)+" · "+attempts+(attempts==1?" attempt":" attempts")+"\n"+status;
                row(list,err?INFO:p.auto?PHONE:BELL,p.name(),caption,CHEVRON,()->{
                    if(p.unit==Plan.WAKE)sessionHistory(group,p);else historyItem(p,status,at);
                });count++;
            }
            if(h.length()>0){space(body,12);body.addView(button("Clear history",null,false,()->confirm("Clear history?","Remove all activity records and dismiss past reminders. Your schedules will stay in place.","Clear history",()->{
                SharedPreferences.Editor edit=prefs.edit().remove("history");
                for(String key:prefs.getAll().keySet())if(key.startsWith("pending"))edit.remove(key);
                edit.commit();engine.nm.cancelAll();for(Plan a:store.list())if(a.retrying())engine.retryNotice(a);render(false);
            })),lp(W,H));}
        }
        if(count==0&&sun&&tab==0&&!searching){shortcuts();return;}
        if(count==0){
            LinearLayout empty=box(false);empty.setGravity(Gravity.CENTER);pad(empty,8,16);
            empty.addView(new Illustration(this,c,tab==1||searching),lp(d(198),d(142)));space(empty,17);
            String title=searching?"No matches":tab==0?"No upcoming calls":filter==2?"No errors":"No history yet";
            empty.addView(center(title,23,640,c.ink));space(empty,9);
            TextView hint=center(searching?"Try another name or number.":tab==0?"Schedule an automatic call or get a\nreminder when it’s time to dial.":"Call requests and reminders will appear here.",15,420,c.muted);
            hint.setLineSpacing(d(2),1.05f);empty.addView(hint);space(empty,38);body.addView(empty,new LinearLayout.LayoutParams(W,H,1));
        }
    }
    void historyItem(Plan p,String status,long at){
        LinearLayout s=panel(p.name());description(s,(p.title.isEmpty()?"":p.number+"\n")+day(at)+" · "+time(at)+"\n"+status+(p.note.isEmpty()?"":"\n\n"+p.note));
        runRow(s,p);
        row(s,PERSON,"Contact profile",null,CHEVRON,()->profile(p));
        space(s,12);s.addView(button("Schedule again",null,true,()->{close();duplicate(p);}),lp(W,H));show();
    }
    void options(Plan p){
        LinearLayout s=panel(p.name());
        if(!p.number.isEmpty()){
            runRow(s,p);rule(s);
            row(s,PERSON,"Contact profile",null,CHEVRON,()->profile(p));
            if(p.enabled&&p.resumeDay>0)row(s,PLAY,"End pause early",null,null,()->{close();endPause(p);});
            if(p.enabled&&p.unit!=Plan.ONCE&&(p.unit!=Plan.WAKE||p.days!=0))
                row(s,CALENDAR,"Pause until",null,null,()->{close();pauseUntil(p);});
            if(p.enabled&&p.unit!=Plan.ONCE)row(s,CLOCK,"Move next only",null,null,()->{close();moveOne(p);});
            row(s,SETTINGS,"Save contact defaults",null,null,()->contactRule(p));
            row(s,PRESET,"Save as template",null,null,()->saveTemplate(p));
        }
        row(s,SLIDERS,"Edit",null,null,()->{close();edit(p);});
        row(s,COPY,"Duplicate",null,null,()->{close();duplicate(p);});
        row(s,p.enabled?PAUSE:PLAY,p.enabled?"Pause":"Resume",null,null,()->{close();pause(p);});
        row(s,TRASH,"Delete",null,null,()->{close();delete(p);});show();
    }
    void delete(Plan p){confirm("Delete schedule?","Remove "+p.name()+" and cancel its upcoming calls.","Delete",()->{
        Plan current=store.get(p.id);if(current==null){home();return;}
        engine.cancel(p.id);store.remove(p.id);remember(Store.encode(current),null,"Schedule deleted");home();
    });}
    void pause(Plan p){
        if(!Store.encode(p).equals(Store.encodeOrEmpty(store.get(p.id)))){message("Schedule changed.");render(true);return;}
        if(!p.enabled&&p.result.equals("Review restored schedule")){edit(p);message("Review before saving.");return;}
        String before=Store.encode(p);
        if(p.enabled){
            engine.cancel(p.id);p.enabled=false;store.save(p);remember(before,p,"Schedule paused");
        }
        else{
            if(!canSave(p))return;
            if(p.auto&&p.stopConnected&&!engine.logAccess()){message("Review Call Log access before resuming.");return;}
            if(p.due<=System.currentTimeMillis()){
                p.resumeDay=0;
                long now=System.currentTimeMillis();
                if(p.unit==Plan.WAKE&&(p.used>0||p.movedFrom!=0))p.skipSession(now,p.zone());
                else{
                    p.due=p.next(Math.max(now,p.movedFrom),p.zone());
                    p.movedFrom=0;
                }
            }
            if(p.due==0){message("Choose a new time to resume.");edit(p);return;}
            p.enabled=true;
            commitPlan(p,Store.decode(before));return;
        }
        render(true);
    }
    void duplicate(Plan p){
        Plan copy=Store.decode(Store.encode(p));copy.id=0;copy.enabled=true;
        copy.used=copy.deferrals=0;copy.resumeDay=copy.dialedAt=copy.movedFrom=copy.session=0;copy.result="";
        boolean expired=copy.until!=0&&copy.until<LocalDate.now(copy.zone()).toEpochDay();
        if(expired)copy.until=0;
        LocalDateTime target=LocalDate.now(copy.zone()).atTime(Plan.local(copy.anchor,copy.zone()).toLocalTime());
        if(Plan.millis(target,copy.zone())<=System.currentTimeMillis())target=target.plusDays(1);
        copy.anchor=Plan.millis(target,copy.zone());copy.due=0;
        long first=copy.next(System.currentTimeMillis(),copy.zone());
        if(first>0)copy.anchor=first;
        edit(copy);
        if(expired)message("Past end date cleared. Review the new dates.");
        else if(first==0)message("Choose a new end date or repeat pattern.");
    }
    long nextTime(){return Plan.millis(LocalDateTime.now(zone).plusMinutes(5).withSecond(0).withNano(0),zone);}
    void edit(Plan p){
        keyboardOff();page=1;draft=p==null?new Plan():p;
        zone=draft.zone();
        selected=draft.id==0?(draft.anchor>0?draft.anchor:nextTime()):draft.retrying()?Plan.millis(date(draft.due).atTime(Plan.local(draft.anchor,zone).toLocalTime()),zone):draft.due;
        if(draft.id==0)draft.anchor=selected;
        if(draft.result.equals("Review restored schedule")&&selected<=System.currentTimeMillis()){
            long next=draft.next(System.currentTimeMillis(),zone);selected=next>0?next:nextTime();
        }
        advanced=!draft.ext.isEmpty()||draft.timer!=0||draft.conflict!=1||!draft.sound||!draft.vibrate;
        original=Store.encode(draft);render(false);
    }
    boolean sun;TextView footerLabel,pageTitle;FrameLayout stage;int previous=-1;
    String summary(Plan p){
        if(p.unit==Plan.WAKE)return p.limit+" "+(p.auto?"calls":"alerts")+" · "+p.spacing()+" · "+weekdays(p.days);
        if(p.unit==0)return "Once";
        return p.repeats()+(p.limit>0?" · "+p.limit+" total":" · No limit")+(p.until==0?"":" · Until "+LocalDate.ofEpochDay(p.until));
    }
    void refreshList(){
        if(page!=0)return;
        if(sun)Motion.update(pageTitle,tab==0?"Calls":"History");
        body.removeAllViews();listContent();scroller.scrollTo(0,0);Motion.enter(body,d(tab==0?-9:9));
    }
    void dock(){
        LinearLayout area=box(true);pad(area,18,12);
        LinearLayout nav=box(true);nav.setBackground(shape(c.surface,34,0));pad(nav,4,4);
        nav.addView(segments(new String[]{"Schedule","History"},tab,k->{tab=k;filter=0;historyBar=null;refreshList();}),weight());
        area.addView(nav,weight());gap(area,12);
        ImageView add=icon(PLUS,c.onAccent,60);pad(add,16,16);add.setContentDescription("Schedule call");
        touch(add,c.accent,33,0,()->edit(null));area.addView(add);root.addView(area);
    }
    View contactBadge(Plan p,int size){
        if(favorite(p.number)){
            Bitmap b=portraits.get(this,p.number);
            if(b!=null){
                ImageView img=new ImageView(this);img.setImageBitmap(b);img.setBackground(shape(c.wash,size,0));
                img.setClipToOutline(true);img.setLayoutParams(lp(d(size),d(size)));return img;
            }
        }
        String[] parts=p.title.trim().split("\\s+");
        String initials="";
        for(int i=0;i<Math.min(2,parts.length);i++){
            if(parts[i].isEmpty())break;
            initials+=parts[i].substring(0,parts[i].offsetByCodePoints(0,1));
        }
        TextView avatar=center(initials.toUpperCase(Locale.ROOT),size/3,640,c.onAccent);
        if(initials.isEmpty()){
            Glyph g=new Glyph(PHONE,c.onAccent);
            g.setBounds(0,0,d(size/2),d(size/2));avatar.setCompoundDrawables(g,null,null,null);pad(avatar,size/4,0);
        }
        avatar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        avatar.setBackground(shape(c.accent,size,0));avatar.setLayoutParams(lp(d(size),d(size)));
        avatar.setAutoSizeTextTypeUniformWithConfiguration(9,size/3,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        avatar.setMaxLines(1);return avatar;
    }
    String callInfo(Plan p){
        String type=p.unit==Plan.WAKE?p.limit+(p.auto?" calls":" reminders")+" · "+p.spacing():(p.auto?"Auto call":"Reminder")+(p.unit==0?"":" · "+p.repeats());
        if(p.resumeDay!=0&&p.enabled)type="Resumes "+LocalDate.ofEpochDay(p.resumeDay).format(DateTimeFormatter.ofPattern("MMM d"))+" · "+type;
        if(p.movedFrom>0)type+=" · Moved once";
        if(!p.fixedZone.isEmpty())type+=" · "+Plan.local(p.due,p.zone()).format(DateTimeFormatter.ofPattern("MMM d"))+" "+inZone(p.due,p.zone())+" "+p.fixedZone;
        if(!p.enabled&&p.result.equals("Review restored schedule"))type+=" · Review before enabling";
        if(p.limit>0&&(p.unit!=Plan.WAKE||p.used>0))type+=" · "+(p.limit-p.used)+" left";
        return type;
    }
    void nextContact(Plan p){
        LinearLayout next=card(body);next.setBackground(shape(c.wash,26,0));
        LinearLayout bar=box(true);bar.setPadding(d(18),d(6),d(6),0);
        bar.addView(icon(p.auto?PHONE:BELL,c.accent,18));gap(bar,8);
        TextView tag=text(p.auto?"NEXT CALL":"NEXT REMINDER",12,680,c.accent);tag.setLetterSpacing(.09f);
        bar.addView(tag,weight());
        bar.addView(tool(PAUSE,"Pause schedule",()->pause(p)));bar.addView(tool(MORE,"Schedule options",()->options(p)));
        next.addView(bar);
        LinearLayout who=box(true);pad(who,17,9);who.addView(contactBadge(p,56));gap(who,13);
        LinearLayout name=box(false);TextView title=text(p.name(),23,650,c.ink);single(title);
        name.addView(title);space(name,4);
        TextView number=text(p.title.isEmpty()?(p.auto?"Automatic call":"Call reminder"):p.number,15,470,c.muted);single(number);name.addView(number);
        who.addView(name,weight());touch(who,0,17,0,()->edit(p));swipe(who,p);next.addView(who);
        LinearLayout info=box(false);pad(info,18,7);
        info.addView(text(day(p.due)+"  ·  "+time(p.due),18,610,c.ink));
        if(!p.note.isEmpty()){
            space(info,4);TextView note=text(p.note,14,450,c.muted);note.setMaxLines(2);note.setEllipsize(TextUtils.TruncateAt.END);info.addView(note);
        }
        if(p.unit!=0||!p.fixedZone.isEmpty()||!p.sim.isEmpty()){
            space(info,4);info.addView(text(callInfo(p)+(p.sim.isEmpty()?"":" · "+p.sim),13,500,c.muted));
        }
        touch(info,0,18,0,()->edit(p));swipe(info,p);next.addView(info);
        LinearLayout actions=box(true);pad(actions,13,13);
        TextView run=button(p.auto?"Call now":"Remind now",null,true,()->runNow(p));
        TextView change=button("Edit",null,false,()->edit(p));
        actions.addView(run,new LinearLayout.LayoutParams(0,H,1.55f));gap(actions,9);actions.addView(change,weight());next.addView(actions);
        ability(next,p);space(body,10);
    }
    void queued(Plan p){
        LinearLayout l=card(body);LinearLayout line=box(true);line.setPadding(d(13),d(14),d(4),d(14));
        line.addView(contactBadge(p,40));gap(line,12);
        LinearLayout copy=box(false);TextView name=text(p.name(),17,620,c.ink);single(name);copy.addView(name);
        space(copy,4);copy.addView(text((p.enabled?day(p.due):"Paused")+" · "+time(p.due),14,530,p.enabled?c.accent:c.muted));space(copy,3);
        copy.addView(text(callInfo(p),13,430,c.muted));line.addView(copy,weight());
        line.addView(tool(MORE,"Schedule options",()->options(p)));
        touch(line,0,22,0,()->edit(p));swipe(line,p);l.addView(line);ability(l,p);space(body,10);
    }
    void keypad(){
        LinearLayout l=panel("Keypad");
        LinearLayout display=box(true);
        TextView number=center("",27,610,c.ink);number.setHint("Phone number");number.setHintTextColor(c.muted);
        number.setAutoSizeTextTypeUniformWithConfiguration(13,27,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        number.setMaxLines(1);
        ImageView clear=tool(ERASE,"Delete digit",()->{
            int n=number.length();if(n>0)number.setText(number.getText().subSequence(0,n-1));
        });
        clear.setOnLongClickListener(v->{number.setText("");return true;});
        display.addView(number,new LinearLayout.LayoutParams(0,d(62),1));display.addView(clear);l.addView(display);space(l,10);
        for(String group:new String[]{"123","456","789","+0@"}){
            LinearLayout keys=box(true);keys.setBaselineAligned(false);
            for(char digit:group.toCharArray()){
                if(keys.getChildCount()>0)gap(keys,9);
                if(digit=='@'){
                    LinearLayout person=box(true);person.setGravity(Gravity.CENTER);
                    person.addView(icon(PERSON,c.accent,26));person.setContentDescription("Choose contact");
                    touch(person,c.wash,26,0,()->{close();edit(null);contact();});
                    keys.addView(person,new LinearLayout.LayoutParams(0,d(56),1));continue;
                }
                TextView key=center(String.valueOf(digit),23,560,c.ink);
                touch(key,c.raised,28,0,()->{
                    if(digit=='+'&&number.length()>0)return;
                    if(number.length()<(number.getText().toString().startsWith("+")?16:15))number.append(String.valueOf(digit));
                });
                keys.addView(key,new LinearLayout.LayoutParams(0,d(56),1));
            }
            l.addView(keys);space(l,9);
        }
        space(l,7);
        LinearLayout buttons=box(true);
        Consumer<Boolean> submit=call->{
            Plan p=new Plan();p.number=Plan.normalize(number.getText().toString());p.auto=engine.voice();
            if(p.number.isEmpty()){message("Enter a phone number with 5–15 digits.");return;}
            if(call&&!engine.phone()){close();edit(p);phonePermission();return;}
            close();if(call)runNow(p);else edit(p);
        };
        buttons.addView(button("Schedule",null,!engine.voice(),()->submit.accept(false)),weight());
        if(engine.voice()){gap(buttons,8);buttons.addView(button("Call now",null,true,()->submit.accept(true)),weight());}
        l.addView(buttons);show();
    }
    void shortcuts(){
        LinearLayout start=card(body);start.setBackground(shape(c.wash,25,0));pad(start,18,18);
        LinearLayout title=box(true);title.addView(icon(PHONE,c.accent,28));gap(title,12);
        title.addView(text("Plan a call",24,640,c.ink),weight());start.addView(title);space(start,10);
        start.addView(text("Choose a contact or enter a number to get started.",15,450,c.muted));space(start,18);
        LinearLayout actions=box(true);
        actions.addView(button("Contacts",null,true,()->{edit(null);contact();}),weight());gap(actions,8);
        actions.addView(button("Keypad",null,false,this::keypad),weight());start.addView(actions);
        heading("Quick start");LinearLayout choices=card(body);
        if(engine.voice()){row(choices,PHONE,"Auto call","Dial at a set time",CHEVRON,()->edit(null));rule(choices);}
        row(choices,BELL,"Reminder","Choose when to dial",CHEVRON,()->quick(false));rule(choices);
        row(choices,REFRESH,"Call retries","Set an attempt limit and spacing",CHEVRON,()->quick(true));
    }
    void quick(boolean wake){
        keyboardOff();page=1;draft=new Plan();draft.auto=wake&&engine.voice();advanced=false;
        selected=nextTime();
        if(wake){
            pattern=draft;wakePreset();pattern=null;
        }
        draft.anchor=selected;original=Store.encode(draft);render(false);
    }
    void ability(LinearLayout target,Plan p){
        if(p.retrying()){
            rule(target);row(target,STOP,"Stop retries",p.days==0?"Finish this series":"Keep future dates",null,()->engine.stop(p.id,p.due,"Retries stopped"));
        }else if(p.enabled&&p.unit==Plan.WAKE&&p.days!=0){
            rule(target);row(target,RESTORE,"Skip next session",day(p.due),null,()->engine.stop(p.id,p.due,"Session skipped"));
        }
    }
    void advancePanel(LinearLayout more){
        more.removeAllViews();rule(more);
        row(more,SYSTEM,"Time zone",draft.fixedZone.isEmpty()?"Follow phone · "+zone.getId():draft.fixedZone+" · "+inZone(selected,ZoneId.systemDefault())+" on phone",CHEVRON,this::chooseZone);rule(more);
        if(extField.getParent()!=null)((ViewGroup)extField.getParent()).removeView(extField);
        if(engine.voice()){more.addView(extField);rule(more);}
        if(draft.auto){
            String[] modes={"Skip this call","Snooze 5 min","Send a reminder"};
            if(draft.unit==Plan.WAKE)row(more,RESTORE,"If already on a call","Stop retries for this session",null,null);
            else row(more,RESTORE,"If already on a call",modes[draft.conflict],CHEVRON,()->choice("If already on a call",modes,draft.conflict,k->{draft.conflict=k;advancePanel(more);}));
        }else{
            toggle(more,"Sound",null,draft.sound,()->draft.sound=!draft.sound);rule(more);
            toggle(more,"Vibration",null,draft.vibrate,()->draft.vibrate=!draft.vibrate);
        }
        if(engine.voice()){rule(more);row(more,CLOCK,"Call timer",timerLabel(draft.timer),CHEVRON,()->timerPicker(more));}
    }
    void editor(){
        boolean voice=engine.voice();if(!voice)draft.auto=false;
        space(body,6);
        LinearLayout who=box(false);who.setBackground(shape(c.surface,sun?24:19,sun?0:c.border));
        LinearLayout phone=box(true);
        numberField=input("Phone number",draft.number,InputType.TYPE_CLASS_PHONE,32);
        phone.addView(numberField,weight());phone.addView(tool(PERSON,"Choose contact",this::contact));gap(phone,5);who.addView(phone);
        rule(who);nameField=input("Name or title (optional)",draft.title,InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS,90);who.addView(nameField);
        body.addView(who);if(sun)space(body,14);else heading("When");
        LinearLayout when=card(body);LinearLayout dt=box(true);pad(dt,4,sun?6:0);
        if(sun)when.setBackground(shape(c.wash,27,0));
        LinearLayout dayBtn=box(true);pad(dayBtn,12,15);dayBtn.addView(icon(CALENDAR,c.accent,20));gap(dayBtn,7);
        TextView dateLabel=text(day(selected),15,560,c.ink);dayBtn.addView(dateLabel,weight());touch(dayBtn,0,16,0,()->pickDate(false));dt.addView(dayBtn,weight());
        LinearLayout timeBtn=box(true);pad(timeBtn,12,12);
        if(!sun){timeBtn.addView(icon(CLOCK,c.accent,20));gap(timeBtn,9);}
        TextView hour=text(time(selected),sun?(getResources().getConfiguration().screenWidthDp<350?21:25):15,600,sun?c.accent:c.ink);hour.setLetterSpacing(-.025f);timeBtn.addView(hour);
        touch(timeBtn,0,16,0,this::pickTime);dt.addView(timeBtn);when.addView(dt);
        quickTimes(when);
        rule(when);
        LinearLayout repeatRow=row(when,REFRESH,draft.unit==Plan.WAKE?"Retries":"Repeat",summary(draft),CHEVRON,this::repeat);
        TextView repeatNote=(TextView)repeatRow.getTag();
        if(voice)heading("Call behavior");
        TextView hint=text(draft.auto?"Your phone dials at the time you choose.":"Use the notification to call when ready.",13,430,c.muted);pad(hint,4,10);
        LinearLayout how=box(false);how.setBackground(shape(c.surface,sun?25:19,sun?0:c.border));
        boolean dual=needsLine();String line=dual?"Choose a SIM for automatic dialing":"Phone default";
        LinearLayout simRow=row(how,PHONE,"SIM card",draft.account.isEmpty()?(draft.auto?line:"Phone default"):draft.sim,CHEVRON,this::selectSim);rule(how);
        TextView simText=(TextView)simRow.getTag();
        toggle(how,"Speakerphone",null,draft.speaker,()->draft.speaker=!draft.speaker);
        LinearLayout extras=box(false);
        if(voice)body.addView(segments(new String[]{"Auto call","Reminder"},draft.auto?0:1,k->{
            draft.auto=k==0;
            Motion.update(hint,draft.auto?"Your phone dials at the time you choose.":"Use the notification to call when ready.");
            Motion.update(simText,draft.account.isEmpty()?(draft.auto?line:"Phone default"):draft.sim);
            Motion.update(repeatNote,summary(draft));
            if(draft.id==0){Motion.update(footerLabel,draft.auto?"Schedule call":"Set reminder");((View)footerLabel.getParent()).setContentDescription(footerLabel.getText());}
            if(advanced){advancePanel(extras);Motion.enter(extras,d(6));}
        }));
        if(voice){body.addView(hint);body.addView(how);}
        space(body,12);LinearLayout note=card(body);
        noteField=input("Call note (optional)",draft.note,InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,500);
        noteField.setMaxLines(4);note.addView(noteField);
        extField=input("Extension (optional)",draft.ext,InputType.TYPE_CLASS_NUMBER,12);
        space(body,12);LinearLayout more=card(body);
        LinearLayout expand=row(more,SLIDERS,"Advanced options",null,CHEVRON,null);
        View arrow=expand.getChildAt(expand.getChildCount()-1);arrow.setRotation(advanced?90:0);
        more.addView(extras);extras.setVisibility(advanced?View.VISIBLE:View.GONE);if(advanced)advancePanel(extras);
        touch(expand,0,17,0,()->{
            advanced=!advanced;arrow.animate().rotation(advanced?90:0).setDuration(200).setInterpolator(Motion.EASE).start();
            if(advanced&&extras.getChildCount()==0)advancePanel(extras);
            reveal(extras,advanced);if(advanced)extras.post(()->scroller.smoothScrollTo(0,body.getHeight()));
        });
        footer(draft.id==0?(draft.auto?"Schedule call":"Set reminder"):draft.enabled?"Save changes":"Save and resume",CHECK,this::save);
    }
    void contact(){
        capture();
        try{startActivityForResult(new Intent(Intent.ACTION_PICK,ContactsContract.CommonDataKinds.Phone.CONTENT_URI),42);}
        catch(ActivityNotFoundException e){message("No phone contact picker available.");}
    }
    @Override protected void onActivityResult(int req,int result,Intent data){
        super.onActivityResult(req,result,data);
        if(req==91){if(result==RESULT_OK)authenticated();else{authenticating=false;enableAfterAuth=false;}return;}
        if(req==83){if(result==RESULT_OK&&data!=null&&data.getData()!=null&&photoNumber!=null)photoResult(photoNumber,data.getData());photoNumber=null;return;}
        if((req==81||req==82)&&result==RESULT_OK&&data!=null&&data.getData()!=null){pending=()->{Uri uri=data.getData();if(req==81&&protectExport)password(true,key->transfer(uri,true,key,null));else transfer(uri,req==81,null,null);};return;}
        if(req!=42||result!=RESULT_OK||data==null||data.getData()==null||draft==null)return;
        try(Cursor cursor=getContentResolver().query(data.getData(),new String[]{ContactsContract.CommonDataKinds.Phone.NUMBER,ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME},null,null,null)){
            if(cursor!=null&&cursor.moveToFirst()){
                String number=cursor.getString(0),name=cursor.getString(1);
                if(number!=null)draft.number=number;
                if(draft.title.isEmpty()&&name!=null)draft.title=name;
                if(numberField!=null){numberField.setText(draft.number);nameField.setText(draft.title);}
            }
        }catch(RuntimeException ex){message("Couldn’t read that number. Enter it manually.");}
    }
    int dialogStyle(){return dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert;}
    void pickDate(boolean end){
        capture();keyboardOff();
        LocalDate day=end&&pattern.until!=0?LocalDate.ofEpochDay(pattern.until):date(selected);
        DatePickerDialog dialog=new DatePickerDialog(this,dialogStyle(),(v,y,m,dom)->{
            LocalDate dt=LocalDate.of(y,m+1,dom);
            if(end){pattern.until=dt.toEpochDay();refreshPattern(false);return;}else selected=Plan.millis(dt.atTime(Plan.local(selected,zone).toLocalTime()),zone);
            render(true);
        },day.getYear(),day.getMonthValue()-1,day.getDayOfMonth());
        dialog.getDatePicker().setMinDate((end?date(selected):LocalDate.now(zone)).atStartOfDay(zone).toInstant().toEpochMilli());dialog.show();
    }
    void pickTime(){
        capture();keyboardOff();LocalTime t=Plan.local(selected,zone).toLocalTime();
        new TimePickerDialog(this,dialogStyle(),(picker,h,m)->{
            selected=Plan.millis(date(selected).atTime(h,m),zone);render(true);
        },t.getHour(),t.getMinute(),android.text.format.DateFormat.is24HourFormat(this)).show();
    }
    Plan pattern;Plan[] modesCache=new Plan[3];int[] unitIntervals=new int[8];int lastLimit=5;
    int beforeRepeat,repeatMode;TextView previewTitle,previewTimes,previewInfo;
    LinearLayout repeatFields;
    void repeat(){openRepeat(false);}
    void openRepeat(boolean wake){
        keyboardOff();capture();modesCache=new Plan[3];unitIntervals=new int[8];lastLimit=5;beforeRepeat=scroller.getScrollY();pattern=Store.decode(Store.encode(draft));
        if(wake&&pattern.unit!=Plan.WAKE)wakePreset();
        page=4;render(false);
    }
    void wakePreset(){
        pattern.unit=Plan.WAKE;pattern.interval=2;pattern.limit=5;pattern.days=0;pattern.until=0;
        pattern.stopConnected=engine.logAccess();pattern.used=0;pattern.gradual=false;pattern.skipped.clear();
    }
    void leaveRepeat(boolean apply){
        keyboardOff();
        if(apply){
            if(!validEntries(repeatFields))return;
            if(pattern.unit==Plan.DAYS&&pattern.days==0){message("Pick at least one weekday.");return;}
            if(!pattern.fits(selected,zone)){
                message("Choose a shorter series that finishes before midnight.");return;
            }
            if(pattern.unit!=Plan.WAKE){pattern.gradual=false;pattern.skipped.clear();}
            else if(pattern.days==0)pattern.skipped.clear();
            if(pattern.unit!=Plan.WAKE&&pattern.unit!=Plan.MINUTE)pattern.stopConnected=false;
            if(pattern.unit==Plan.ONCE){pattern.stopConnected=false;pattern.limit=0;pattern.until=0;pattern.days=0;}
            if(pattern.unit!=draft.unit||pattern.limit!=draft.limit||pattern.interval!=draft.interval)pattern.used=0;
            if(pattern.auto&&pattern.stopConnected&&!engine.logAccess()){message("Allow Call Log or switch off Stop on connection.");return;}
            draft=pattern;
        }
        page=1;pattern=null;render(false);restoreScroll(beforeRepeat);
    }
    void repeatPage(){
        repeatMode=pattern.unit==0?0:pattern.unit==Plan.WAKE?2:1;
        body.addView(segments(new String[]{"Once","Repeat","Retries"},repeatMode,k->{
            keyboardOff();modesCache[repeatMode]=pattern;repeatMode=k;
            if(modesCache[k]!=null){pattern=modesCache[k];refreshPattern(true);return;}
            pattern=Store.decode(Store.encode(draft));
            if(k==0)pattern.unit=0;
            if(k==1&&(pattern.unit==0||pattern.unit==Plan.WAKE)){
                pattern.unit=Plan.MINUTE;pattern.interval=2;pattern.limit=5;pattern.days=31;pattern.until=0;
                pattern.stopConnected=false;
            }
            if(k==2)wakePreset();
            refreshPattern(true);
        }));space(body,14);
        LinearLayout preview=box(false);pad(preview,17,15);preview.setBackground(shape(c.wash,sun?25:17,0));
        previewTitle=text("",18,660,c.ink);previewTimes=text("",15,580,c.accent);previewInfo=text("",13,430,c.muted);
        preview.addView(previewTitle);space(preview,6);preview.addView(previewTimes);space(preview,6);preview.addView(previewInfo);
        if(pattern.unit==Plan.WAKE||repeatMode==2)preview.setContentDescription("View all attempts");
        preview.setOnClickListener(v->{if(pattern.unit==Plan.WAKE)previewAll();});
        body.addView(preview);repeatFields=box(false);body.addView(repeatFields);
        refreshPattern(false);footer("Apply repeat",CHECK,()->leaveRepeat(true));
    }
    String weekdays(int days){
        if(days==0)return "One session";
        if(days==31)return "Weekdays";
        if(days==127)return "Every day";
        if(days==96)return "Weekends";
        StringBuilder s=new StringBuilder();
        for(int i=0;i<7;i++)if((days&(1<<i))!=0)s.append(new String[]{"Mon","Tue","Wed","Thu","Fri","Sat","Sun"}[i]).append(" ");
        return s.toString().trim();
    }
    void previewAll(){
        Plan p=Store.decode(Store.encode(pattern));p.anchor=selected;p.used=0;
        p.due=p.next(selected-1,zone);if(p.due!=0)timeline(p);
    }
    void preview(){
        Plan p=Store.decode(Store.encode(pattern));p.anchor=selected;p.used=0;
        if(p.unit==0){p.until=0;p.limit=0;}if(p.unit==Plan.WAKE&&p.days==0)p.skipped.clear();
        p.due=p.next(selected-1,zone);
        String title=p.unit==Plan.WAKE?"Up to "+p.limit+(p.auto?" calls":" reminders")+" · "+p.spacing():p.unit==0?"One time":p.repeats();
        long first=p.due;StringBuilder line=new StringBuilder();
        boolean shortStep=p.unit==Plan.WAKE||p.unit==Plan.MINUTE||p.unit==Plan.HOUR;
        for(int i=0;p.due!=0&&i<(p.unit==Plan.WAKE?Math.min(5,p.limit):3);i++){
            if(i>0)line.append(p.unit==Plan.WAKE?"  ›  ":"   ›   ");
            if(p.unit==Plan.WAKE)line.append(Plan.local(p.due,zone).format(DateTimeFormatter.ofPattern(android.text.format.DateFormat.is24HourFormat(this)?"HH:mm":"h:mm")));
            else line.append(shortStep?time(p.due):date(p.due).format(DateTimeFormatter.ofPattern("MMM d")));
            p.advance(p.due,zone);if(p.unit==Plan.WAKE&&p.used==0)break;
        }
        if(p.due!=0&&(p.unit!=Plan.WAKE||p.used>0))line.append(p.unit==Plan.WAKE?"  ·  View all":"   …");
        if(first==0)line.append("Check your dates or weekdays");
        Motion.update(previewTitle,title);Motion.update(previewTimes,line.toString());
        Motion.update(previewInfo,p.unit==Plan.WAKE?weekdays(p.days)+(first==0?"":"  ·  "+day(first)+"  ·  "+time(first)):
                (p.unit==0?day(selected)+" at "+time(selected):(p.limit==0?"No count limit":p.limit+" total")+
                (p.until==0?"":" · Until "+LocalDate.ofEpochDay(p.until))+(shortStep?"":" · "+time(selected))));
    }
    void repeatLabel(String s){
        space(repeatFields,15);repeatFields.addView(text(s,14,620,c.muted));space(repeatFields,8);
    }
    LinearLayout spacingControls;
    void showSpacing(LinearLayout container,Plan p){
        container.removeAllViews();
        if(!p.gradual)stepper(container,"Minutes apart",p.interval,1,120,v->{p.interval=v;preview();});
        else{
            TextView t=center("2 min   ›   3 min   ›   5 min   ›   10 min",14,620,c.accent);
            t.setMinHeight(d(65));container.addView(t);
        }
        Motion.enter(container,d(5));
    }
    void refreshPattern(boolean animate){
        repeatFields.removeAllViews();preview();
        if(animate)Motion.enter(repeatFields,d(9));
        Plan p=pattern;
        if(p.unit==0){
            space(repeatFields,19);row(card(repeatFields),CLOCK,"No repeats","This schedule ends after the first attempt.",null,null);
            return;
        }
        boolean wake=p.unit==Plan.WAKE;
        LinearLayout controls=repeatFields;
        if(!wake){
            repeatLabel("Frequency");
            int[] keys={1,2,3,4,6,5};String[] names={"Minutes","Hours","Days","Weeks","Months","Weekdays"};

            LinearLayout grid=box(false);repeatFields.addView(grid);
            LinearLayout units=null;
            for(int i=0;i<keys.length;i++){
                if(i%3==0){if(i>0)space(grid,6);units=box(true);grid.addView(units);}
                else gap(units,6);
                int k=keys[i];boolean active=p.unit==k;
                TextView t=center(names[i],14,570,active?c.onAccent:c.ink);t.setMinHeight(d(48));t.setSelected(active);
                units.addView(t,weight());
                touch(t,active?c.accent:c.surface,sun?20:13,active?0:c.border,()->{
                    if(k==p.unit)return;unitIntervals[p.unit]=p.interval;p.unit=k;p.interval=Math.max(1,unitIntervals[k]);
                    if(k==Plan.DAYS&&p.days==0)p.days=31;

                    refreshPattern(false);Motion.enter(controls.getChildAt(4),d(6));
                });
            }
            space(repeatFields,10);
        }else{
            repeatLabel("Time between attempts");
            repeatFields.addView(segments(new String[]{"Fixed","Growing"},p.gradual?1:0,k->{
                p.gradual=k==1;preview();
                if(spacingControls!=null)showSpacing(spacingControls,p);
            }));
            space(repeatFields,9);
        }
        LinearLayout limits=card(repeatFields);
        if(p.unit!=Plan.DAYS){
            String unit=wake?"Minutes apart":new String[]{"","Minutes apart","Hours apart","Days apart","Weeks apart","","Months apart"}[p.unit];
            if(wake){spacingControls=box(false);limits.addView(spacingControls);showSpacing(spacingControls,p);}
            else stepper(limits,unit,p.interval,1,9999,v->{p.interval=v;preview();});
            rule(limits);
        }
        if(!wake){
            toggle(limits,"Limit repeats",null,p.limit>0,()->{
                if(p.limit>0){lastLimit=p.limit;p.limit=0;}else p.limit=lastLimit;
                preview();View counter=limits.getChildAt(limits.getChildCount()-1);
                reveal(counter,p.limit>0);
            });
        }
        LinearLayout counter=box(false);limits.addView(counter);
        if(!wake)rule(counter);
        stepper(counter,wake?(p.auto?"Total calls":"Total reminders"):"Total occurrences",p.limit==0?lastLimit:p.limit,wake?2:1,wake?30:999999,v->{p.limit=v;preview();});
        counter.setVisibility(!wake&&p.limit==0?View.GONE:View.VISIBLE);
        if(wake||p.unit==Plan.DAYS){
            repeatLabel(wake?"Retry on":"Repeat on");
            LinearLayout cal=card(repeatFields);
            LinearLayout days=box(true);cal.addView(days);pad(days,0,4);
            LinearLayout skip=box(false);if(wake)repeatFields.addView(skip);
            TextView[] letters=new TextView[7];
            Runnable refreshDays=()->{
                for(int j=0;j<7;j++){
                    boolean on=(p.days&(1<<j))!=0;TextView t=letters[j];t.setSelected(on);
                    t.setTextColor(on?c.onAccent:c.muted);t.setBackground(new InsetDrawable(shape(on?c.accent:0,sun?28:13,0),d(2)));
                }if(wake)exclusions(skip);preview();
            };
            for(int i=0;i<7;i++){
                int bit=1<<i;TextView t=center(new String[]{"M","T","W","T","F","S","S"}[i],15,620,c.ink);
                t.setContentDescription(DayOfWeek.of(i+1).toString());t.setMinHeight(d(48));letters[i]=t;
                t.setOnClickListener(v->{p.days^=bit;refreshDays.run();pulse(t);});
                days.addView(t,weight());
            }
            refreshDays.run();rule(cal);LinearLayout quick=box(true);cal.addView(quick);
            for(int mask:new int[]{wake?0:96,31,127}){
                TextView t=center(mask==0?"Just once":mask==31?"Mon–Fri":mask==96?"Sat–Sun":"Every day",13,580,c.accent);
                t.setMinHeight(d(48));touch(t,0,16,0,()->{p.days=mask;refreshDays.run();});quick.addView(t,weight());
            }
        }
        if((wake||p.unit==Plan.MINUTE)&&p.auto){
            space(repeatFields,12);LinearLayout l=card(repeatFields);
            toggle(l,"Stop on connection","Check before each retry",p.stopConnected,()->{
                p.stopConnected=!p.stopConnected;
                if(p.stopConnected&&!engine.logAccess())requestPermissions(new String[]{Manifest.permission.READ_CALL_LOG},8);
            });
            description(repeatFields,"Voicemail and missing records also stop retries.");
        }
        if(!wake){
            space(repeatFields,10);LinearLayout until=card(repeatFields);
            row(until,CALENDAR,"End date",p.until==0?"None":LocalDate.ofEpochDay(p.until).toString(),CHEVRON,()->pickDate(true));
            if(p.until!=0)row(until,CLOSE,"Remove end date",null,null,()->{p.until=0;refreshPattern(false);});
        }
    }
    void stepper(LinearLayout container,String label,int initial,int min,int max,IntConsumer change){
        LinearLayout r=box(true);r.setPadding(d(15),d(6),d(6),d(6));container.addView(r);
        r.addView(text(label,15,550,c.ink),weight());
        EditText amount=input(label,""+initial,InputType.TYPE_CLASS_NUMBER,6);amount.setGravity(Gravity.CENTER);
        pad(amount,0,4);amount.setSelectAllOnFocus(true);amount.setTextColor(c.accent);amount.setContentDescription(label);
        int[] current={initial};
        amount.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int n){}
            public void onTextChanged(CharSequence s,int a,int b,int n){}
            public void afterTextChanged(Editable e){
                if(e.length()==0)return;int n=Integer.parseInt(e.toString());
                if(n<min||n>max){amount.setError(min+" to "+max);return;}
                amount.setError(null);current[0]=n;change.accept(n);
            }
        });
        amount.setOnFocusChangeListener((v,has)->{if(!has){amount.setText(Integer.toString(current[0]));amount.setError(null);}});
        for(int direction:new int[]{-1,1}){
            TextView b=center(direction<0?"−":"+",24,470,c.accent);b.setContentDescription((direction<0?"Decrease ":"Increase ")+label);
            touch(b,c.raised,25,0,()->{
                keyboardOff();amount.clearFocus();int n=Math.max(min,Math.min(max,current[0]+direction));
                amount.setText(Integer.toString(n));pulse(amount);
            });r.addView(b,lp(d(48),d(48)));
            if(direction<0)r.addView(amount,lp(d(61),H));
        }
    }
    void pulse(View t){
        if(!android.animation.ValueAnimator.areAnimatorsEnabled())return;
        t.animate().cancel();t.setScaleX(.91f);t.setScaleY(.91f);t.animate().scaleX(1).scaleY(1).setDuration(185).setInterpolator(Motion.EASE).start();
    }
    void reveal(View v,boolean show){
        if(v.getParent() instanceof ViewGroup&&android.animation.ValueAnimator.areAnimatorsEnabled())
            android.transition.TransitionManager.beginDelayedTransition((ViewGroup)v.getParent(),new android.transition.AutoTransition().setOrdering(android.transition.TransitionSet.ORDERING_TOGETHER).setDuration(185).setInterpolator(Motion.EASE));
        v.setVisibility(show?View.VISIBLE:View.GONE);
    }
    boolean needsLine(){
        if(!engine.phone()||engine.accounts().size()<2)return false;
        if(checkSelfPermission(Manifest.permission.READ_PHONE_STATE)!=android.content.pm.PackageManager.PERMISSION_GRANTED)return true;
        try{return engine.telecom.getDefaultOutgoingPhoneAccount("tel")==null;}
        catch(RuntimeException e){return true;}
    }
    void selectSim(){
        if(!engine.phone()){phonePermission();return;}
        List<PhoneAccountHandle> accounts=engine.accounts();String[] options=new String[accounts.size()+1];options[0]="Phone default";
        int active=draft.account.isEmpty()?0:-1;
        for(int i=0;i<accounts.size();i++){options[i+1]=engine.label(accounts.get(i),i);if(engine.key(accounts.get(i)).equals(draft.account))active=i+1;}
        choice("SIM card",options,active,k->{draft.account=k==0?"":engine.key(accounts.get(k-1));draft.sim=options[k];render(true);});
    }
    void runRow(LinearLayout sheetBody,Plan p){
        row(sheetBody,BOLT,"Run now",p.auto?"Call once":"Send one reminder",null,()->{close();runNow(p);});
    }
    void runNow(Plan source){
        Plan once=source.immediate();
        if(once.number.isEmpty()){
            if(page==1){numberField.setError("Enter a phone number with 5–15 digits.");numberField.requestFocus();}
            else message("Check the phone number.");
            return;
        }
        if(once.auto&&!engine.phone()){phonePermission();return;}
        if((once.auto||engine.phone())&&!engine.valid(once)){message("Emergency and service numbers are unavailable.");return;}
        if(!once.auto&&!engine.notifications()){notificationPermission();return;}
        if(once.auto&&once.timer>0){
            if(!engine.notifications()){notificationPermission();return;}
            if(!engine.exact()){exactPermission();return;}
        }
        Plan candidate=store.list().stream().filter(p->p.canCount(System.currentTimeMillis())&&p.auto==once.auto&&
            p.number.equals(once.number)&&p.ext.equals(once.ext)&&(source.id==0||p.id==source.id)).findFirst().orElse(null);
        if(!once.auto){if(candidate!=null)earlyChoice(once,candidate);else dispatchOnce(once);return;}
        List<PhoneAccountHandle> lines=engine.accounts();
        boolean missing=!once.account.isEmpty()&&lines.stream().noneMatch(h->engine.key(h).equals(once.account));
        if(missing||once.account.isEmpty()&&needsLine()){
            if(lines.isEmpty()){message("No SIM available.");return;}
            String[] labels=new String[lines.size()];
            for(int i=0;i<lines.size();i++)labels[i]=engine.label(lines.get(i),i);
            choice("Choose a SIM",labels,-1,k->{
                once.account=engine.key(lines.get(k));once.sim=labels[k];confirmRun(once,candidate);
            });
        }else confirmRun(once,candidate);
    }
    void earlyChoice(Plan once,Plan p){
        LinearLayout panel=panel(once.auto?"Call now?":"Send reminder?");
        description(panel,p.name()+" · "+once.number+(once.auto?"\n"+(once.account.isEmpty()?"Phone default":once.sim)+(once.speaker?" · Speaker on":""):"")+
            "\nFirst attempt at "+time(p.due));
        row(panel,BOLT,once.auto?"Call once":"Send once","Keep the "+time(p.due)+" attempt",CHEVRON,()->{close();dispatchOnce(once);});
        rule(panel);row(panel,REFRESH,"Count as first try","Replace "+time(p.due)+" · Next "+time(p.due+p.gapMinutes(1)*60000L),CHEVRON,()->{
            close();String error=engine.countNow(p,once);
            message(error==null?"First attempt counted":error);if(error==null&&page==1){tab=0;home();}
        });show();
    }
    void confirmRun(Plan once,Plan candidate){
        if(candidate!=null){earlyChoice(once,candidate);return;}
        String line=once.account.isEmpty()?"Phone default":once.sim;
        confirm("Call now?",once.number+(once.ext.isEmpty()?"":"  ·  Ext. "+once.ext)+"\n"+line+
            (once.speaker?"  ·  Speaker on":"")+"\n\nOne call only. Your schedule stays the same.","Call now",()->dispatchOnce(once));
    }
    void dispatchOnce(Plan once){
        String error=engine.runNow(once);
        message(error!=null?error:once.auto?"Dial requested":"Reminder sent");
    }
    boolean canSave(Plan p){
        if(!engine.exact()){exactPermission();return false;}
        if(!engine.notifications()){notificationPermission();return false;}
        if(p.auto&&!engine.phone()){phonePermission();return false;}
        return true;
    }
    void save(){
        capture();keyboardOff();Plan p=Store.decode(Store.encode(draft));
        p.number=Plan.normalize(p.number);
        if(p.number.isEmpty()){numberField.setError("Enter a valid phone number (5–15 digits).");numberField.requestFocus();return;}
        if(!canSave(p))return;
        if(p.auto&&p.stopConnected&&!engine.logAccess()){message("Allow Call Log or disable Stop on connection.");return;}
        if(p.unit==Plan.WAKE){
            if(!p.fits(selected,zone)){message("Finish all attempts before midnight.");return;}
            p.used=0;
        }
        p.dialedAt=0;
        if((p.auto||engine.phone())&&!engine.valid(p)){message("Emergency and service numbers are unavailable.");return;}
        if(p.auto&&p.account.isEmpty()&&needsLine()){
            List<PhoneAccountHandle> lines=engine.accounts();String[] labels=new String[lines.size()];
            for(int i=0;i<lines.size();i++)labels[i]=engine.label(lines.get(i),i);
            choice("Choose a SIM for this call",labels,-1,k->{
                draft.account=engine.key(lines.get(k));draft.sim=labels[k];render(true);save();
            });return;
        }
        if(p.auto&&!p.account.isEmpty()&&engine.accounts().stream().noneMatch(h->engine.key(h).equals(p.account))){message("Choose an available SIM.");return;}
        if(selected<=System.currentTimeMillis()){message("Choose a future date and time.");return;}
        boolean same=p.id!=0&&p.unit==Plan.MONTH&&Store.decode(original).unit==Plan.MONTH;
        boolean keepMove=p.id!=0&&selected==p.due&&p.movedFrom!=0&&Store.decode(original).unit==p.unit;
        boolean keepPause=p.id!=0&&p.resumeDay>0&&selected==p.due&&Store.decode(original).unit==p.unit
            &&Store.decode(original).interval==p.interval&&Store.decode(original).days==p.days;
        if(!keepMove&&!keepPause){p.anchor=p.nextAnchor(selected,same);p.movedFrom=0;}
        p.session=0;p.lastZone=ZoneId.systemDefault().getId();
        if(!keepPause)p.resumeDay=0;
        p.deferrals=0;p.result="";p.enabled=true;
        if(p.limit>0&&p.limit<=p.used){message("The total needs to exceed "+p.used+" past occurrences.");return;}
        p.due=keepMove?selected:p.next(keepPause?selected-1:System.currentTimeMillis(),zone);
        if(p.due==0){message("Check the repeat days and end date.");return;}
        Plan old=store.get(p.id);
        if(old!=null&&original!=null&&!Store.encode(old).equals(original)){message("Schedule changed. Review the latest time.");home();return;}
        if(p.id!=0&&old==null){message("This schedule has ended. Create a new one.");home();return;}
        if(p.auto&&(p.unit!=0||old!=null&&old.result.equals("Review restored schedule"))){
            String stop=p.limit==0?"No count limit":(p.limit-p.used)+" remaining";
            if(p.unit==Plan.WAKE)stop=weekdays(p.days)+(p.skipped.isEmpty()?"":" · "+p.skipped.size()+" exceptions");if(p.stopConnected)stop+=" · Stop on connection";
            if(p.until!=0)stop+=" · Ends "+LocalDate.ofEpochDay(p.until);
            confirm(p.unit==Plan.ONCE?"Enable restored call?":"Repeat automatic calls?",p.number+"\n"+p.repeats()+" · "+stop+"\nFirst call "+day(p.due)+" at "+time(p.due)+"\nCarrier rates may apply.","Schedule",()->commitPlan(p,old));
        }else commitPlan(p,old);
    }
    void commitPlan(Plan p,Plan old){
        checkOverlap(p,()->commitChecked(p,old));
    }
    void commitChecked(Plan p,Plan old){
        if(p.due<=System.currentTimeMillis()){message("Choose a future time.");return;}
        if(old!=null&&!Store.encode(old).equals(Store.encodeOrEmpty(store.get(old.id)))){
            message("Schedule changed. Reopen it to continue.");home();return;
        }
        if(p.id==0)p.id=store.newId();
        engine.cancel(p.id);
        if(!store.save(p)||!engine.arm(p)){
            if(old==null)store.remove(p.id);else{store.save(old);engine.arm(old);}
            message("Couldn’t set the alarm. Check special access.");return;
        }
        if(p.retrying())engine.retryNotice(p);
        if(old!=null&&p.resumeDay!=0&&p.resumeDay!=old.resumeDay)remember(Store.encode(old),p,"Paused until "+LocalDate.ofEpochDay(p.resumeDay));
        message((p.auto?"Call scheduled":"Reminder set")+" · "+time(p.due));tab=0;home();
    }
    static final String REPO="https://github.com/w-rakeeb/call-scheduler-android";
    void go(int target){page=target;render(false);}
    void browse(String url){
        try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}
        catch(ActivityNotFoundException e){message("No browser available.");}
    }
    TextView countdown;
    long nextTick;
    final Runnable ticker=new Runnable(){
        public void run(){
            if(!resumed||page!=0||tab!=0||countdown==null||countdown.getWindowToken()==null)return;
            long sec=Math.max(0,(nextTick-System.currentTimeMillis()+999)/1000);
            countdown.setText(sec==0?"Due now":String.format(Locale.ROOT,"%02d:%02d",sec/60,sec%60));
            handler.postDelayed(this,1000);
        }
    };
    long shownEnd;
    void completedSession(){
        JSONArray events=store.history();
        JSONObject last=events.optJSONObject(events.length()-1);
        if(last==null||System.currentTimeMillis()-last.optLong("at")>900000)return;
        Plan past=Store.decode(last.optString("plan"));
        if(past==null||past.unit!=Plan.WAKE||past.number.isEmpty())return;
        Plan next=store.get(past.id);
        if(next!=null&&(!next.enabled||next.due==past.due))return;
        String detail=last.optString("status");
        if(next!=null&&next.enabled)detail+="\nNext · "+day(next.due)+" at "+time(next.due);
        LinearLayout done=card(body);
        row(done,CHECK,"Session finished",detail,CHEVRON,()->{tab=1;render(false);});
        if(shownEnd!=last.optLong("at")){shownEnd=last.optLong("at");Motion.enter(done,d(15));}
        space(body,14);
    }
    void live(Plan p){
        FrameLayout sky=new FrameLayout(this);sky.setBackground(shape(c.wash,26,0));sky.setClipToOutline(true);
        Horizon art=new Horizon(this);art.progress=(float)p.used/p.limit;
        if(android.animation.ValueAnimator.areAnimatorsEnabled()){
            android.animation.ValueAnimator rise=android.animation.ValueAnimator.ofFloat((p.used-1f)/p.limit,art.progress);
            rise.setDuration(520);rise.setInterpolator(Motion.EASE);
            rise.addUpdateListener(v->{art.progress=(float)v.getAnimatedValue();art.invalidate();});rise.start();
        }
        FrameLayout.LayoutParams signal=new FrameLayout.LayoutParams(d(94),d(65),Gravity.END|Gravity.CENTER_VERTICAL);
        signal.rightMargin=d(19);
        if(getResources().getConfiguration().screenWidthDp>=350&&getResources().getConfiguration().fontScale<1.25f)sky.addView(art,signal);
        LinearLayout words=box(false);pad(words,18,17);
        TextView tag=text("NEXT ATTEMPT   ·   "+(p.used+1)+" / "+p.limit,12,680,c.ink);tag.setLetterSpacing(.065f);words.addView(tag);
        space(words,5);countdown=text("",37,660,c.ink);words.addView(countdown);nextTick=p.due;
        words.addView(text("Next at "+time(p.due),15,540,c.accent));sky.addView(words,new FrameLayout.LayoutParams(W,H));
        body.addView(sky,lp(W,H));
        handler.removeCallbacks(ticker);countdown.post(ticker);space(body,10);
        LinearLayout controls=card(body);
        StringBuilder upcoming=new StringBuilder();
        long slot=p.due;
        for(int i=p.used;i<p.limit&&i<p.used+3;i++){
            if(i>p.used)upcoming.append("  ›  ");
            upcoming.append(time(slot));slot+=p.gapMinutes(i+1)*60000L;
        }
        if(p.limit-p.used>3)upcoming.append("  …");
        row(controls,p.auto?PHONE:BELL,p.name(),upcoming.toString(),CHEVRON,()->timeline(p));
        rule(controls);LinearLayout buttons=box(true);pad(buttons,10,10);
        buttons.addView(button("Delay",null,false,()->moveOne(p)),weight());gap(buttons,8);
        buttons.addView(button("Stop retries",null,true,()->engine.stop(p.id,p.due,"Retries stopped")),new LinearLayout.LayoutParams(0,H,1.4f));
        controls.addView(buttons);space(body,16);
    }
    void timeline(Plan plan){
        Plan p=Store.decode(Store.encode(plan));
        LinearLayout panel=panel("All attempts");
        long ts=p.due;
        description(panel,weekdays(p.days)+"  ·  "+p.spacing());
        for(int i=p.used;i<p.limit;i++){
            if(i>p.used)rule(panel);
            row(panel,i==p.used?CLOCK:null,time(ts),"Attempt "+(i+1)+" of "+p.limit,null,null);
            ts+=p.gapMinutes(i+1)*60000L;
        }show();
    }
    void moveOne(Plan p){
        ZoneId z=p.zone();LocalDateTime start=Plan.local(p.due,z);
        TimePickerDialog picker=new TimePickerDialog(this,dialogStyle(),(v,h,m)->{
            long to=Plan.millis(start.toLocalDate().atTime(h,m),z);
            if(!p.canMove(to,System.currentTimeMillis(),z)){
                message(p.retrying()?"Delay this attempt without crossing midnight.":"Choose a future time before the following occurrence.");return;
            }
            Plan changed=Store.decode(Store.encode(p));changed.moveTo(to);
            String end=p.unit==Plan.WAKE?"\nLast attempt "+inZone(changed.lastAttempt(to),z):"";
            confirm("Move this occurrence?",p.name()+"\n"+inZone(p.due,z)+"  →  "+inZone(to,z)+end+
                "\n"+z.getId()+" · Regular times stay the same.","Move",()->{
                if(!canSave(changed))return;
                commitPlan(changed,p);
            });
        },start.getHour(),start.getMinute(),android.text.format.DateFormat.is24HourFormat(this));
        picker.setTitle((p.retrying()?"Delay until":"Next time only")+" · "+z.getId());picker.show();
    }
    String inZone(long ts,ZoneId z){
        java.text.DateFormat f=android.text.format.DateFormat.getTimeFormat(this);
        f.setTimeZone(TimeZone.getTimeZone(z));return f.format(new Date(ts));
    }
    void chooseZone(){
        capture();LinearLayout l=panel("Time zone");
        row(l,SYSTEM,"Follow phone",ZoneId.systemDefault().getId(),draft.fixedZone.isEmpty()?CHECK:null,()->setZone(""));
        row(l,CLOCK,"Keep current zone",ZoneId.systemDefault().getId(),null,()->setZone(ZoneId.systemDefault().getId()));
        EditText find=input("Find a city or time zone","",InputType.TYPE_CLASS_TEXT,64);
        find.setBackground(shape(c.raised,15,0));l.addView(find);
        LinearLayout results=box(false);l.addView(results);
        TreeSet<String> zones=new TreeSet<>(ZoneId.getAvailableZoneIds());
        Runnable refresh=()->{
            results.removeAllViews();String q=value(find).toLowerCase(Locale.ROOT).replace(' ','_');
            int n=0;
            for(String id:zones)if((id.contains("/")||id.equals("UTC"))&&id.toLowerCase(Locale.ROOT).contains(q)){
                long when=Plan.millis(Plan.local(selected,zone),ZoneId.of(id));
                String local=Plan.local(when,ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("MMM d"))+" · "+inZone(when,ZoneId.systemDefault())+" on phone";
                row(results,null,id.replace('_',' '),local,id.equals(draft.fixedZone)?CHECK:null,()->setZone(id));
                if(++n==12)break;
            }
            if(n==0)description(results,"No matching zones");
        };
        find.addTextChangedListener(new TextWatcher(){
            public void afterTextChanged(Editable e){refresh.run();}
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
        });refresh.run();show();
    }
    void setZone(String id){
        LocalDateTime wall=Plan.local(selected,zone);draft.fixedZone=id;
        selected=Plan.millis(wall,draft.zone());close();render(true);
    }
    void grouping(JSONArray h,Map<String,List<JSONObject>> groups){
        for(int i=h.length()-1;i>=0;i--){
            JSONObject o=h.optJSONObject(i);if(o==null)continue;
            Plan p=Store.decode(o.optString("plan"));boolean err=o.optBoolean("error");
            if(p==null||!matches(p)||filter==1&&err||filter==2&&!err)continue;
            String key=p.unit==Plan.WAKE?"w"+p.id+"/"+p.number+"/"+(p.session>0?p.session:p.due):"e"+i;
            groups.computeIfAbsent(key,k->new ArrayList<>()).add(o);
        }
    }
    String eventLabel(JSONObject o){
        return day(o.optLong("at"))+" · "+time(o.optLong("at"))+"\n"+o.optString("status");
    }
    void sessionHistory(List<JSONObject> events,Plan p){
        LinearLayout l=panel(p.name());
        Plan future=store.get(p.id);
        description(l,(p.sim.isEmpty()?"Phone default":p.sim)+(future!=null&&future.enabled?
            "\nNext · "+day(future.due)+" at "+time(future.due):""));
        for(int i=events.size()-1;i>=0;i--){
            JSONObject o=events.get(i);
            Plan snapshot=Store.decode(o.optString("plan"));
            row(l,o.optBoolean("error")?INFO:CLOCK,time(o.optLong("at")),o.optString("status"),CHEVRON,
                ()->{close();historyItem(snapshot,o.optString("status"),o.optLong("at"));});
            if(i!=0)rule(l);
        }
        rule(l);runRow(l,p);l.addView(button("Schedule again",null,true,()->{close();duplicate(p);}),lp(W,H));show();
    }
    void readiness(){
        LinearLayout l=panel("Readiness check");
        List<Plan> enabled=new ArrayList<>();
        for(Plan p:store.list())if(p.enabled&&!p.number.isEmpty())enabled.add(p);
        NotificationManager nm=engine.nm;
        description(l,enabled.isEmpty()?"No active schedules":enabled.size()+" active · Next "+day(enabled.get(0).due)+" at "+time(enabled.get(0).due));
        row(l,CLOCK,"Exact alarms",engine.exact()?"Allowed":"Enable Alarms & reminders",engine.exact()?CHECK:CHEVRON,this::exactPermission);
        rule(l);row(l,BELL,"Notifications",engine.notifications()?"Allowed":"Enable notifications",engine.notifications()?CHECK:CHEVRON,this::notificationPermission);
        if(enabled.stream().anyMatch(x->x.auto)){
            rule(l);row(l,PHONE,"Phone",engine.phone()?"Calling allowed":"Check line and access",engine.phone()?CHECK:CHEVRON,this::phonePermission);
        }
        for(Plan p:enabled){
            ArrayList<String> flags=new ArrayList<>();
            if(p.auto&&engine.phone()){
                if(engine.accounts().isEmpty())flags.add("No calling line");
                else if(p.account.isEmpty()&&needsLine())flags.add("Select a SIM");
                else if(!p.account.isEmpty()&&engine.accounts().stream().noneMatch(a->engine.key(a).equals(p.account)))flags.add("SIM unavailable");
            }
            if(p.auto&&p.stopConnected&&!engine.logAccess())flags.add("Check Call Log");
            String ch=p.auto?"retries":"reminder"+(p.sound?"S":"")+(p.vibrate?"V":"");
            NotificationChannel nc=nm.getNotificationChannel(ch);
            if((!p.auto||p.unit==Plan.WAKE||p.unit==Plan.MINUTE)&&nc!=null){
                if(nc.getImportance()==0)flags.add("Channel blocked");
                else if(!p.auto&&p.sound&&nc.getSound()==null)flags.add("Channel muted");
            }
            rule(l);row(l,flags.isEmpty()?CHECK:INFO,p.name(),flags.isEmpty()?"No issues detected":String.join(" · ",flags),CHEVRON,()->{close();edit(p);});
        }
        description(l,"Network service and battery restrictions can still affect delivery.");
        l.addView(button("Test reminder · 15 sec",null,true,()->{close();test(false);}),lp(W,H));show();
    }
    void widget(){
        android.appwidget.AppWidgetManager manager=android.appwidget.AppWidgetManager.getInstance(this);
        if(manager==null||!manager.isRequestPinAppWidgetSupported()||
            !manager.requestPinAppWidget(new ComponentName(this,ScheduleWidget.class),null,null))
            message("Long-press Home and choose Widgets → Call Scheduler.");
    }
    void privacy(){
        if(engine.privateMode())getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        if(Build.VERSION.SDK_INT>=33)setRecentsScreenshotEnabled(!engine.privateMode());
    }
    void privacyChanged(){
        boolean on=!engine.privateMode();
        prefs.edit().putBoolean("privacy",on).commit();privacy();
        if(on){
            engine.nm.cancelAll();
            for(Plan p:store.list())if(p.retrying()||p.enabled&&p.unit==Plan.MINUTE&&p.dialedAt>0)engine.retryNotice(p);
        }
        ScheduleWidget.refresh(this);
    }
    void templates(){
        LinearLayout l=panel("Templates");int count=0;
        for(String key:new TreeSet<>(prefs.getAll().keySet()))if(key.startsWith("template.")){
            Plan p=Store.decode(prefs.getString(key,null));if(p==null)continue;
            if(count++>0)rule(l);
            LinearLayout r=row(l,PRESET,key.substring(9),p.repeats()+" · "+inZone(p.anchor,p.zone()),null,null);
            r.addView(tool(TRASH,"Remove template",()->confirm("Remove template?",key.substring(9),"Remove",()->{
                prefs.edit().remove(key).apply();templates();
            })));
            touch(r,0,17,0,()->{close();duplicate(p);});
        }
        if(count==0)description(l,"Open a saved schedule’s menu and choose Save as template. Templates include the contact and timing.");
        show();
    }
    void saveTemplate(Plan p){
        LinearLayout l=panel("Save as template");
        EditText title=input("Template name",p.title,InputType.TYPE_CLASS_TEXT,50);
        title.setBackground(shape(c.raised,15,0));l.addView(title);description(l,"Includes the contact, time and preferences. Excludes past attempts and exceptions.");
        l.addView(button("Save template",null,true,()->{
            String key="template."+value(title);
            if(value(title).isEmpty()||prefs.contains(key)){title.setError("Choose a unique name");return;}
            Plan copy=Store.decode(Store.encode(p));copy.skipped.clear();copy.until=0;copy.due=copy.anchor;
            prefs.edit().putString(key,Store.encode(copy)).apply();close();message("Template saved");
        }),lp(W,H));show();
    }
    void backups(){
        LinearLayout l=panel("Schedules");
        description(l,"Use password protection for private data. Choose a private location. Templates and history are optional. Favorites, photos and SIM identifiers stay on this phone.");
        row(l,OPEN,"Export schedules","Encrypted file or readable JSON",CHEVRON,this::selectExport);
        rule(l);row(l,RESTORE,"Restore schedules","Review new entries and skip duplicates",CHEVRON,()->{
            close();
            try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),82);}
            catch(ActivityNotFoundException e){message("No document picker available");}
        });show();
    }
    void selectExport(){
        List<Plan> plans=store.list();plans.removeIf(p->p.number.isEmpty());
        exportTemplates=false;exportHistory=false;protectExport=true;
        LinearLayout l=panel("Export schedules");
        description(l,"Choose what to include. Store your file and password separately.");
        toggle(l,"Password protection","Encrypted backup · off saves readable JSON",true,()->protectExport=!protectExport);
        toggle(l,"Templates","All saved templates",false,()->exportTemplates=!exportTemplates);
        toggle(l,"History","Includes numbers, times and notes",false,()->exportHistory=!exportHistory);
        rule(l);
        Set<Integer> selectedIds=new LinkedHashSet<>();
        for(Plan p:plans){
            if(!selectedIds.isEmpty())rule(l);
            selectedIds.add(p.id);
            toggle(l,p.name(),p.number+" · "+time(p.due),true,()->{if(!selectedIds.remove(p.id))selectedIds.add(p.id);});
        }
        space(l,12);
        l.addView(button("Choose file",OPEN,true,()->{
            if(selectedIds.isEmpty()&&!exportTemplates&&!exportHistory){message("Choose what to export");return;}
            exportIds=selectedIds.stream().mapToInt(Integer::intValue).toArray();
            close();
            try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType(protectExport?"application/octet-stream":"application/json").putExtra(Intent.EXTRA_TITLE,"Call-Scheduler-"+LocalDate.now()+(protectExport?".csb":".json")),81);}
            catch(ActivityNotFoundException e){message("No document picker available");}
        }),lp(W,H));show();
    }
    void transfer(Uri uri,boolean exporting,char[] pass,byte[] originalFile){
        if(!"content".equals(uri.getScheme())){message("Choose a document provider.");return;}
        if(pass!=null)message(exporting?"Encrypting backup…":"Unlocking backup…");
        new Thread(()->{
            try{
                if(exporting){
                    List<Plan> chosen=new ArrayList<>();
                    if(exportIds!=null)for(int id:exportIds){
                        Plan p=store.get(id);if(p!=null)chosen.add(p);
                    }
                    if(chosen.isEmpty()&&(!exportTemplates||prefs.getAll().keySet().stream().noneMatch(k->k.startsWith("template.")))
                        &&(!exportHistory||store.history().length()==0)){runOnUiThread(()->message("No entries selected"));return;}
                    String raw=Archive.export(chosen,store,exportTemplates,exportHistory);
                    if(protectExport&&pass==null)throw new java.io.IOException();
                    byte[] bytes=raw.getBytes("UTF-8");if(pass!=null)bytes=BackupCipher.crypt(bytes,pass,true);
                    try(java.io.OutputStream out=getContentResolver().openOutputStream(uri,"wt")){out.write(bytes);}
                    runOnUiThread(()->message("Backup saved"));
                }else{
                    Archive.Contents items;
                    byte[] source=originalFile;
                    if(source==null)try(java.io.InputStream in=getContentResolver().openInputStream(uri)){source=BackupCipher.read(in);}
                    if(BackupCipher.encrypted(source)&&pass==null){
                        byte[] bytes=source;
                        runOnUiThread(()->{if(resumed&&!locked())password(false,key->transfer(uri,false,key,bytes));});return;
                    }
                    if(pass!=null)source=BackupCipher.crypt(source,pass,false);
                    items=Archive.unique(Archive.parse(new java.io.ByteArrayInputStream(source)),store);
                    runOnUiThread(()->{
                        if(!resumed||locked()||isFinishing()||isDestroyed())return;
                        if(items.empty()){message("Already restored. No new entries.");return;}
                        confirm("Review backup",items.summary()+"\n\nNew schedules stay paused until reviewed. Only the newest 250 history entries are kept.","Restore",()->{
                            try{
                                Archive.Contents added=Archive.restore(items,store);tab=0;home();
                                message(added.empty()?"Already restored":"Backup restored");
                            }catch(Exception error){message("Couldn’t restore backup");}
                        });
                    });
                }
            }catch(Exception|StackOverflowError e){runOnUiThread(()->message(exporting?"Couldn’t export schedules":"Check the password or backup file"));}finally{if(pass!=null)Arrays.fill(pass,(char)0);}
        }).start();
    }
    final Portraits portraits=new Portraits();
    String photoNumber;
    boolean favorite(String n){return prefs.contains("favorite."+n);}
    List<Plan> favorites(){
        List<Plan> list=new ArrayList<>();
        for(String k:prefs.getAll().keySet())if(k.startsWith("favorite.")){
            Plan p=new Plan();p.number=k.substring(9);p.title=prefs.getString(k,"");list.add(p);
        }
        list.sort(Comparator.comparing(Plan::name,String.CASE_INSENSITIVE_ORDER));return list;
    }
    void scheduleFor(Plan p){
        close();edit(forNumber(p));
    }
    HorizontalScrollView rail(LinearLayout parent,LinearLayout items){
        HorizontalScrollView rail=new HorizontalScrollView(this);
        rail.setHorizontalScrollBarEnabled(false);rail.addView(items);parent.addView(rail,lp(W,H));return rail;
    }
    void favoriteRail(){
        List<Plan> saved=favorites();if(saved.isEmpty())return;
        LinearLayout line=box(true);line.addView(text("Favorites",18,630,c.ink),weight());
        TextView manage=text("Manage",14,580,c.accent);manage.setMinHeight(d(44));pad(manage,8,0);
        touch(manage,0,14,0,this::managePeople);line.addView(manage);body.addView(line);
        LinearLayout items=box(true);rail(body,items);
        for(Plan p:saved){
            LinearLayout user=box(false);user.setGravity(Gravity.CENTER);pad(user,3,6);
            user.addView(contactBadge(p,46));space(user,6);
            TextView name=center(p.name(),13,540,c.ink);single(name);user.addView(name,lp(W,H));
            user.setContentDescription("Schedule for "+p.name()+", "+p.number);
            touch(user,0,14,0,()->scheduleFor(p));
            user.setOnLongClickListener(v->{profile(p);return true;});
            items.addView(user,lp(d(84),H));gap(items,4);
        }
        space(body,8);
    }
    void managePeople(){
        LinearLayout l=panel("Favorites");
        List<Plan> saved=favorites();
        description(l,"Tap a favorite on Calls to start a schedule. Hold to open the profile.");
        Set<String> seen=new HashSet<>();
        for(Plan p:saved){seen.add(p.number);row(l,STAR,p.name(),p.title.isEmpty()?null:p.number,CHEVRON,()->profile(p));}
        List<Plan> available=store.list();
        JSONArray history=store.history();
        for(int i=0;i<history.length();i++)available.add(Store.decode(history.optJSONObject(i).optString("plan")));
        boolean first=true;
        for(Plan p:available)if(p!=null&&!p.number.isEmpty()&&seen.add(p.number)){
            if(first){rule(l);description(l,"From schedules and history");first=false;}
            row(l,PERSON,p.name(),p.title.isEmpty()?null:p.number,CHEVRON,()->profile(p));
        }
        if(seen.isEmpty())description(l,"Save a schedule to add your first favorite.");
        show();
    }
    void profile(Plan p){
        String number=Plan.normalize(p.number);if(number.isEmpty())return;
        boolean pinned=favorite(number);
        Plan person=new Plan();person.number=number;person.title=prefs.getString("favorite."+number,p.title);
        LinearLayout l=panel("Contact profile");
        LinearLayout who=box(true);pad(who,14,10);who.addView(contactBadge(person,58));gap(who,14);
        LinearLayout label=box(false);label.addView(text(person.name(),20,640,c.ink));
        if(!person.title.isEmpty())label.addView(text(number,15,440,c.muted));who.addView(label,weight());l.addView(who);
        space(l,6);l.addView(button("New schedule",PLUS,true,()->scheduleFor(person)),lp(W,H));
        row(l,STAR,pinned?"Remove favorite":"Add to favorites",null,null,()->{
            if(pinned){portraits.remove(this,number);prefs.edit().remove("favorite."+number).apply();}
            else prefs.edit().putString("favorite."+number,p.title).apply();
            render(true);profile(person);
        });
        if(prefs.contains("rule."+number))row(l,RESTORE,"Clear contact defaults",null,null,()->{prefs.edit().remove("rule."+number).apply();profile(person);});
        if(pinned){
            boolean has=portraits.get(this,number)!=null;
            row(l,PERSON,has?"Change photo":"Choose photo",null,CHEVRON,()->{
                photoNumber=number;close();
                try{startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE),83);}
                catch(ActivityNotFoundException e){message("No photo picker available");}
            });
            if(has)row(l,TRASH,"Remove photo",null,null,()->{portraits.remove(this,number);render(true);profile(person);});
        }
        boolean first=true;
        for(Plan q:store.list())if(q.number.equals(number)){
            if(first){rule(l);description(l,"Schedules");first=false;}
            row(l,q.auto?PHONE:BELL,(q.enabled?day(q.due):"Paused")+" · "+time(q.due),q.repeats(),CHEVRON,()->options(q));
        }
        JSONArray h=store.history();int shown=0;
        for(int i=h.length()-1;i>=0&&shown<3;i--){
            JSONObject o=h.optJSONObject(i);Plan q=Store.decode(o.optString("plan"));
            if(q==null||!q.number.equals(number))continue;
            if(shown++==0){rule(l);description(l,"Recent activity");}
            long at=o.optLong("at");String status=o.optString("status");
            row(l,ACTIVITY,status,day(at)+" · "+time(at),CHEVRON,()->historyItem(q,status,at));
        }
        show();
    }
    void photoResult(String number,Uri uri){
        new Thread(()->{
            try{
                Bitmap b=Portraits.read(this,uri);
                runOnUiThread(()->{
                    if(isFinishing()||isDestroyed()||!favorite(number))return;
                    try{portraits.put(this,number,b);render(true);message("Photo saved");}
                    catch(Exception e){message("Couldn’t save photo");}
                });
            }catch(Exception e){runOnUiThread(()->message("Choose another image"));}
        }).start();
    }
    void quickTimes(LinearLayout when){
        long now=System.currentTimeMillis();
        LinearLayout items=box(true);items.setPadding(d(12),0,d(12),d(9));when.addView(items,lp(W,H));
        float available=(Math.min(640,getResources().getConfiguration().screenWidthDp)-60)/getResources().getConfiguration().fontScale;
        boolean compact=available<326;
        boolean full=android.text.format.DateFormat.is24HourFormat(this);
        String[] labels={"+10 min","+30 min",full?"Tonight\n20:00":"Tonight\n8 PM",full?"Tomorrow\n09:00":"Tomorrow\n9 AM"};
        for(int k=0;k<labels.length;k++){
            int option=k;if(SchedulePolicy.shortcut(k,now,zone)<=now)continue;
            if(compact&&items.getChildCount()>=3){
                items=box(true);items.setPadding(d(12),0,d(12),d(9));when.addView(items,lp(W,H));
            }
            if(items.getChildCount()!=0)gap(items,6);
            TextView b=center(labels[k],13,560,c.accent);pad(b,2,4);b.setMinHeight(d(48));
            touch(b,sun?c.background:c.wash,22,0,()->{
                capture();keyboardOff();long t=System.currentTimeMillis();
                long value=SchedulePolicy.shortcut(option,t,zone);
                if(value<=t){message("That time has passed");render(true);return;}
                selected=value;render(true);
            });items.addView(b,weight());
        }
    }
    void swipe(View line,Plan p){
        int slop=ViewConfiguration.get(this).getScaledTouchSlop();
        line.setOnTouchListener(new View.OnTouchListener(){
            float x,y;boolean tracking,dragging;
            @Override public boolean onTouch(View v,MotionEvent e){
                float dx=e.getRawX()-x,dy=e.getRawY()-y;
                switch(e.getActionMasked()){
                    case MotionEvent.ACTION_DOWN:
                        x=e.getRawX();y=e.getRawY();tracking=true;dragging=false;return false;
                    case MotionEvent.ACTION_MOVE:
                        if(!tracking)return false;
                        if(!dragging&&Math.abs(dy)>slop&&Math.abs(dy)>Math.abs(dx)){tracking=false;return false;}
                        if(!dragging&&Math.abs(dx)>slop&&Math.abs(dx)>Math.abs(dy)*1.6f){
                            dragging=true;v.setPressed(false);v.getParent().requestDisallowInterceptTouchEvent(true);
                        }
                        if(dragging)v.setTranslationX(Math.max(-d(54),Math.min(d(54),dx*.5f)));
                        return dragging;
                    case MotionEvent.ACTION_CANCEL:
                    case MotionEvent.ACTION_UP:
                        if(!dragging)return false;
                        v.getParent().requestDisallowInterceptTouchEvent(false);
                        v.animate().translationX(0).setDuration(160).setInterpolator(Motion.EASE).start();
                        tracking=dragging=false;v.setPressed(false);
                        if(e.getActionMasked()==MotionEvent.ACTION_UP&&Math.abs(dx)>d(76)&&Math.abs(dx)>Math.abs(dy)){
                            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                            if(dx<0)options(p);
                            else if(!p.enabled&&p.auto)confirm("Resume automatic calls?",p.name()+" · "+p.repeats(),"Resume",()->pause(p));
                            else pause(p);
                        }
                        return true;
                    default:return dragging;
                }
            }
        });
    }
    void endPause(Plan p){
        long next=p.next(System.currentTimeMillis(),p.zone());
        if(next<=0||next>=p.due){message("Already at the next scheduled time.");return;}
        Plan changed=Store.decode(Store.encode(p));changed.due=next;changed.resumeDay=0;
        String when=Plan.local(next,p.zone()).format(DateTimeFormatter.ofPattern("MMM d"))+" · "+inZone(next,p.zone());
        confirm("End pause early?",p.name()+"\n"+when+" · "+p.zone().getId(),"Resume",()->{
            if(canSave(changed))commitPlan(changed,p);
        });
    }
    void pauseUntil(Plan p){
        LocalDate first=Plan.local(p.due,p.zone()).toLocalDate().plusDays(1);
        DatePickerDialog picker=new DatePickerDialog(this,dialogStyle(),(v,y,m,d)->resumeOn(p,LocalDate.of(y,m+1,d)),
            first.getYear(),first.getMonthValue()-1,first.getDayOfMonth());
        picker.getDatePicker().setMinDate(first.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());
        picker.show();
    }
    void resumeOn(Plan p,LocalDate from){
        long due=SchedulePolicy.resumeAt(p,from);
        if(due<=System.currentTimeMillis()){message("No scheduled time on or after that date.");return;}
        Plan changed=Store.decode(Store.encode(p));
        changed.due=due;changed.resumeDay=from.toEpochDay();changed.session=changed.movedFrom=changed.dialedAt=0;
        changed.deferrals=0;if(p.unit==Plan.WAKE)changed.used=0;
        String when=Plan.local(due,p.zone()).format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))+" · "+inZone(due,p.zone());
        confirm("Pause until "+from+"?",p.name()+"\nNext "+(p.auto?"call":"reminder")+" on "+when+"\n"+p.zone().getId()+
            "\nSkipped times won’t count toward the limit.","Pause",()->{
                if(canSave(changed))commitPlan(changed,p);
            });
    }
    String undoOriginal,undoExpected,undoLabel;
    long undoDeadline;
    void remember(String before,Plan after,String label){
        undoOriginal=before;undoExpected=Store.encodeOrEmpty(after);undoLabel=label;
        long deadline=undoDeadline=SystemClock.elapsedRealtime()+8000;
        handler.postDelayed(()->{
            if(undoDeadline==deadline&&undoOriginal!=null){
                undoOriginal=null;if(resumed&&page==0&&!searching)render(true);
            }
        },8050);
    }
    void showUndo(){
        if(undoOriginal==null||SystemClock.elapsedRealtime()>=undoDeadline)return;
        LinearLayout bar=card(body);LinearLayout line=box(true);pad(line,14,3);
        line.addView(text(undoLabel,15,560,c.ink),weight());
        TextView undo=center("Undo",15,620,c.accent);pad(undo,12,0);undo.setMinHeight(d(48));
        touch(undo,0,16,0,this::undoChange);line.addView(undo);bar.addView(line);space(body,10);
    }
    void undoChange(){
        if(undoOriginal==null||SystemClock.elapsedRealtime()>=undoDeadline){render(true);return;}
        Plan before=Store.decode(undoOriginal);undoOriginal=null;
        Plan current=store.get(before.id);
        if(!undoExpected.equals(Store.encodeOrEmpty(current))){message("Schedule changed.");render(true);return;}
        if(before.enabled&&(before.due<=System.currentTimeMillis()||!engine.exact()||!engine.notifications()
            ||before.auto&&(!engine.phone()||before.stopConnected&&!engine.logAccess()))){
            before.enabled=false;message("Restored paused. Review time and permissions.");
        }
        engine.cancel(before.id);
        if(!store.save(before)||before.enabled&&!engine.arm(before)){
            before.enabled=false;store.save(before);message("Restored paused. Check alarms.");
        }else if(before.retrying())engine.retryNotice(before);
        render(true);
    }
    void checkOverlap(Plan p,Runnable commit){
        SchedulePolicy.Overlap clash=SchedulePolicy.overlap(p,store.list());
        if(clash==null){commit.run();return;}
        confirm("Calls overlap",clash.other.name()+" has a call within 5 minutes. Its start is "+
            Plan.local(clash.when,p.zone()).format(DateTimeFormatter.ofPattern("MMM d, yyyy"))+" at "+inZone(clash.when,p.zone())+
            " ("+p.zone().getId()+").\nOne call may be delayed or skipped.","Keep both",commit);
    }
    LocalDate focusDay;
    int calendarMode,dayOffset;
    long dayStart(LocalDate date){return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();}
    void planner(){
        LocalDate today=LocalDate.now();
        if(focusDay==null)focusDay=today;
        body.addView(segments(new String[]{"Month","Week","Upcoming"},calendarMode,k->{calendarMode=k;dayOffset=0;render(false);}));
        space(body,14);
        LocalDate from=calendarMode==0?focusDay.withDayOfMonth(1):calendarMode==1?focusDay.minusDays(focusDay.getDayOfWeek().getValue()-1):today;
        LocalDate end=calendarMode==0?from.plusMonths(1):from.plusDays(calendarMode==1?7:31);
        TreeMap<Long,List<Plan>> events=new TreeMap<>();
        Set<LocalDate> days=new HashSet<>();
        for(Plan p:store.list())if(p.enabled&&!p.number.isEmpty()){
            int[] shown={0};
            SchedulePolicy.visit(p,dayStart(from),dayStart(end),t->{
                LocalDate date=Plan.local(t,ZoneId.systemDefault()).toLocalDate();days.add(date);
                if(calendarMode==2||date.equals(focusDay)){
                    if(shown[0]++<dayOffset+26)events.computeIfAbsent(t,x->new ArrayList<>()).add(p);
                    if(calendarMode==2&&shown[0]>=dayOffset+26)return true;
                }
                return false;
            });
        }
        if(calendarMode!=2){
            LinearLayout calendar=card(body);pad(calendar,7,9);LinearLayout header=box(true);
            header.addView(tool(BACK,"Previous period",()->shiftPeriod(-1)));
            TextView month=center(focusDay.format(DateTimeFormatter.ofPattern("MMMM yyyy")),19,630,c.ink);
            header.addView(month,weight());header.addView(tool(CHEVRON,"Next period",()->shiftPeriod(1)));calendar.addView(header);
            LinearLayout labels=box(true);calendar.addView(labels);
            for(String s:new String[]{"M","T","W","T","F","S","S"})labels.addView(center(s,12,550,c.muted),weight());
            space(calendar,7);
            int leading=from.getDayOfWeek().getValue()-1;
            LinearLayout week=null;
            for(int n=0;n<(calendarMode==1?7:((leading+from.lengthOfMonth()+6)/7)*7);n++){
                if(n%7==0){week=box(true);calendar.addView(week);}
                LocalDate date=from.plusDays(n-leading);
                if(date.isBefore(from)||!date.isBefore(end)){week.addView(new Space(this),weight());continue;}
                boolean selected=date.equals(focusDay),has=days.contains(date);
                LinearLayout cell=box(false);cell.setGravity(Gravity.CENTER);cell.setMinimumHeight(d(46));
                int ink=selected?c.onAccent:today.equals(date)?c.accent:c.ink;
                cell.addView(center(""+date.getDayOfMonth(),15,selected?680:510,ink));space(cell,3);
                View dot=new View(this);dot.setBackground(shape(has?(selected?ink:c.accent):0,4,0));cell.addView(dot,lp(d(5),d(5)));
                cell.setContentDescription(date+(has?", scheduled":""));cell.setSelected(selected);
                touch(cell,selected?c.accent:today.equals(date)?c.wash:0,17,0,()->{focusDay=date;dayOffset=0;render(true);});week.addView(cell,weight());
            }
            space(body,12);LinearLayout actions=box(true);body.addView(actions);
            actions.addView(button("Today",null,false,()->{focusDay=today;dayOffset=0;render(false);}),weight());gap(actions,9);
            if(!focusDay.isBefore(today))actions.addView(button("Schedule",PLUS,true,()->{
                Plan q=new Plan();q.anchor=focusDay.equals(today)?nextTime():Plan.millis(focusDay.atTime(9,0),ZoneId.systemDefault());edit(q);
            }),weight());
        }else{
            LinearLayout tools=card(body);
            row(tools,PHONE,"Missed calls","Choose a callback",CHEVRON,this::missed);
            rule(tools);row(tools,ACTIVITY,"Statistics","Last 30 days",CHEVRON,this::stats);
        }
        LocalDate last=null;LinearLayout entries=null;int count=0;
        for(Map.Entry<Long,List<Plan>> entry:events.entrySet()){
            long time=entry.getKey();LocalDate date=Plan.local(time,ZoneId.systemDefault()).toLocalDate();
            for(Plan p:entry.getValue()){
                if(count++<dayOffset||count>dayOffset+25)continue;
                if(!date.equals(last)){
                    heading(day(time));last=date;entries=card(body);
                }else rule(entries);
                row(entries,p.auto?PHONE:BELL,p.name(),time(time)+"  ·  "+(p.auto?(engine.quiet(time)?"Quiet hours":"Auto call"):"Reminder"),CHEVRON,()->options(p));
            }
        }
        if(dayOffset>0&&dayOffset>=count){dayOffset=0;handler.post(()->{if(page==7)render(false);});return;}
        if(count==0){space(body,22);body.addView(center(calendarMode==2?"No calls in the next 31 days":"Nothing planned for "+focusDay.format(DateTimeFormatter.ofPattern("MMM d")),16,500,c.muted));}
        if(count>25){space(body,9);LinearLayout turn=box(true);body.addView(turn);
            if(dayOffset>0)turn.addView(button("Previous",null,false,()->{dayOffset-=25;render(false);}),weight());
            if(count>dayOffset+25)turn.addView(button("Next",null,false,()->{dayOffset+=25;render(false);}),weight());}
        space(body,16);
    }
    void shiftPeriod(int n){focusDay=calendarMode==0?focusDay.plusMonths(n):focusDay.plusWeeks(n);dayOffset=0;render(false);}
    void stats(){
        LinearLayout l=panel("Statistics");JSONArray log=store.history();
        int[] counts=new int[4];int total=0;long from=dayStart(LocalDate.now().minusDays(29));
        for(int i=0;i<log.length();i++){
            JSONObject e=log.optJSONObject(i);if(e==null||e.optLong("at")<from)continue;
            String status=e.optString("status");Plan p=Store.decode(e.optString("plan"));total++;
            if(status.startsWith("Dial requested"))counts[0]++;
            if(status.startsWith("Reminder sent"))counts[1]++;
            if(p!=null&&p.unit==Plan.WAKE&&p.used>0&&(status.startsWith("Dial requested")||status.startsWith("Reminder sent")))counts[2]++;
            if(e.optBoolean("error"))counts[3]++;
        }
        description(l,"Last 30 days  ·  "+total+" saved events");
        String[] labels={"Dial requests","Reminders sent","Retry attempts","Errors"};
        for(int i=0;i<4;i++){
            LinearLayout line=box(true);pad(line,12,10);
            line.addView(text(labels[i],16,520,c.ink),weight());line.addView(text(""+counts[i],19,650,c.accent));l.addView(line);
            LinearLayout bar=box(true);bar.setBackground(shape(c.raised,5,0));bar.setWeightSum(Math.max(1,total));
            View fill=new View(this);fill.setBackground(shape(c.accent,5,0));bar.addView(fill,new LinearLayout.LayoutParams(0,d(6),counts[i]));l.addView(bar);
        }
        space(l,12);description(l,"Based on up to 250 history entries. Retries also count toward calls or reminders. Dial requests don’t confirm an answer.");show();
    }
    void missed(){
        if(!engine.logAccess()){
            confirm("Missed calls","Allow Call Log to pick a recent missed call. Only the number you save becomes a schedule.","Allow",()->requestPermissions(new String[]{Manifest.permission.READ_CALL_LOG},17));return;
        }
        LinearLayout l=panel("Missed calls");description(l,"Last 7 days · Tap a number to plan a callback.");show();
        Dialog active=sheet;
        new Thread(()->{
            LinkedHashMap<String,Long> numbers=new LinkedHashMap<>();
            long since=System.currentTimeMillis()-604800000L;
            try(Cursor cursor=getContentResolver().query(CallLog.Calls.CONTENT_URI,new String[]{"number","date"},
                "type=? AND date>=?",new String[]{""+CallLog.Calls.MISSED_TYPE,""+since},"date DESC")){
                if(cursor==null)throw new IllegalStateException();
                while(numbers.size()<20&&cursor.moveToNext()){
                    String raw=cursor.getString(0);if(raw==null)continue;
                    String number=Plan.normalize(raw);if(!number.isEmpty())numbers.putIfAbsent(number,cursor.getLong(1));
                }
                runOnUiThread(()->{if(active!=null&&active==sheet&&active.isShowing()&&resumed)callbacks(l,numbers);});
            }catch(Exception e){runOnUiThread(()->{if(active==sheet)description(l,"Call log unavailable. Check Android permissions.");});}
        }).start();
    }
    void callbacks(LinearLayout l,Map<String,Long> numbers){
        if(numbers.isEmpty())description(l,"No recent missed calls.");
        for(Map.Entry<String,Long> e:numbers.entrySet()){
            Plan p=new Plan();p.number=e.getKey();p.title=prefs.getString("favorite."+p.number,"");
            long t=e.getValue();row(l,PHONE,p.name(),day(t)+" · "+time(t),CHEVRON,()->{close();Plan q=forNumber(p);q.auto=false;edit(q);});
        }
    }
    Plan forNumber(Plan p){
        Plan q=new Plan();q.number=p.number;q.title=p.title;
        Plan saved=Store.decode(prefs.getString("rule."+p.number,null));
        if(saved!=null){
            q.account=saved.account;q.sim=saved.sim;q.speaker=saved.speaker;q.auto=saved.auto;
            if(saved.unit==Plan.WAKE){q.unit=Plan.WAKE;q.interval=saved.interval;q.limit=saved.limit;q.gradual=saved.gradual;q.stopConnected=saved.stopConnected;}
        }
        return q;
    }
    void contactRule(Plan p){
        Plan rule=new Plan();rule.account=p.account;rule.sim=p.sim;rule.auto=p.auto;rule.speaker=p.speaker;
        if(p.unit==Plan.WAKE){rule.unit=p.unit;rule.interval=p.interval;rule.limit=p.limit;rule.gradual=p.gradual;rule.stopConnected=p.stopConnected;}
        String key="rule."+p.number;
        confirm("Use these defaults?",p.name()+"\n"+(p.sim.isEmpty()?"Phone default":p.sim)+" · "+(p.auto?"Auto call":"Reminder")+" · "+rule.repeats()+
            "\nApplies to new drafts from this profile or favorite. Review each before saving.","Save",()->{prefs.edit().putString(key,Store.encode(rule)).apply();message("Defaults saved");});
    }
    static final String VERSION="1.7.0";
    boolean unlocked,authenticating,enableAfterAuth,protectExport;
    Runnable pending;
    boolean locked(){return prefs.getBoolean("locked",false)&&!unlocked;}
    void authenticated(){
        authenticating=false;
        if(enableAfterAuth){
            enableAfterAuth=false;
            prefs.edit().putBoolean("locked",true).apply();
            engine.nm.cancelAll();ScheduleWidget.refresh(this);
        }
        unlocked=true;privacy();if(resumed)openAfterUnlock();
    }
    void openAfterUnlock(){
        render(true);
        if(pending!=null){Runnable job=pending;pending=null;job.run();}
        if("newReminder".equals(getIntent().getAction())&&page!=1&&page!=4){
            getIntent().setAction(null);Plan p=new Plan();p.auto=false;edit(p);
        }
    }
    void authenticate(boolean enabling){
        if(authenticating)return;
        KeyguardManager km=getSystemService(KeyguardManager.class);
        if(!km.isDeviceSecure()){message("Set up a device screen lock first.");return;}
        authenticating=true;enableAfterAuth=enabling;
        if(Build.VERSION.SDK_INT>=29){
            android.hardware.biometrics.BiometricPrompt.Builder b=new android.hardware.biometrics.BiometricPrompt.Builder(this)
                .setTitle(enabling?"Enable app lock":"Unlock Call Scheduler");
            if(Build.VERSION.SDK_INT>=30)b.setAllowedAuthenticators(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG|
                android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            else b.setDeviceCredentialAllowed(true);
            try{
                b.build().authenticate(new CancellationSignal(),getMainExecutor(),new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback(){
                    public void onAuthenticationSucceeded(android.hardware.biometrics.BiometricPrompt.AuthenticationResult result){if(!isDestroyed())authenticated();}
                    public void onAuthenticationError(int code,CharSequence msg){authenticating=false;enableAfterAuth=false;message(msg.toString());}
                });return;
            }catch(RuntimeException ignored){}
        }
        Intent confirm=km.createConfirmDeviceCredentialIntent("Call Scheduler","Verify your screen lock");
        if(confirm!=null)startActivityForResult(confirm,91);else{authenticating=false;enableAfterAuth=false;}
    }
    void lockScreen(){
        close();stage=null;LinearLayout screen=box(false);screen.setGravity(Gravity.CENTER);pad(screen,32,32);
        screen.setBackgroundColor(0xff13141c);TextView title=new TextView(this);title.setText("Call Scheduler");title.setTextSize(25);title.setTextColor(Color.WHITE);
        screen.addView(title);space(screen,22);Button unlock=new Button(this);unlock.setText("Unlock");unlock.setOnClickListener(v->authenticate(false));screen.addView(unlock);setContentView(screen);
    }
    @Override public void onStop(){
        if(prefs.getBoolean("locked",false)){unlocked=false;close();if(stage!=null)stage.setVisibility(View.INVISIBLE);stage=null;}
        super.onStop();
    }
    @Override protected void onNewIntent(Intent i){
        super.onNewIntent(i);setIntent(i);
        if(resumed&&!locked())openAfterUnlock();
    }
    void quietPanel(){
        LinearLayout l=panel("Quiet hours");boolean on=prefs.getBoolean("quiet",false);
        description(l,"Uses the phone clock. Scheduled automatic calls are skipped. A retry session stops for the day. Reminders and manual calls still work.");
        toggle(l,"Quiet hours",null,on,()->{prefs.edit().putBoolean("quiet",!on).apply();render(true);quietPanel();});
        for(String key:new String[]{"from","to"}){
            boolean start=key.equals("from");int t=prefs.getInt(key,start?1320:420);
            row(l,CLOCK,start?"Start":"End",LocalTime.of(t/60,t%60).toString(),CHEVRON,()->{
                new TimePickerDialog(this,dialogStyle(),(view,h,m)->{
                    if(h*60+m==prefs.getInt(start?"to":"from",start?420:1320)){message("Choose different start and end times");return;}
                    prefs.edit().putInt(key,h*60+m).apply();quietPanel();
                },t/60,t%60,true).show();
            });
        }
        show();
    }
    void updates(){
        LinearLayout l=panel("Check for updates");
        description(l,"Installed · "+VERSION+"\nCheck GitHub for the latest stable version. This connects to GitHub without sending your schedules.");
        l.addView(button("Check GitHub",REFRESH,true,()->{
            close();message("Checking GitHub…");
            new Thread(()->{
                String tag="";
                try{
                    java.net.HttpURLConnection conn=(java.net.HttpURLConnection)new java.net.URL(REPO+"/releases/latest").openConnection();
                    conn.setInstanceFollowRedirects(false);conn.setConnectTimeout(8000);conn.setReadTimeout(8000);conn.setRequestMethod("HEAD");
                    try{
                        conn.getResponseCode();String location=conn.getHeaderField("Location");
                        String prefix=REPO+"/releases/tag/";
                        if(location!=null&&location.startsWith(prefix))tag=location.substring(prefix.length());
                    }finally{conn.disconnect();}
                }catch(Exception ignored){}
                String version=tag;
                runOnUiThread(()->{
                    if(!resumed||locked()||isDestroyed())return;
                    if(!version.matches("v[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}")){confirm("Check unavailable","Try again or open GitHub directly.","Releases",()->browse(REPO+"/releases/latest"));return;}
                    if(!SchedulePolicy.newer(version,VERSION)){message("Up to date · "+VERSION);return;}
                    confirm(version+" available","Download Call-Scheduler.apk from the release, then open it to update in place. Keep the existing installation.","View release",()->browse(REPO+"/releases/tag/"+version));
                });
            }).start();
        }),lp(W,H));show();
    }
    void password(boolean exporting,Consumer<char[]> result){
        LinearLayout l=panel(exporting?"Protect backup":"Unlock backup");
        description(l,exporting?"Use at least 10 characters. A lost password cannot be recovered.":"Enter the password used to create this file.");
        int type=InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD;
        EditText a=input("Password","",type,256),b=input("Repeat password","",type,256);
        for(EditText e:new EditText[]{a,b}){e.setSaveEnabled(false);e.setBackground(shape(c.raised,16,0));}
        l.addView(a);space(l,9);if(exporting)l.addView(b);space(l,14);
        l.addView(button(exporting?"Encrypt and save":"Unlock",null,true,()->{
            if(a.length()<(exporting?10:1)){a.setError("Check password length");return;}
            if(exporting&&!TextUtils.equals(a.getText(),b.getText())){b.setError("Passwords don’t match");return;}
            char[] pass=new char[a.length()];a.getText().getChars(0,a.length(),pass,0);
            a.setText("");b.setText("");close();result.accept(pass);
        }),lp(W,H));show();sheet.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
    }
    void settings(){
        space(body,8);
        LinearLayout look=card(body);
        row(look,PALETTE,"Appearance",(sun?"Dial":"Classic")+" · "+theme.label,CHEVRON,()->go(3));
        rule(look);row(look,NOTE,"Quick guide",null,CHEVRON,()->go(5));
        heading("Daily tools");
        LinearLayout tools=card(body);
        row(tools,ACTIVITY,"Readiness check","Alarms, SIM and alerts",CHEVRON,this::readiness);
        rule(tools);row(tools,MOON,"Quiet hours",prefs.getBoolean("quiet",false)?"On":"Off",CHEVRON,this::quietPanel);
        rule(tools);row(tools,PHONE,"Missed calls",null,CHEVRON,this::missed);
        rule(tools);row(tools,ACTIVITY,"Statistics",null,CHEVRON,this::stats);
        rule(tools);row(tools,STAR,"Favorites",null,CHEVRON,this::managePeople);
        rule(tools);row(tools,PRESET,"Templates",null,CHEVRON,this::templates);
        rule(tools);row(tools,APPS,"Home screen widget",null,PLUS,this::widget);
        rule(tools);row(tools,RESTORE,"Backup and restore",null,CHEVRON,this::backups);
        rule(tools);row(tools,SYSTEM,"App lock",prefs.getBoolean("locked",false)?"On · Hide notification details":"Biometrics or screen lock",CHEVRON,()->{
            if(prefs.getBoolean("locked",false))confirm("Turn off app lock?","Anyone with access to your unlocked phone can open Call Scheduler.","Turn off",()->{prefs.edit().remove("locked").apply();privacy();render(true);ScheduleWidget.refresh(this);});
            else authenticate(true);
        });
        if(!prefs.getBoolean("locked",false))toggle(tools,"Privacy mode","Hide details in alerts, widgets and Recents. Clears current alerts and blocks screenshots.",engine.privateMode(),this::privacyChanged);
        heading("Access");
        LinearLayout access=card(body);
        if(engine.voice()){
            row(access,PHONE,"Phone",engine.phone()?null:"For automatic calls",engine.phone()?CHECK:CHEVRON,this::phonePermission);
            rule(access);
        }
        if(Build.VERSION.SDK_INT>=31){
            row(access,CLOCK,"Alarms & reminders",engine.exact()?null:"Allow exact scheduling",engine.exact()?CHECK:CHEVRON,this::exactPermission);
            rule(access);
        }
        row(access,BELL,"Notifications",engine.notifications()?null:"Enable reminders",engine.notifications()?CHECK:CHEVRON,this::notificationPermission);
        if(engine.voice()){
            rule(access);row(access,RESTORE,"Call Log",engine.logAccess()?null:"Optional · stop on connection",engine.logAccess()?CHECK:CHEVRON,()->{if(engine.logAccess())appInfo();else requestPermissions(new String[]{Manifest.permission.READ_CALL_LOG},8);});
        }
        rule(access);row(access,BATTERY,"Battery & background",null,OPEN,this::appInfo);
        heading("Tools");
        LinearLayout l=card(body);
        row(l,ACTIVITY,"Test alarms","No calls will be placed",CHEVRON,()->{
            LinearLayout s=panel("Test alarms");
            row(s,BELL,"One reminder","In 15 seconds",CHEVRON,()->{close();test(false);});
            rule(s);row(s,REFRESH,"Test repeat","Two reminders, one minute apart",CHEVRON,()->{close();test(true);});
            show();
        });
        rule(l);row(l,INFO,"About & GitHub","Call Scheduler · 1.7.0",CHEVRON,()->go(6));
    }
    void identity(){
        LinearLayout banner=box(true);banner.setBackground(shape(c.wash,26,0));pad(banner,17,19);
        ImageView mark=new ImageView(this);mark.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
        banner.addView(mark,lp(d(68),d(68)));gap(banner,12);LinearLayout copy=box(false);
        copy.addView(text("Call Scheduler",21,650,c.ink));space(copy,5);
        copy.addView(text("Version 1.7.0",14,510,c.muted));banner.addView(copy,weight());body.addView(banner);
    }
    void about(){
        space(body,10);identity();heading("Project");
        LinearLayout project=card(body);
        row(project,PERSON,"w-rakeeb","Owner & developer",OPEN,()->browse("https://github.com/w-rakeeb"));
        rule(project);row(project,GITHUB,"GitHub","View source and releases",OPEN,()->browse(REPO));
        rule(project);row(project,RESTORE,"Check for updates",null,CHEVRON,this::updates);
        rule(project);row(project,ACTIVITY,"Report an issue",null,OPEN,()->browse(REPO+"/issues/new"));
        heading("Privacy");
        LinearLayout privacy=card(body);pad(privacy,16,16);
        privacy.addView(text("Stored on your device",16,600,c.ink));space(privacy,7);
        privacy.addView(text("Schedules, favorites, photos and the last 250 events stay here. No ads, tracking or account. Links open in your browser.",14,430,c.muted));
        space(body,13);
        row(card(body),NOTE,"Licenses & credits",null,OPEN,()->browse(REPO+"/blob/main/NOTICE.md"));
    }
    void help(LinearLayout l,Glyph.Mark m,String title,String explanation){
        if(l.getChildCount()>0)rule(l);
        LinearLayout r=row(l,m,title,null,CHEVRON,null);
        TextView detail=text(explanation,15,420,c.muted);detail.setLineSpacing(d(3),1.05f);
        detail.setPadding(d(16),0,d(16),d(17));detail.setVisibility(View.GONE);l.addView(detail);
        View arrow=r.getChildAt(r.getChildCount()-1);
        touch(r,0,18,0,()->{
            boolean expand=detail.getVisibility()!=View.VISIBLE;
            arrow.animate().rotation(expand?90:0).setDuration(190).setInterpolator(Motion.EASE).start();
            reveal(detail,expand);r.setSelected(expand);
            if(expand)detail.post(()->detail.requestRectangleOnScreen(new Rect(0,0,detail.getWidth(),detail.getHeight()),false));
        });
    }
    void guide(){
        space(body,9);
        LinearLayout sample=box(false);sample.setBackground(shape(c.wash,24,0));pad(sample,17,17);
        sample.addView(text("Call the studio",19,630,c.ink));space(sample,8);
        sample.addView(text("Thursday   ·   2:30 PM",14,620,c.accent));space(sample,7);
        sample.addView(text("Reminder   ·   Confirm the booking",13,480,c.muted));body.addView(sample);
        heading("Scheduling");LinearLayout basics=card(body);
        help(basics,PHONE,"Schedule a call","Open Keypad or tap +, pick a contact or type a number, then choose a future date and time. Select a SIM for unattended calls. Auto call asks Android to dial. Reminders wait for you to act.");
        help(basics,BOLT,"Run now","Tap Run now in the editor, a schedule’s menu or a History entry. Reminders appear immediately. For a call, check the number and SIM, then tap Call now. A single run leaves your schedule alone. Count as first try replaces the upcoming attempt.");
        help(basics,REFRESH,"Repeat and limits","Open Repeat. Choose a frequency and use − or + to change it. Tap a number to type. The first call counts toward the limit. Apply repeat returns to your draft. Back discards changes on this page.");
        help(basics,REFRESH,"Retries","Choose Repeat → Retries for a callback or wake-up routine. Pick one date or selected weekdays. Fixed uses the same gap each time. Growing uses 2, 3, 5 and then 10 minutes between attempts. Each day starts fresh.");
        help(basics,STOP,"Stop early","Tap Stop retries in the notification or on the schedule. Stop on connection checks Call Log before the next try. Voicemail may count. Missing records or a busy phone stop retries as a precaution.");
        help(basics,CALENDAR,"Skip dates","For recurring sessions, use Exceptions to skip specific dates. Tap an exclusion to remove it. Skip next session on the home screen skips one session. Pause suspends all sessions.");
        heading("Controls");LinearLayout extras=card(body);
        help(extras,ACTIVITY,"Live routines","Use Delay or Stop retries on the countdown. Run now within 30 minutes of a saved routine to count an early first try. Open a session in History to see each attempt.");
        help(extras,CALENDAR,"Planner","Open the calendar beside the keypad to see dates, weeks and upcoming calls. Upcoming also includes missed calls and activity totals.");
        help(extras,STAR,"Favorites","Open Contact profile from a schedule or history. Pin a favorite, add a local photo and tap the favorite to start a schedule.");
        help(extras,CALENDAR,"Quick changes","Swipe a call right to pause or resume, left for options. Pause until skips dates without using attempts. Automatic calls are checked for starts within five minutes over 31 days from the first call.");
        help(extras,PRESET,"Daily tools","Save templates or move one occurrence from the schedule menu. Settings includes a readiness check, widget, privacy and schedule backups. Restored copies stay paused until reviewed.");
        help(extras,SYSTEM,"Travel","In Advanced options choose Follow phone or keep a specific time zone. Changing the zone keeps the editor’s clock time. Review the local time before saving.");
        help(extras,SLIDERS,"Advanced options","Choose busy-call handling, a numeric extension, speakerphone or a timer. The timer alerts from dialing. End calls yourself. Reminder sound and vibration also depend on Android settings.");
        help(extras,CLOCK,"Missed a reminder?","Check notifications and exact alarms in Settings. Review background restrictions and try Test alarms. Open the app again after a force stop. Calls over 90 seconds late are skipped.");
        help(extras,RESTORE,"History and privacy","Dial requested means the phone received the request. It does not confirm an answer. Clear history leaves schedules intact. Optional Call Log access supports missed calls and connection checks.");
        space(body,14);row(card(body),GITHUB,"Full guide on GitHub",null,OPEN,()->browse(REPO+"/blob/main/GUIDE.md"));
    }
    String timerLabel(int s){return s==0?"Off":(s>=60?s/60+" min ":"")+(s%60==0?"":s%60+" sec");}
    void timerPicker(LinearLayout more){
        LinearLayout l=panel("Call timer");
        int[] val={draft.timer/60,draft.timer%60};
        TextView caption=center(timerLabel(draft.timer),27,640,c.accent);pad(caption,5,11);l.addView(caption);
        Runnable refresh=()->Motion.update(caption,timerLabel(val[0]*60+val[1]));
        stepper(l,"Minutes",val[0],0,1440,k->{val[0]=k;refresh.run();});
        rule(l);stepper(l,"Seconds",val[1],0,59,k->{val[1]=k;refresh.run();});
        description(l,"Alerts from dialing. End the call manually.");
        LinearLayout r=box(true);
        r.addView(button("Turn off",null,false,()->{draft.timer=0;close();advancePanel(more);}),weight());gap(r,9);
        r.addView(button("Apply",null,true,()->{
            if(!validEntries(l))return;
            int total=val[0]*60+val[1];if(total>86400){message("Choose up to 24 hours.");return;}
            draft.timer=total;close();advancePanel(more);
        }),weight());l.addView(r);show();
    }
    boolean validEntries(View view){
        if(view.getVisibility()!=View.VISIBLE)return true;
        if(view instanceof EditText){
            EditText t=(EditText)view;
            if(t.length()==0||t.getError()!=null){t.requestFocus();if(t.length()==0)t.setError("Enter a number");return false;}
        }else if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++)if(!validEntries(group.getChildAt(i)))return false;
        }
        return true;
    }
    void exclusions(LinearLayout holder){
        holder.removeAllViews();
        if(pattern.days==0){holder.setVisibility(View.GONE);return;}
        holder.setVisibility(View.VISIBLE);space(holder,12);LinearLayout list=card(holder);
        row(list,CALENDAR,"Exceptions",pattern.skipped.isEmpty()?"Skip selected dates":null,PLUS,()->{
            LocalDate day=date(selected);if(day.isBefore(LocalDate.now(zone)))day=LocalDate.now(zone);
            DatePickerDialog picker=new DatePickerDialog(this,dialogStyle(),(v,y,m,d)->{
                pattern.skipped.add(LocalDate.of(y,m+1,d).toEpochDay());exclusions(holder);preview();
            },day.getYear(),day.getMonthValue()-1,day.getDayOfMonth());
            picker.getDatePicker().setMinDate(day.atStartOfDay(zone).toInstant().toEpochMilli());picker.show();
        });
        for(long epoch:pattern.skipped){
            rule(list);row(list,null,LocalDate.ofEpochDay(epoch).format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")),null,CLOSE,()->{
                pattern.skipped.remove(epoch);exclusions(holder);preview();
            });
        }
    }
    void test(boolean repeat){
        if(!engine.notifications()){notificationPermission();return;}if(!engine.exact()){exactPermission();return;}
        Plan p=new Plan();p.id=store.newId();p.title="Test reminder";p.auto=false;p.due=p.anchor=System.currentTimeMillis()+15000;
        if(repeat){p.unit=Plan.WAKE;p.limit=2;p.title="Retry test";}
        p.note="Your alarm is working. No call was placed.";
        if(store.save(p)&&engine.arm(p)){message("Test set for 15 seconds from now.");tab=0;home();}
        else{store.remove(p.id);message("Couldn’t schedule the test.");}
    }
    void phonePermission(){
        if(engine.phone()||prefs.getBoolean("askedPhone",false)&&!shouldShowRequestPermissionRationale(Manifest.permission.CALL_PHONE)&&!shouldShowRequestPermissionRationale(Manifest.permission.READ_PHONE_STATE))appInfo();
        else{prefs.edit().putBoolean("askedPhone",true).apply();requestPermissions(new String[]{Manifest.permission.CALL_PHONE,Manifest.permission.READ_PHONE_STATE},2);}
    }
    void notificationPermission(){
        if(Build.VERSION.SDK_INT>=33&&!engine.notifications()&&!prefs.getBoolean("askedNotify",false)){
            prefs.edit().putBoolean("askedNotify",true).apply();requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},3);
        }else open(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()));
    }
    Uri appUri(){return Uri.parse("package:"+getPackageName());}
    void exactPermission(){if(Build.VERSION.SDK_INT>=31)open(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,appUri()));}
    void appInfo(){startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,appUri()));}
    void open(Intent i){try{startActivity(i);}catch(RuntimeException e){appInfo();}}
    @Override public void onRequestPermissionsResult(int a,String[] permissions,int[] result){super.onRequestPermissionsResult(a,permissions,result);if(a==17&&engine.logAccess()&&!locked())handler.post(this::missed);if(a==8&&pattern!=null)pattern.stopConnected=engine.logAccess();render(true);}
    void appearance(){
        heading("App design");
        body.addView(segments(new String[]{"Classic","Dial"},sun?1:0,k->{prefs.edit().putBoolean("sun",k==1).apply();render(true);}));

        heading("Mode");body.addView(segments(new String[]{"System","Light","Dark"},prefs.getInt("mode",2),k->{prefs.edit().putInt("mode",k).apply();render(true);}));
        heading(sun?"Color palette":"Color and type");
        for(Palette p:Palette.values()){
            Palette.Colors pc=dark?p.dark:p.light;
            LinearLayout r=box(true);pad(r,14,13);
            boolean signature=p==Palette.DAYBREAK, selected=p==theme;
            View sample;
            if(signature){
                ImageView mark=new ImageView(this);mark.setImageResource(R.drawable.art);
                mark.setImageTintList(ColorStateList.valueOf(pc.onAccent));sample=mark;
            }else{
                TextView letters=center("Aa",24,620,pc.onAccent);
                if(!sun)letters.setTypeface(font(p,580,true));sample=letters;
            }
            sample.setBackground(shape(pc.accent,14,0));
            r.addView(sample,lp(d(48),d(48)));gap(r,14);LinearLayout desc=box(false);
            TextView title=text(p.label,18,620,pc.ink);
            if(!sun)title.setTypeface(font(p,620,true));desc.addView(title);space(desc,3);
            String detail=signature?"Signature theme":p.description;
            desc.addView(text(detail,13,460,signature?pc.accent:pc.muted));r.addView(desc,weight());
            if(selected)r.addView(icon(CHECK,pc.accent,22));
            r.setSelected(selected);r.setContentDescription(p.label+", "+detail);
            touch(r,signature?pc.wash:pc.surface,18,selected?pc.accent:pc.border,()->{
                if(selected)return;
                prefs.edit().putString(sun?"sunTheme":"theme",p.name()).apply();render(true);
            });
            body.addView(r,lp(W,H));space(body,10);
        }
    }
    void close(){if(sheet!=null)sheet.dismiss();sheet=null;}
    LinearLayout panel(String title){
        capture();keyboardOff();close();sheet=new Dialog(this,dialogStyle());if(engine.privateMode())sheet.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);sheet.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout l=box(false);pad(l,18,18);l.setBackground(shape(c.surface,23,c.border));
        LinearLayout top=box(true);TextView h=text(title,21,620,c.ink);h.setMaxLines(2);h.setEllipsize(TextUtils.TruncateAt.END);top.addView(h,weight());
        top.addView(tool(CLOSE,"Close",this::close));l.addView(top);space(l,8);
        ScrollView scroll=new ScrollView(this);scroll.addView(l);sheet.setContentView(scroll);sheet.setCanceledOnTouchOutside(true);
        sheet.getWindow().setBackgroundDrawable(new ColorDrawable(0));return l;
    }
    void show(){
        if(locked())return;sheet.show();if(engine.privateMode())sheet.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);Window w=sheet.getWindow();w.setGravity(Gravity.BOTTOM);
        WindowManager.LayoutParams p=w.getAttributes();p.width=Math.min(d(520),getResources().getDisplayMetrics().widthPixels-d(22));
        p.height=H;p.y=d(12);p.dimAmount=.58f;w.setAttributes(p);
    }
    void choice(String title,String[] options,int selected,IntConsumer change){
        LinearLayout l=panel(title);
        for(int i=0;i<options.length;i++){
            int k=i;row(l,null,options[i],null,i==selected?CHECK:null,()->{close();change.accept(k);});
        }show();
    }
    void confirm(String title,String message,String yes,Runnable act){
        LinearLayout l=panel(title);description(l,message);space(l,12);
        LinearLayout r=box(true);r.addView(button("Cancel",null,false,this::close),weight());gap(r,10);
        r.addView(button(yes,null,true,()->{close();act.run();}),weight());l.addView(r);show();
    }
}
