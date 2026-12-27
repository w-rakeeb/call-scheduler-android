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
    long dialedAt, movedFrom, session, resumeDay;
    String fixedZone="",lastZone=ZoneId.systemDefault().getId();
    ZoneId zone(){return fixedZone.isEmpty()?ZoneId.systemDefault():ZoneId.of(fixedZone);}
    // Preserve calendar times across travel. A running series and elapsed intervals stay on their timeline.
    boolean follow(ZoneId device){
        if(!fixedZone.isEmpty()||lastZone.equals(device.getId()))return false;
        ZoneId old=ZoneId.of(lastZone);lastZone=device.getId();
        if(unit!=MINUTE&&unit!=HOUR){
            anchor=millis(local(anchor,old),device);
            if(!retrying()&&due>0)due=millis(local(due,old),device);
            if(movedFrom>0)movedFrom=millis(local(movedFrom,old),device);
        }
        return true;
    }
    boolean canCount(long now){
        return enabled&&unit==WAKE&&used==0&&due>now&&due-now<=1800000L
            &&local(now,zone()).toLocalDate().equals(local(due,zone()).toLocalDate());
    }
    long nextAnchor(long selected,boolean samePattern){
        if(samePattern&&anchor>0&&due==selected)return anchor;
        return selected;
    }
    long lastAttempt(long first){
        for(int i=used+1;i<limit;i++)first+=gapMinutes(i)*60000L;
        return first;
    }
    boolean canMove(long to,long now,ZoneId z){
        if(!enabled||to<=now||due<=now||unit==ONCE||to==due)return false;
        if(!local(to,z).toLocalDate().equals(local(due,z).toLocalDate()))return false;
        if(unit==WAKE)return (!retrying()||to>=due)&&local(to,z).toLocalDate().equals(local(lastAttempt(to),z).toLocalDate());
        long following=next(movedFrom==0?due:movedFrom,z);
        return following==0||to<following;
    }
    void moveTo(long to){if(movedFrom==0)movedFrom=due;due=to;}
    long retryAt(long now){
        long base=due;
        if(now>due+1000L)base=now;
        return base+gapMinutes(used+1)*60000L;
    }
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
        resumeDay=0;
        long retry=retryAt(now);
        used++;deferrals=0;
        if(unit==WAKE){
            if(used>=limit||retry<=now||!local(retry,zone).toLocalDate().equals(local(due,zone).toLocalDate())){
                skipSession(now,zone);return;
            }
            if(session==0)session=due;
            due=retry;enabled=true;return;
        }
        due=next(Math.max(movedFrom,Math.max(due,now)),zone);movedFrom=0;
        enabled=due!=0;
    }
    void skipSession(long now,ZoneId zone){
        resumeDay=0;
        long previous=due;
        used=0;deferrals=0;dialedAt=0;session=0;movedFrom=0;
        long end=local(previous,zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()-1;
        due=days==0?0:next(Math.max(now,end),zone);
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
        if(unit==WAKE)return "Retries · "+limit+" "+(auto?"calls":"alerts")+" · "+spacing();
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
