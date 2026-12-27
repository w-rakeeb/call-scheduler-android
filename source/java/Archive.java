package com.wrakeeb.callscheduler;

import android.content.SharedPreferences;
import java.io.*;
import java.time.*;
import java.util.*;
import org.json.*;

final class Archive {
    static final int MAX=4*1024*1024;

    private static JSONObject portable(Plan p,boolean history) throws Exception{
        JSONObject obj=new JSONObject(Store.encode(p));
        obj.put("id",0).put("account","").put("sim","").put("enabled",false).put("result","")
            .put("dialedAt",0).put("deferrals",0).put("resumeDay",0);
        if(!history){
            obj.put("session",0);
            if(p.movedFrom>0)obj.put("due",p.movedFrom);
            obj.put("movedFrom",0);
            if(p.unit==Plan.WAKE){
                obj.put("used",0);
                if(p.used>0)obj.put("due",Plan.millis(Plan.local(p.due,p.zone()).toLocalDate()
                    .atTime(Plan.local(p.anchor,p.zone()).toLocalTime()),p.zone()));
            }
        }
        return obj;
    }

    static String export(List<Plan> plans) throws Exception{return export(plans,null,false,false);}

    static String export(List<Plan> plans, Store store,boolean templates,boolean history) throws Exception{
        JSONArray records=new JSONArray(),saved=new JSONArray(),events=new JSONArray();
        for(Plan p:plans)if(!p.number.isEmpty())records.put(portable(p,false));
        if(templates)for(String key:new TreeSet<>(store.prefs.getAll().keySet()))if(key.startsWith("template.")){
            Plan p=Store.decode(store.prefs.getString(key,null));
            if(p!=null)saved.put(new JSONObject().put("name",key.substring(9)).put("plan",portable(p,false)));
        }
        if(history){
            JSONArray h=store.history();
            for(int i=0;i<h.length();i++){
                JSONObject o=h.getJSONObject(i);
                Plan p=Store.decode(o.getString("plan"));
                if(p!=null&&!p.number.isEmpty())events.put(event(o,p));
            }
        }
        String raw=new JSONObject().put("callScheduler",2).put("schedules",records)
            .put("templates",saved).put("history",events).toString(2);
        if(records.length()+saved.length()+events.length()==0||records.length()>1000||saved.length()>1000||
           raw.getBytes("UTF-8").length>MAX)throw new IOException();
        return raw;
    }

    private static JSONObject event(JSONObject source,Plan p) throws Exception{
        long at=source.getLong("at");
        String status=source.getString("status");
        if(at<=0||at>32503680000000L||status.length()>500)throw new IOException();
        if(p.due<=0)p.due=at;
        if(p.anchor<=0)p.anchor=p.due;
        return new JSONObject().put("at",at).put("status",status).put("error",source.optBoolean("error"))
            .put("plan",portable(p,true).toString());
    }

    private static Plan checked(JSONObject data,boolean history) throws Exception{
        Plan p=Store.decode(data.toString());
        if(p==null||p.number.isEmpty()||!Plan.normalize(p.number).equals(p.number)||!p.ext.matches("[0-9]{0,12}")||
           p.title.length()>90||p.note.length()>500||p.unit<0||p.unit>7||p.interval<1||p.interval>9999||
           p.days<0||p.days>127||p.unit==Plan.DAYS&&p.days==0||p.limit<0||p.limit>999999||
           p.unit==Plan.WAKE&&(p.limit<2||p.limit>30||p.interval>120)||p.used<0||p.used>999999||
           p.anchor<=0||p.due<=0||p.anchor>32503680000000L||p.due>32503680000000L||
           p.until<0||p.until>400000||p.timer<0||p.timer>86400||p.conflict<0||p.conflict>2||
           p.skipped.size()>1000)throw new IOException();
        for(long day:p.skipped)if(day<0||day>400000)throw new IOException();
        p.zone();ZoneId.of(p.lastZone);
        p.id=0;p.enabled=false;p.account=p.sim="";p.dialedAt=p.movedFrom=p.resumeDay=0;
        p.result="Review restored schedule";p.deferrals=0;
        if(!history){
            p.session=0;if(p.unit==Plan.WAKE)p.used=0;
            p.follow(ZoneId.systemDefault());
        }
        return p;
    }

