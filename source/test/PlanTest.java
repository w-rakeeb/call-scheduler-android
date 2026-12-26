package com.wrakeeb.callscheduler;
import java.time.*;
public class PlanTest {
    static ZoneId zone=ZoneId.of("Asia/Dhaka");
    static long at(String local){return Plan.millis(LocalDateTime.parse(local),zone);}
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
        System.out.println("PASS: independent instant runs, recurrence, end dates, fixed and growing gaps, exceptions, manual stop, next weekday, daily reset, midnight, limits, missed alarms, leap month, DST and number validation");
    }
}
