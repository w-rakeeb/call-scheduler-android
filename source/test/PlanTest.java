package com.wrakeeb.callscheduler;
import java.time.*;
public class PlanTest {
    static ZoneId zone=ZoneId.of("Asia/Dhaka");
    static long at(String local){return Plan.millis(LocalDateTime.parse(local),zone);}
    static void checkPolicy(){
        long t=at("2026-12-18T09:10");
        assert SchedulePolicy.shortcut(0,t+59000,zone)==t+600000;
        assert SchedulePolicy.shortcut(1,t,zone)==t+1800000;
        assert SchedulePolicy.shortcut(2,t,zone)==at("2026-12-18T20:00");
        assert SchedulePolicy.shortcut(3,t,zone)==at("2026-12-19T09:00");
        Plan a=new Plan();a.fixedZone=zone.getId();a.id=1;a.unit=Plan.DAYS;a.days=31;a.anchor=a.due=t;
        LocalDate sat=LocalDate.of(2026,12,19);
        assert SchedulePolicy.resumeAt(a,sat)==at("2026-12-21T09:10");
        assert SchedulePolicy.resumeAt(a,sat.minusDays(1))==0;
        a.until=sat.toEpochDay();assert SchedulePolicy.resumeAt(a,sat)==0;a.until=0;
        Plan b=new Plan();b.id=2;b.anchor=b.due=at("2026-12-21T09:10")+59999;
        java.util.List<Plan> saved=java.util.Collections.singletonList(b);
        assert SchedulePolicy.overlap(a,saved).other==b;
        assert SchedulePolicy.overlap(b,saved)==null;
        b.enabled=false;assert SchedulePolicy.overlap(a,saved)==null;
        b.enabled=true;b.auto=false;assert SchedulePolicy.overlap(a,saved)==null;b.auto=true;
        b.due=t+7*86400000L;assert SchedulePolicy.overlap(a,saved)!=null;
        b.due=t+32*86400000L;assert SchedulePolicy.overlap(a,saved)==null;
        assert SchedulePolicy.newer("v1.10.0","1.7.0")&&!SchedulePolicy.newer("v1.7.0","1.7.0");
        assert SchedulePolicy.quiet(1380,1320,420)&&SchedulePolicy.quiet(0,1320,420)&&!SchedulePolicy.quiet(420,1320,420);
        assert SchedulePolicy.quiet(600,600,700)&&!SchedulePolicy.quiet(700,600,700);
        b.due=t-300000;assert SchedulePolicy.overlap(a,saved)!=null;
        b.due=t-360000;assert SchedulePolicy.overlap(a,saved)==null;
        b.unit=Plan.WAKE;b.limit=3;b.interval=2;b.days=0;b.anchor=b.due=t-240000;
        assert SchedulePolicy.overlap(a,saved)!=null;
        b.limit=2;assert SchedulePolicy.overlap(a,saved)!=null;
        b.unit=Plan.MINUTE;b.interval=1;b.limit=5;
        assert SchedulePolicy.overlap(a,saved)!=null;
        b.used=1;assert SchedulePolicy.overlap(a,saved)!=null;
        b.limit=0;b.used=0;b.anchor=b.due=t-86400000L*200;
        assert SchedulePolicy.overlap(a,saved)!=null;
        a.resumeDay=sat.toEpochDay();a.advance(t,zone);assert a.resumeDay==0;
    }
    public static void main(String[] args){
        for(Palette theme:Palette.values())assert theme.light!=null && theme.dark!=null : theme.label;
        Plan p=new Plan();
        p.anchor=at("2026-12-18T10:00");
        Plan recurring=new Plan();recurring.unit=Plan.MINUTE;recurring.limit=2;
        recurring.due=recurring.anchor=p.anchor;recurring.enabled=false;
        recurring.advance(p.anchor+38,zone);
        assert recurring.enabled&&recurring.used==1&&recurring.due==p.anchor+60000;
        recurring.enabled=false;recurring.advance(p.anchor+60030,zone);
        assert !recurring.enabled&&recurring.used==2&&recurring.due==0;
        Plan source=new Plan();source.id=444;source.enabled=false;source.unit=Plan.WAKE;
        source.used=2;source.limit=5;source.days=31;source.skipped.add(50L);source.stopConnected=true;
        source.anchor=source.due=p.anchor;source.number="+1 (202) 555-0135";source.auto=false;
        source.note="Check in";source.title="Morning";source.sound=false;source.vibrate=false;
        source.speaker=true;source.account="sim1";source.timer=90;source.ext="12";
        Plan now=source.immediate();
        assert now.id==0&&now.unit==Plan.ONCE&&now.due==0&&now.limit==0&&now.days==0;
        assert !now.auto&&!now.sound&&!now.vibrate&&!now.stopConnected&&now.skipped.isEmpty();
        assert now.number.equals("+12025550135")&&now.speaker&&now.account.equals("sim1")&&now.timer==90;
        assert now.ext.equals("12")&&now.title.equals("Morning")&&now.note.equals("Check in");
        now.id=445;now.due=now.anchor=p.anchor;now.advance(now.due+1,zone);
        assert !now.enabled&&now.due==0&&!source.enabled&&source.due==p.anchor&&source.used==2&&source.id==444;
        source.auto=true;assert source.immediate().auto;
        Plan wake=new Plan();wake.unit=Plan.WAKE;wake.interval=2;wake.limit=5;wake.days=31;
        wake.anchor=wake.due=p.anchor;
        for(int n=0;n<4;n++){
            wake.advance(wake.due+20,zone);
            assert wake.retrying()&&wake.used==n+1&&wake.due==p.anchor+120000L*(n+1);
        }
        wake.advance(wake.due,zone);
        assert wake.used==0&&wake.due==at("2026-12-21T10:00");
        wake.advance(wake.due,zone);wake.stopConnected=true;wake.dialedAt=wake.due-120000;
        assert wake.checkConnection();wake.skipSession(wake.due,zone);
        assert !wake.checkConnection()&&wake.due==at("2026-12-22T10:00");
        wake.days=0;wake.skipSession(wake.due,zone);assert !wake.enabled&&wake.due==0;
        wake.anchor=wake.due=at("2027-02-01T23:59");wake.advance(wake.due,zone);assert wake.due==0;
        Plan grow=new Plan();grow.unit=Plan.WAKE;grow.gradual=true;grow.limit=5;grow.interval=2;grow.days=31;
        grow.anchor=grow.due=at("2026-12-18T07:00");
        assert grow.seriesMinutes()==20;
        assert !grow.fits(at("2026-12-18T23:40"),zone);
        grow.skipped.add(LocalDate.parse("2026-12-21").toEpochDay());
        for(int offset:new int[]{2,5,10,20}){
            grow.advance(grow.due,zone);assert grow.due==grow.anchor+offset*60000L;
        }
        grow.advance(grow.due,zone);assert grow.due==at("2026-12-22T07:00")&&grow.used==0;
        grow.days=1;
        grow.skipped.add(LocalDate.parse("2026-12-28").toEpochDay());
        assert grow.next(grow.anchor,zone)==at("2027-01-04T07:00");
        grow.skipSession(grow.due,zone);assert grow.due==at("2027-01-04T07:00");
        grow.days=0;grow.skipped.add(LocalDate.parse("2026-12-18").toEpochDay());
        assert grow.next(grow.anchor-1,zone)==0;
        grow.gradual=false;grow.interval=3;assert grow.seriesMinutes()==12;
        assert p.next(p.anchor-1,zone)==p.anchor;
        assert p.next(p.anchor,zone)==0;
        p.unit=Plan.MINUTE;p.interval=5;
        assert p.next(p.anchor,zone)==p.anchor+300000;
        assert p.next(at("2026-12-19T10:12"),zone)==at("2026-12-19T10:15");
        p.unit=Plan.HOUR;p.interval=3;
        assert p.next(p.anchor,zone)==p.anchor+10800000;
        p.unit=Plan.DAYS;p.days=31;
        assert p.next(p.anchor,zone)==at("2026-12-21T10:00");
        p.days=1;
        assert p.next(p.anchor-1,zone)==at("2026-12-21T10:00");
        p.until=LocalDate.parse("2026-12-21").toEpochDay();
        assert p.next(p.anchor,zone)==at("2026-12-21T10:00");
        assert p.next(at("2026-12-21T10:00"),zone)==0;
        p.until=0;p.limit=p.used=3;
        assert p.next(p.anchor,zone)==0;
        p.used=0;p.unit=Plan.WEEK;p.interval=2;
        assert p.next(p.anchor,zone)==at("2027-01-01T10:00");
        p.unit=Plan.MONTH;p.interval=1;p.anchor=at("2028-01-31T12:00");
        assert p.next(p.anchor,zone)==at("2028-02-29T12:00");
        assert p.next(at("2028-02-29T12:00"),zone)==at("2028-03-31T12:00");
        zone=ZoneId.of("America/New_York");p.unit=Plan.DAY;p.anchor=at("2027-03-13T10:00");
        assert p.next(p.anchor,zone)==at("2027-03-14T10:00");
        assert Plan.normalize("+1 (202) 555-0135").equals("+12025550135");
        for(String invalid:new String[]{"","999","911","*123#","555555;100","555555,123","11+2222","1234567890123456"})
            assert Plan.normalize(invalid).isEmpty();
        zone=ZoneId.of("Asia/Dhaka");
        Plan calendar=new Plan();calendar.unit=Plan.MONTH;
        for(int year:new int[]{2027,2028}){
            calendar.anchor=at(year+"-01-31T07:00");
            calendar.due=calendar.next(calendar.anchor,zone);
            assert calendar.due==at(year+"-02-"+(year==2027?28:29)+"T07:00");
            calendar.anchor=calendar.nextAnchor(calendar.due,true);
            assert calendar.next(calendar.due,zone)==at(year+"-03-31T07:00");
            assert calendar.nextAnchor(calendar.due+60000,true)==calendar.due+60000;
        }
        Plan moved=new Plan();moved.unit=Plan.WAKE;moved.days=127;moved.limit=5;moved.interval=1;
        moved.anchor=moved.due=at("2026-12-28T07:00");
        long morning=moved.anchor;
        assert moved.canCount(morning-120000)&&!moved.canCount(morning-3600000);
        assert moved.canMove(morning-3600000,morning-7200000,zone);
        assert !moved.canMove(at("2026-12-28T23:58"),morning-60000,zone);
        moved.moveTo(morning-3600000);moved.advance(moved.due+61000,zone);
        assert moved.used==1&&moved.due==morning-3600000+121000&&!moved.canCount(morning-3600000);
        assert !moved.canMove(moved.due-60000,moved.due-120000,zone);
        moved.skipSession(morning-3100000,zone);assert moved.due==morning+86400000&&moved.movedFrom==0;
        moved.unit=Plan.DAY;moved.moveTo(moved.due-3600000);moved.advance(moved.due,zone);
        assert moved.due==morning+172800000;
        Plan travel=new Plan();travel.anchor=travel.due=morning;travel.lastZone=zone.getId();travel.unit=Plan.DAY;
        ZoneId bangkok=ZoneId.of("Asia/Bangkok");
        assert travel.follow(bangkok)&&Plan.local(travel.due,bangkok).getHour()==7;
        assert travel.follow(zone)&&travel.due==morning;
        travel.fixedZone=zone.getId();assert !travel.follow(bangkok)&&travel.due==morning;
        travel.fixedZone="";travel.unit=Plan.HOUR;assert travel.follow(bangkok)&&travel.due==morning;
        checkPolicy();
        try{
            byte[] original="example backup".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            byte[] sealed=BackupCipher.crypt(original,"sample password".toCharArray(),true);
            assert java.util.Arrays.equals(original,BackupCipher.crypt(sealed,"sample password".toCharArray(),false));
            sealed[sealed.length-1]^=1;
            try{BackupCipher.crypt(sealed,"sample password".toCharArray(),false);throw new AssertionError("Altered file accepted");}
            catch(java.security.GeneralSecurityException expected){}
        }catch(Exception failure){throw new AssertionError(failure);}
        System.out.println("PASS: timing shortcuts, pause dates, overlap checks, calendar edits, early actions, overrides, late retry spacing, travel, independent instant runs, recurrence, end dates, fixed and growing gaps, exceptions, manual stop, next weekday, daily reset, midnight, limits, missed alarms, leap month, DST and number validation");
    }
}
