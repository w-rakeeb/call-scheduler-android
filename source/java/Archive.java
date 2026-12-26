package com.wrakeeb.callscheduler;

import java.io.*;
import java.time.*;
import java.util.*;
import org.json.*;

final class Archive {
    static final int MAX=4*1024*1024;
    static String export(List<Plan> plans) throws Exception{
        JSONArray records=new JSONArray();
        for(Plan p:plans){
            if(p.number.isEmpty())continue;
            JSONObject obj=new JSONObject(Store.encode(p));
            obj.put("id",0).put("account","").put("sim","").put("enabled",false).put("result","")
                .put("session",0).put("dialedAt",0).put("deferrals",0);
            // A portable routine starts at its normal time, never at an in-progress retry.
            if(p.movedFrom>0)obj.put("due",p.movedFrom);
            obj.put("movedFrom",0);
            if(p.unit==Plan.WAKE){
                obj.put("used",0);
                if(p.used>0)obj.put("due",Plan.millis(Plan.local(p.due,p.zone()).toLocalDate()
                    .atTime(Plan.local(p.anchor,p.zone()).toLocalTime()),p.zone()));
            }
            records.put(obj);
        }
        String raw=new JSONObject().put("callScheduler",1).put("schedules",records).toString(2);
        if(records.length()>1000||raw.getBytes("UTF-8").length>MAX)throw new IOException();
        return raw;
    }
    static List<Plan> read(InputStream input) throws Exception{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();byte[] block=new byte[8192];int n;
        while((n=input.read(block))!=-1){
            if(bytes.size()+n>MAX)throw new IOException();
            bytes.write(block,0,n);
        }
        JSONObject data=new JSONObject(bytes.toString("UTF-8"));
        if(data.getInt("callScheduler")!=1)throw new IOException();
        JSONArray records=data.getJSONArray("schedules");List<Plan> plans=new ArrayList<>();
        if(records.length()<1||records.length()>1000)throw new IOException();
        for(int i=0;i<records.length();i++){
            Plan p=Store.decode(records.getJSONObject(i).toString());
            if(p==null||p.number.isEmpty()||!Plan.normalize(p.number).equals(p.number)||!p.ext.matches("[0-9]{0,12}")||
                p.title.length()>90||p.note.length()>500||p.unit<0||p.unit>7||p.interval<1||p.interval>9999||
                p.days<0||p.days>127||p.unit==Plan.DAYS&&p.days==0||p.limit<0||p.limit>999999||
                p.unit==Plan.WAKE&&(p.limit<2||p.limit>30||p.interval>120)||p.used<0||p.used>999999||
                p.anchor<=0||p.due<=0||p.anchor>32503680000000L||p.due>32503680000000L||
                p.until<0||p.until>400000||p.timer<0||p.timer>86400||p.conflict<0||p.conflict>2||
                p.skipped.size()>1000)throw new IOException();
            for(long day:p.skipped)if(day<0||day>400000)throw new IOException();
            p.zone();ZoneId.of(p.lastZone);
            p.id=0;p.enabled=false;p.account=p.sim="";p.dialedAt=p.session=p.movedFrom=0;
            p.result="Review restored schedule";p.deferrals=0;
            if(p.unit==Plan.WAKE)p.used=0;
            p.follow(ZoneId.systemDefault());plans.add(p);
        }
        return plans;
    }
}