    static final class Contents {
        final List<Plan> plans=new ArrayList<>();
        final Map<String,Plan> templates=new LinkedHashMap<>();
        final List<JSONObject> events=new ArrayList<>();
        int skipped;
        boolean empty(){return plans.isEmpty()&&templates.isEmpty()&&events.isEmpty();}
        String summary(){return "Schedules: "+plans.size()+"   ·   Templates: "+templates.size()+
            "\nHistory: "+events.size()+"   ·   Skipped: "+skipped;}
    }

    static List<Plan> read(InputStream input) throws Exception{return parse(input).plans;}

    static Contents parse(InputStream input) throws Exception{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();byte[] block=new byte[8192];int n;
        while((n=input.read(block))!=-1){
            if(bytes.size()+n>MAX)throw new IOException();
            bytes.write(block,0,n);
        }
        JSONObject data=new JSONObject(bytes.toString("UTF-8"));
        int version=data.getInt("callScheduler");
        if(version!=1&&version!=2)throw new IOException();
        JSONArray records=data.getJSONArray("schedules");
        JSONArray templates=version==1?new JSONArray():data.getJSONArray("templates");
        JSONArray history=version==1?new JSONArray():data.getJSONArray("history");
        if(records.length()>1000||templates.length()>1000||history.length()>250)throw new IOException();
        Contents out=new Contents();
        for(int i=0;i<records.length();i++)out.plans.add(checked(records.getJSONObject(i),false));
        for(int i=0;i<templates.length();i++){
            JSONObject item=templates.getJSONObject(i);
            String name=item.getString("name").trim();
            if(name.isEmpty()||name.length()>50)throw new IOException();
            if(out.templates.putIfAbsent(name,checked(item.getJSONObject("plan"),false))!=null)out.skipped++;
        }
        for(int i=0;i<history.length();i++){
            JSONObject item=history.getJSONObject(i);
            out.events.add(event(item,checked(new JSONObject(item.getString("plan")),true)));
        }
        if(out.empty())throw new IOException();
        return out;
    }

    private static String fingerprint(Plan p)throws Exception{
        JSONObject key=portable(p,false);
        for(String transientKey:new String[]{"lastZone","due","used","resumeDay"})key.remove(transientKey);
        return key.toString();
    }
    private static String eventKey(JSONObject o)throws Exception{
        Plan p=Store.decode(o.getString("plan"));
        return o.getLong("at")+"|"+p.number+"|"+o.getString("status");
    }
    static Contents unique(Contents source,Store store)throws Exception{
        Contents out=new Contents();out.skipped=source.skipped;
        Set<String> seen=new HashSet<>();
        for(Plan p:store.list())seen.add(fingerprint(p));
        for(Plan p:source.plans)if(seen.add(fingerprint(p)))out.plans.add(p);else out.skipped++;
        for(Map.Entry<String,Plan> t:source.templates.entrySet()){
            if(!store.prefs.contains("template."+t.getKey()))out.templates.put(t.getKey(),t.getValue());
            else out.skipped++;
        }
        JSONArray h=store.history();seen.clear();
        for(int i=0;i<h.length();i++)seen.add(eventKey(h.getJSONObject(i)));
        for(JSONObject event:source.events)if(seen.add(eventKey(event)))out.events.add(event);else out.skipped++;
        return out;
    }
    static Contents restore(Contents requested,Store store)throws Exception{
        Contents added=unique(requested,store);
        if(added.empty())return added;
        SharedPreferences prefs=store.prefs;
        SharedPreferences.Editor batch=prefs.edit();
        int id=prefs.getInt("next",100);
        for(Plan p:added.plans){
            p.id=id++;p.enabled=false;
            batch.putString("plan"+p.id,Store.encode(p));
        }
        for(Map.Entry<String,Plan> t:added.templates.entrySet())batch.putString("template."+t.getKey(),Store.encode(t.getValue()));
        if(!added.events.isEmpty()){
            JSONArray h=store.history();
            List<JSONObject> log=new ArrayList<>(added.events);
            for(int i=0;i<h.length();i++)log.add(h.getJSONObject(i));
            log.sort(Comparator.comparingLong(o->o.optLong("at")));
            batch.putString("history",new JSONArray(log.subList(Math.max(0,log.size()-250),log.size())).toString());
        }
        if(!batch.putInt("next",id).commit())throw new IOException();
        return added;
    }
}
