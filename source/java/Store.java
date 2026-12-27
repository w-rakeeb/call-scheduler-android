package com.wrakeeb.callscheduler;

import android.content.*;
import org.json.*;
import java.util.*;

final class Store {
    final SharedPreferences prefs;
    Store(Context c){prefs=c.getSharedPreferences("local",Context.MODE_PRIVATE);}
    static String encodeOrEmpty(Plan p){return p==null?"":encode(p);}
    int newId(){int i=prefs.getInt("next",100);prefs.edit().putInt("next",i+1).commit();return i;}
    static String encode(Plan p){
        try{
            return new JSONObject().put("id",p.id).put("title",p.title).put("number",p.number).put("extension",p.ext)
                .put("account",p.account).put("sim",p.sim).put("note",p.note).put("auto",p.auto)
                .put("speaker",p.speaker).put("sound",p.sound).put("vibrate",p.vibrate).put("timer",p.timer)
                .put("conflict",p.conflict).put("enabled",p.enabled).put("result",p.result)
                .put("unit",p.unit).put("interval",p.interval).put("days",p.days).put("limit",p.limit)
                .put("used",p.used).put("until",p.until).put("due",p.due).put("anchor",p.anchor)
                .put("resumeDay",p.resumeDay).put("fixedZone",p.fixedZone).put("lastZone",p.lastZone).put("movedFrom",p.movedFrom).put("session",p.session)
                .put("gradual",p.gradual).put("skipped",new JSONArray(p.skipped))
                .put("dialedAt",p.dialedAt).put("stopConnected",p.stopConnected).put("deferrals",p.deferrals).toString();
        }catch(JSONException e){throw new IllegalArgumentException(e);}
    }
    static Plan decode(String s){
        if(s==null)return null;
        try{
            JSONObject o=new JSONObject(s);Plan p=new Plan();
            p.id=o.getInt("id");p.title=o.getString("title");p.number=o.getString("number");p.ext=o.getString("extension");
            p.account=o.getString("account");p.sim=o.getString("sim");p.note=o.getString("note");
            p.auto=o.getBoolean("auto");p.speaker=o.getBoolean("speaker");p.sound=o.getBoolean("sound");
            p.vibrate=o.getBoolean("vibrate");p.timer=o.getInt("timer");p.conflict=o.getInt("conflict");
            p.enabled=o.getBoolean("enabled");p.result=o.getString("result");p.unit=o.getInt("unit");
            p.interval=o.getInt("interval");p.days=o.getInt("days");p.limit=o.getInt("limit");
            p.used=o.getInt("used");p.until=o.getLong("until");p.due=o.getLong("due");p.anchor=o.getLong("anchor");
            p.resumeDay=o.optLong("resumeDay");p.fixedZone=o.optString("fixedZone");p.lastZone=o.optString("lastZone",p.lastZone);
            p.movedFrom=o.optLong("movedFrom");p.session=o.optLong("session");
            p.gradual=o.optBoolean("gradual");JSONArray dates=o.optJSONArray("skipped");
            if(dates!=null)for(int i=0;i<dates.length();i++)p.skipped.add(dates.getLong(i));
            p.dialedAt=o.optLong("dialedAt");p.stopConnected=o.optBoolean("stopConnected");
            p.deferrals=o.optInt("deferrals");return p;
        }catch(JSONException e){return null;}
    }
    Plan get(int id){return decode(prefs.getString("plan"+id,null));}
    boolean save(Plan p){return prefs.edit().putString("plan"+p.id,encode(p)).commit();}
    void remove(int id){prefs.edit().remove("plan"+id).commit();}
    List<Plan> list(){
        List<Plan> out=new ArrayList<>();
        for(Map.Entry<String,?> e:prefs.getAll().entrySet())if(e.getKey().startsWith("plan")){
            Plan p=decode((String)e.getValue());if(p!=null)out.add(p);
        }
        out.sort(Comparator.comparingLong(p->p.enabled?p.due:Long.MAX_VALUE));return out;
    }
    JSONArray history(){
        try{return new JSONArray(prefs.getString("history","[]"));}catch(JSONException e){return new JSONArray();}
    }
    void log(Plan p,String status,boolean error){
        try{
            JSONArray h=history();
            h.put(new JSONObject().put("at",System.currentTimeMillis()).put("plan",encode(p)).put("status",status).put("error",error));
            while(h.length()>250)h.remove(0);
            prefs.edit().putString("history",h.toString()).commit();
        }catch(JSONException ignored){}
    }
}
