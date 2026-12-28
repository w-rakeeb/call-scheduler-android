package com.wrakeeb.callscheduler;

import java.time.*;
import java.util.*;
import java.util.function.LongPredicate;

/** Five-minute buffer around planned calls. Carrier delays and manual calls are not predictable. */
final class SchedulePolicy {
    static final long WINDOW=31L*86400000;
    static boolean quiet(int minute,int from,int to){
        return from<to?minute>=from&&minute<to:minute>=from||minute<to;
    }
    static boolean newer(String tag,String current){
        if(!tag.matches("v?[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}"))return false;
        String[] a=tag.replace("v","").split("\\."),b=current.split("\\.");
        for(int i=0;i<3;i++){
            int diff=Integer.parseInt(a[i])-Integer.parseInt(b[i]);
            if(diff!=0)return diff>0;
        }
        return false;
    }
    private SchedulePolicy() {}

    static long shortcut(int option,long now,ZoneId zone){
        ZonedDateTime local=Instant.ofEpochMilli(now).atZone(zone);
        if(option<2)return local.plusMinutes(option==0?10:30).withSecond(0).withNano(0).toInstant().toEpochMilli();
        LocalDate date=local.toLocalDate();
        LocalDateTime when=option==2?date.atTime(20,0):date.plusDays(1).atTime(9,0);
        return Plan.millis(when,zone);
    }

    static long resumeAt(Plan plan,LocalDate date){
        if(plan.unit==Plan.ONCE||plan.unit==Plan.WAKE&&plan.days==0)return 0;
        ZoneId zone=plan.zone();
        long start=date.atStartOfDay(zone).toInstant().toEpochMilli();
        if(start<=plan.due)return 0;
        return plan.next(start-1,zone);
    }

    static final class Overlap {
        final Plan other;
        final long when;
        Overlap(Plan p,long time){other=p;when=time;}
    }

    static Overlap overlap(Plan request,List<Plan> saved){
        if(!request.auto||!request.enabled||request.due<=0)return null;
        long first=request.due/60000*60000;
        long start=first-5*60000;
        BitSet times=new BitSet(31*1440+10);
        visit(request,first,first+WINDOW,t->{int i=(int)((t-start)/60000);times.set(i-5,i+6);return false;});
        long end=start+times.length()*60000L;
        Overlap earliest=null;
        for(Plan other:saved){
            if(!other.enabled||!other.auto||other.id==request.id&&request.id!=0||other.due>=end)continue;
            long at=visit(other,start,end,t->times.get((int)((t-start)/60000)));
            if(at>0){
                earliest=new Overlap(other,at);
                end=at/60000*60000;
                if(end<=start)break;
            }
        }
        return earliest;
    }

    static long visit(Plan p,long start,long end,LongPredicate test){
        long at=p.due;
        if(at<=0||at>=end)return 0;
        ZoneId zone=p.zone();
        int remaining=p.limit>0?p.limit-p.used:Integer.MAX_VALUE;
        boolean series=p.unit==Plan.WAKE;
        boolean first=true;
        // Skip elapsed intervals arithmetically, including finite schedules far in the future.
        if(!series&&at<start&&(p.unit==Plan.MINUTE||p.unit==Plan.HOUR)){
            long next=p.next(Math.max(at,p.movedFrom),zone);
            if(next==0||--remaining<=0)return 0;
            long step=p.interval*(p.unit==Plan.MINUTE?60000L:3600000L);
            long skip=Math.max(0,(start-next+step-1)/step);
            if(skip>=remaining)return 0;
            remaining-=skip;at=next+skip*step;first=false;
            if(p.until>0&&Plan.local(at,zone).toLocalDate().toEpochDay()>p.until)return 0;
        }
        while(at>0&&at<end&&(series||remaining>0)){
            if(series){
                long attempt=at;
                LocalDate day=Plan.local(at,zone).toLocalDate();
                for(int n=first?p.used:0;n<p.limit&&attempt<end;n++){
                    if(!Plan.local(attempt,zone).toLocalDate().equals(day))break;
                    if(attempt>=start&&test.test(attempt))return attempt;
                    attempt+=p.gapMinutes(n+1)*60000L;
                }
                if(p.days==0)break;
                long cutoff=day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()-1;
                if(at<start)cutoff=Math.max(cutoff,Plan.local(start,zone).toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli()-1);
                at=p.next(cutoff,zone);
            }else{
                if(at>=start&&test.test(at))return at;
                if(p.unit==Plan.ONCE||--remaining<=0)break;
                long after=first?Math.max(at,p.movedFrom):at;
                if(p.limit==0&&after<start)after=start-1;
                long next=p.next(after,zone);
                if(next<=at)break;
                if(p.unit==Plan.MINUTE||p.unit==Plan.HOUR){
                    long step=p.interval*(p.unit==Plan.MINUTE?60000L:3600000L);
                    long until=p.until==0?end:Math.min(end,LocalDate.ofEpochDay(p.until+1).atStartOfDay(zone).toInstant().toEpochMilli());
                    for(long t=next;t<until&&remaining-->0;t+=step)if(t>=start&&test.test(t))return t;
                    break;
                }
                at=next;
            }
            first=false;
        }
        return 0;
    }
}
