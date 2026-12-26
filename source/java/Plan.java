package com.wrakeeb.callscheduler;

import java.time.*;
import java.time.temporal.ChronoUnit;

final class Plan {
    static final int ONCE=0, MINUTE=1, HOUR=2, DAY=3, WEEK=4, DAYS=5, MONTH=6;
    static final int WAKE=7;
    boolean stopConnected,gradual;
    final java.util.TreeSet<Long> skipped=new java.util.TreeSet<>();
    int gapMinutes(int afterAttempt){
        if(!gradual||unit!=WAKE)return interval;
        return afterAttempt<=1?2:afterAttempt==2?3:afterAttempt==3?5:10;
    }
    int seriesMinutes(){
        int sum=0;
        for(int i=1;i<limit;i++)sum+=gapMinutes(i);
        return sum;
    }
    String spacing(){return gradual&&unit==WAKE?"Growing gaps":interval+" min apart";}
    boolean fits(long start,ZoneId zone){
        return unit!=WAKE||local(start,zone).toLocalDate().equals(local(start+seriesMinutes()*60000L,zone).toLocalDate());
    }
    boolean skipped(long time,ZoneId zone){return unit==WAKE&&skipped.contains(local(time,zone).toLocalDate().toEpochDay());}
    long dialedAt;
    int id,unit,interval=1,days,limit,used,conflict=1,timer,deferrals;
    long due,until,anchor;
    boolean enabled=true,auto=true,speaker,sound=true,vibrate=true;
    String title="",number="",ext="",note="",account="",sim="",result="";
    String name(){return title.isEmpty()?number:title;}
    // A manual run has its own notification and timer, never a recurrence or a saved alarm.
    Plan immediate(){
        Plan once=new Plan();
        once.number=normalize(number);once.title=title;once.note=note;once.ext=ext;
        once.auto=auto;once.speaker=speaker;once.account=account;once.sim=sim;
        once.sound=sound;once.vibrate=vibrate;once.timer=timer;
        return once;
    }
    static String normalize(String input){
        String n=input.replaceAll("[\\s().-]","");
        return n.matches("\\+?[0-9]{5,15}")?n:"";
    }
    static long millis(LocalDateTime local,ZoneId zone){return local.atZone(zone).toInstant().toEpochMilli();}
    static LocalDateTime local(long time,ZoneId zone){return Instant.ofEpochMilli(time).atZone(zone).toLocalDateTime();}
    void advance(long now,ZoneId zone){
        used++;deferrals=0;
        if(unit==WAKE){
            long retry=due+gapMinutes(used)*60000L;
            if(used>=limit||retry<=now||!local(retry,zone).toLocalDate().equals(local(due,zone).toLocalDate())){
                skipSession(now,zone);return;
            }
            due=retry;enabled=true;return;
        }
        due=next(Math.max(due,now),zone);
        enabled=due!=0;
    }
    void skipSession(long now,ZoneId zone){
        long previous=due;used=0;deferrals=0;dialedAt=0;
        due=days==0?0:next(Math.max(now,previous),zone);
        enabled=due!=0;
    }
    boolean retrying(){return enabled&&unit==WAKE&&used>0&&used<limit;}
    boolean checkConnection(){return auto&&stopConnected&&dialedAt>0&&(unit==WAKE||unit==MINUTE);}
    // Calendar intervals keep the wall time. Minute/hour intervals measure elapsed time.
    long next(long after, ZoneId zone){
        if(unit==WAKE){
            if(days==0)return anchor>after&&!skipped(anchor,zone)?anchor:0;
            LocalDateTime start=local(anchor,zone);
            LocalDate date=after<anchor?start.toLocalDate():local(after,zone).toLocalDate();
            for(int i=0;i<=7*(skipped.size()+1);i++,date=date.plusDays(1)){
                if(skipped.contains(date.toEpochDay()))continue;
                long ts=millis(date.atTime(start.toLocalTime()),zone);
                if(ts>after&&ts>=anchor&&(days&(1<<(date.getDayOfWeek().getValue()-1)))!=0)
                    return until!=0&&date.toEpochDay()>until?0:ts;
            }
            return 0;
        }
        if(limit>0 && used>=limit)return 0;
        LocalDateTime start=local(anchor,zone),now=local(after,zone);
        long candidate=anchor;
        if(after>=anchor){
            if(unit==ONCE)return 0;
            if(unit==MINUTE || unit==HOUR){
                long step=(unit==MINUTE?60000L:3600000L)*interval;
                candidate=anchor+((after-anchor)/step+1)*step;
            }else if(unit!=DAYS){
                ChronoUnit u=unit==DAY?ChronoUnit.DAYS:unit==WEEK?ChronoUnit.WEEKS:ChronoUnit.MONTHS;
                long i=Math.max(0,u.between(start,now)/interval);
                do{candidate=millis(start.plus(i++*interval,u),zone);}while(candidate<=after);
            }
        }
        if(unit==DAYS){
            if((days&127)==0)return 0;
            LocalDate d=after<anchor?start.toLocalDate():now.toLocalDate();
            for(int i=0;i<=7;i++,d=d.plusDays(1)){
                candidate=millis(d.atTime(start.toLocalTime()),zone);
                if(candidate>after && candidate>=anchor && (days&(1<<(d.getDayOfWeek().getValue()-1)))!=0)break;
            }
        }
        return until!=0 && local(candidate,zone).toLocalDate().toEpochDay()>until?0:candidate;
    }
    String repeats(){
        if(unit==ONCE)return "Once";
        if(unit==WAKE)return "Wake-up · "+limit+" "+(auto?"calls":"alerts")+" · "+spacing();
        if(unit==DAYS){
            if(days==31)return "Weekdays";
            if(days==127)return "Daily";
            StringBuilder s=new StringBuilder();
            for(int i=0;i<7;i++)if((days&(1<<i))!=0)s.append(new String[]{"Mon","Tue","Wed","Thu","Fri","Sat","Sun"}[i]).append(" ");
            return s.toString().trim();
        }
        if(interval==1)return new String[]{"Once","Every minute","Hourly","Daily","Weekly","","Monthly"}[unit];
        return "Every "+interval+" "+new String[]{"","minutes","hours","days","weeks","","months"}[unit];
    }
}
