package com.wrakeeb.callscheduler;

import android.Manifest;
import android.app.*;
import android.content.*;
import static android.content.pm.PackageManager.PERMISSION_GRANTED;
import android.database.Cursor;
import android.provider.CallLog.Calls;
import android.net.Uri;
import android.os.*;
import android.telecom.*;
import android.telephony.*;
import java.time.*;
import java.util.*;

final class Engine {
    final Context c;
    final Store store;
    final AlarmManager alarms;
    final NotificationManager nm;
    final TelecomManager telecom;
    static final int FLAGS=PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT;
    Engine(Context context){
        c=context.getApplicationContext();store=new Store(c);alarms=c.getSystemService(AlarmManager.class);
        nm=c.getSystemService(NotificationManager.class);telecom=c.getSystemService(TelecomManager.class);
    }
    boolean allowed(String permission){return c.checkSelfPermission(permission)==PERMISSION_GRANTED;}
    boolean logAccess(){return allowed(Manifest.permission.READ_CALL_LOG);}
    // Never persist log rows. Only inspect outgoing calls around this attempt.
    int connection(Plan p){
        if(!logAccess())return -1;
        long from=p.dialedAt-2000,to=Math.min(System.currentTimeMillis(),p.dialedAt+45000);
        try(Cursor rows=c.getContentResolver().query(Calls.CONTENT_URI,new String[]{Calls.NUMBER,Calls.DURATION},
            Calls.TYPE+"=? AND "+Calls.DATE+">=? AND "+Calls.DATE+"<=?",
            new String[]{String.valueOf(Calls.OUTGOING_TYPE),String.valueOf(from),String.valueOf(to)},Calls.DATE+" ASC")){
            boolean missed=false,unknown=false;
            if(rows!=null)while(rows.moveToNext()){
                String n=rows.getString(0);
                if(n!=null&&PhoneNumberUtils.compare(c,PhoneNumberUtils.extractNetworkPortion(n),p.number)){
                    if(rows.isNull(1))unknown=true;
                    else if(rows.getLong(1)>0)return 1;
                    else missed=true;
                }
            }
            if(missed&&!unknown)return 0;
        }catch(RuntimeException ignored){}
        return -1;
    }
    boolean voice(){
        TelephonyManager t=c.getSystemService(TelephonyManager.class);
        return t!=null&&telecom!=null&&t.isVoiceCapable();
    }
    boolean phone(){return voice()&&allowed(Manifest.permission.CALL_PHONE)&&allowed(Manifest.permission.READ_PHONE_STATE);}
    boolean exact(){return Build.VERSION.SDK_INT<31||alarms.canScheduleExactAlarms();}
    boolean notifications(){return nm.areNotificationsEnabled();}
    List<PhoneAccountHandle> accounts(){
        if(c.checkSelfPermission(Manifest.permission.READ_PHONE_STATE)!=PERMISSION_GRANTED||telecom==null)return Collections.emptyList();
        try{return telecom.getCallCapablePhoneAccounts();}catch(RuntimeException e){return Collections.emptyList();}
    }
    String key(PhoneAccountHandle h){return h.getComponentName().flattenToShortString()+"/"+h.getId();}
    String label(PhoneAccountHandle h,int index){
        String prefix="Line "+(index+1);
        if(c.checkSelfPermission(Manifest.permission.READ_PHONE_STATE)!=PERMISSION_GRANTED)return prefix;
        if(Build.VERSION.SDK_INT>=30)try{
            int subId=c.getSystemService(TelephonyManager.class).getSubscriptionId(h);
            int slot=SubscriptionManager.getSlotIndex(subId);
            if(slot>=0)prefix="SIM "+(slot+1);
        }catch(RuntimeException ignored){}
        try{
            PhoneAccount account=telecom.getPhoneAccount(h);
            if(account!=null && account.getLabel()!=null)return prefix+" · "+account.getLabel();
        }catch(RuntimeException ignored){}
        return prefix;
    }
    boolean valid(Plan p){
        if(p.number.isEmpty()||!p.number.equals(Plan.normalize(p.number))||!p.ext.matches("[0-9]{0,12}"))return false;
        try{
            if(Build.VERSION.SDK_INT<29||!voice())return !PhoneNumberUtils.isEmergencyNumber(p.number);
            return !c.getSystemService(TelephonyManager.class).isEmergencyNumber(p.number);
        }
        catch(RuntimeException e){return false;}
    }
    PendingIntent due(Plan p){
        return PendingIntent.getBroadcast(c,p.id,new Intent(c,Receiver.class).setAction("due")
            .putExtra("id",p.id).putExtra("due",p.due),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_CANCEL_CURRENT);
    }
    boolean arm(Plan p){
        if(!p.enabled||p.due<=0||!exact())return false;
        try{
            PendingIntent show=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),FLAGS);
            alarms.setAlarmClock(new AlarmManager.AlarmClockInfo(p.due,show),due(p));
            return true;
        }
        catch(RuntimeException e){return false;}
    }
    void cancel(int id){
        PendingIntent pi=PendingIntent.getBroadcast(c,id,new Intent(c,Receiver.class).setAction("due"),
                PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_NO_CREATE);
        if(pi!=null){alarms.cancel(pi);pi.cancel();}
        PendingIntent timer=PendingIntent.getBroadcast(c,id,new Intent(c,Receiver.class).setAction("timer"),
            PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_NO_CREATE);
        if(timer!=null){alarms.cancel(timer);timer.cancel();}
        nm.cancel("retry",id);nm.cancel(id);store.prefs.edit().remove("pending"+id).commit();
    }
    void restore(){
        long now=System.currentTimeMillis();
        for(Plan p:store.list()){
            if(p.follow(ZoneId.systemDefault())||!store.prefs.getString("plan"+p.id,"").contains("\"lastZone\""))store.save(p);
            if(!p.enabled)continue;
            if(p.due<now-90000&&p.unit==Plan.WAKE)stop(p.id,p.due,"Missed retry window");
            else if(p.due<now-90000)finish(p,"Missed while unavailable",true);
            else if(arm(p)&&p.retrying())retryNotice(p);
        }
    }
    void stop(int id,long stamp,String reason){
        Plan p=store.get(id);
        if(p==null||!p.enabled||p.due!=stamp||(p.unit!=Plan.WAKE&&p.unit!=Plan.MINUTE))return;
        cancel(id);
        if(!p.number.isEmpty())store.log(p,reason,false);
        if(p.unit==Plan.WAKE){
            p.skipSession(System.currentTimeMillis(),p.zone());
            if(!p.enabled)store.remove(id);
            else if(!store.save(p)||!arm(p)){p.enabled=false;store.save(p);}
        }else{p.enabled=false;p.dialedAt=0;store.save(p);}
        if(!p.number.isEmpty())notice(p,reason,p.name()+(p.enabled?" · Future dates kept":""),false,false);
        store.prefs.edit().putLong("testAt",System.currentTimeMillis()).apply();
    }
    void retryNotice(Plan p){
        if(!notifications())return;
        try{
            NotificationChannel channel=new NotificationChannel("retries","Upcoming retries",NotificationManager.IMPORTANCE_DEFAULT);
            channel.setSound(null,null);channel.enableVibration(false);nm.createNotificationChannel(channel);
            Intent i=new Intent(c,Receiver.class).setAction("stop").putExtra("id",p.id).putExtra("stamp",p.due)
                .setData(Uri.parse("callscheduler://stop/"+p.id+"/"+p.due));
            String at=android.text.format.DateFormat.getTimeFormat(c).format(new Date(p.due));
            String info="Next at "+at+(p.limit==0?"":" · "+(p.limit-p.used)+" left");
            Notification n=new Notification.Builder(c,"retries").setSmallIcon(R.drawable.notice)
                    .setContentTitle(privateMode()?"Scheduled retries":p.name()).setContentText(info).setOngoing(true).setOnlyAlertOnce(true)
                    .setVisibility(Notification.VISIBILITY_PRIVATE)
                    .setContentIntent(PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),FLAGS))
                    .addAction(new Notification.Action.Builder(null,p.unit==Plan.WAKE?"Stop retries":"Pause repeats",
                      PendingIntent.getBroadcast(c,p.id,i,FLAGS)).build()).build();
            nm.notify("retry",p.id,n);
        }catch(RuntimeException ignored){}
    }
    void finish(Plan p,String status,boolean error){
        if(p.unit==Plan.WAKE){
            if(p.session==0)p.session=p.due;
            if(p.used+1>=p.limit)status+=" · Routine complete";
            else if(!Plan.local(p.retryAt(System.currentTimeMillis()),p.zone()).toLocalDate().equals(Plan.local(p.due,p.zone()).toLocalDate()))status+=" · Stopped before midnight";
            else if(System.currentTimeMillis()>p.due+1000L)status+=" · Late, gap preserved";
        }
        if(!p.number.isEmpty())store.log(p,status,error);
        p.result=status;
        p.advance(System.currentTimeMillis(),p.zone());
        if(p.due==0){store.remove(p.id);nm.cancel("retry",p.id);}
        else if(!store.save(p)||!arm(p)){
            p.enabled=false;store.save(p);notice(p,"Repeat paused","Check Alarms & reminders access.",false,true);
        }
        if(p.retrying()||p.enabled&&p.auto&&p.unit==Plan.MINUTE&&p.dialedAt>0)retryNotice(p);
        else nm.cancel("retry",p.id);
        if(error)notice(p,"Call skipped",status,false,true);
    }
    boolean quiet(long stamp){
        if(!store.prefs.getBoolean("quiet",false))return false;
        java.time.LocalTime t=Plan.local(stamp,ZoneId.systemDefault()).toLocalTime();
        return SchedulePolicy.quiet(t.getHour()*60+t.getMinute(),store.prefs.getInt("from",1320),store.prefs.getInt("to",420));
    }
    void fire(int id,long stamp){
        Plan p=store.get(id);long now=System.currentTimeMillis();
        if(p==null||!p.enabled||p.due!=stamp)return;
        if(stamp>now+1000){arm(p);return;}
        if(now-stamp>90000){if(p.unit==Plan.WAKE)stop(id,stamp,"Missed retry window");else finish(p,"Too late to dial safely",true);return;}
        if(p.skipped(stamp,p.zone())){stop(id,stamp,"Exception date");return;}
        if(p.auto&&(quiet(stamp)||quiet(now))){
            if(p.unit==Plan.WAKE)stop(id,stamp,"Quiet hours · retries skipped");
            else finish(p,"Quiet hours · skipped",false);
            return;
        }
        if(p.auto&&p.unit==Plan.WAKE){
            try{
                if(!phone()||!notifications()){stop(id,stamp,"Check app permissions");return;}
                if(busy()){stop(id,stamp,"Call in progress · retries stopped");return;}
            }catch(RuntimeException ex){stop(id,stamp,"Couldn’t verify call state");return;}
        }
        if(p.checkConnection()){
            int status=connection(p);
            if(status!=0){stop(id,stamp,status>0?"Connected · retries stopped":"Couldn’t confirm missed call · stopped");return;}
        }
        // Consume this occurrence durably before any external call request.
        p.enabled=false;
        if(!store.save(p))return;
        if(!p.auto){
            if(p.number.isEmpty()){
                notice(p,p.title+(p.limit==2?" · "+(p.used+1)+" of 2":""),p.note,false,true);
                finish(p,"Test reminder",false);
                store.prefs.edit().putLong("testAt",now).commit();
                return;
            }
            if(notice(p,p.name(),p.note.isEmpty()?"Call reminder":p.note,true,false))finish(p,"Reminder sent",false);
            else finish(p,"Notifications disabled",true);
            return;
        }
        if(!phone()){finish(p,"Phone permission needed",true);return;}
        try{
            if(busy()){
                if(p.conflict==1 && p.deferrals<3){
                    long later=now+300000;
                    if(p.until==0||Plan.local(later,p.zone()).toLocalDate().toEpochDay()<=p.until){
                        p.due=later;p.deferrals++;p.enabled=true;
                        if(store.save(p)&&arm(p)){store.log(p,"Busy · snoozed 5 min",false);return;}
                    }
                }
                if(p.conflict!=0&&notice(p,p.name(),"Already on a call. Call when free.",true,false)){
                    finish(p,"Busy · reminder sent",false);return;
                }
                finish(p,"Another call was active",true);return;
            }
            String reason=dial(p);
            finish(p,reason==null?"Dial requested":reason,reason!=null);
        }catch(RuntimeException e){finish(p,"Android blocked the request",true);}
    }
    boolean privateMode(){return store.prefs.getBoolean("privacy",false)||store.prefs.getBoolean("locked",false);}
    String countNow(Plan shown,Plan once){
        Plan p=store.get(shown.id);
        if(p==null||!Store.encode(p).equals(Store.encode(shown))||!p.canCount(System.currentTimeMillis()))
            return "Schedule changed. Check the next call.";
        if(!once.number.equals(p.number)||once.auto!=p.auto||!once.ext.equals(p.ext))return "Review the schedule first";
        if(!exact()||!notifications())return "Check alarm and notification access";
        String error=null;
        try{
            once.id=store.newId();
            if(once.auto)error=dial(once);
            else if(!notice(once,once.name(),once.note.isEmpty()?"Call reminder":once.note,true,false))error="Check notification settings";
        }catch(RuntimeException e){error="Android blocked the request";}
        if(error!=null)return error;
        p.dialedAt=once.dialedAt;
        finish(p,once.auto?"Early · Dial requested":"Early · Reminder sent",false);
        return null;
    }
    String runNow(Plan once){
        once.id=store.newId();
        once.anchor=once.due=System.currentTimeMillis();
        String error=null;
        try{
            if(once.auto)error=dial(once);
            else if(!notice(once,once.name(),once.note.isEmpty()?"Call reminder":once.note,true,false))
                error="Check notification settings";
        }catch(RuntimeException e){error="Android blocked the request";}
        store.log(once,"Run now · "+(error!=null?error:once.auto?"Dial requested":"Reminder sent"),error!=null);
        return error;
    }
    boolean busy(){
        long delta=SystemClock.elapsedRealtime()-store.prefs.getLong("lastDial",-20000L);
        if(c.checkSelfPermission(Manifest.permission.READ_PHONE_STATE)!=PERMISSION_GRANTED)return true;
        return telecom.isInCall() || (delta>=0&&delta<10000);
    }
    String dial(Plan p){
        if(!phone())return "Phone permission needed";
        if(!valid(p))return "Number unavailable or restricted";
        if(busy())return "Another call was active";
        Bundle b=new Bundle();
        b.putBoolean(TelecomManager.EXTRA_START_CALL_WITH_SPEAKERPHONE,p.speaker);
        if(!p.account.isEmpty()){
            PhoneAccountHandle selected=null;
            for(PhoneAccountHandle h:accounts())if(key(h).equals(p.account))selected=h;
            if(selected==null)return "Selected SIM unavailable";
            b.putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE,selected);
        }
        long dialTime=System.currentTimeMillis();
        if(c.checkSelfPermission(Manifest.permission.CALL_PHONE)!=PERMISSION_GRANTED)return "Phone permission needed";
        telecom.placeCall(Uri.fromParts("tel",p.number+(p.ext.isEmpty()?"":",,"+p.ext),null),b);
        p.dialedAt=dialTime;
        store.prefs.edit().putLong("lastDial",SystemClock.elapsedRealtime()).commit();
        if(p.unit!=Plan.WAKE||!p.note.isEmpty())notice(p,p.name(),p.note.isEmpty()?"Call requested":p.note,false,false);
        if(p.timer>0&&exact()){
            try{
                Intent i=new Intent(c,Receiver.class).setAction("timer").putExtra("id",p.id);
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,System.currentTimeMillis()+p.timer*1000L,
                    PendingIntent.getBroadcast(c,p.id,i,FLAGS));
            }catch(RuntimeException ignored){}
        }
        return null;
    }
    void timer(Intent i){
        Plan p=new Plan();p.id=-i.getIntExtra("id",0);
        notice(p,"Call timer","Your timer has finished.",false,true);
    }
    PendingIntent action(Plan p,String action,long token){
        return PendingIntent.getBroadcast(c,p.id,new Intent(c,Receiver.class).setAction(action)
                .setData(Uri.parse("callscheduler://event/"+token+"/"+p.id)).putExtra("id",p.id)
                .putExtra("token",token).putExtra("snapshot",Store.encode(p)),FLAGS);
    }
    void respond(Intent i){
        if(store.prefs.getBoolean("locked",false))return;
        Plan p=Store.decode(i.getStringExtra("snapshot"));if(p==null)return;
        String key="pending"+p.id;long token=i.getLongExtra("token",0);
        if(token==0||store.prefs.getLong(key,0)!=token)return;
        store.prefs.edit().remove(key).commit();nm.cancel(p.id);
        if("later".equals(i.getAction())){
            p.id=store.newId();p.enabled=true;p.auto=false;p.unit=0;p.skipped.clear();p.gradual=false;p.stopConnected=false;p.used=p.limit=0;p.until=0;
            p.movedFrom=p.session=0;p.due=p.anchor=System.currentTimeMillis()+300000;
            if(store.save(p)&&arm(p))store.log(p,"Snoozed 5 min",false);
            else{store.remove(p.id);notice(p,"Couldn’t snooze","Allow Alarms & reminders.",false,true);}
        }else{
            String reason;
            try{reason=dial(p);}catch(RuntimeException e){reason="Android blocked the call";}
            store.log(p,reason==null?"Dial requested":reason,reason!=null);
            if(reason!=null)notice(p,"Call skipped",reason,false,true);
        }
    }
    boolean notice(Plan p,String title,String body,boolean reminder,boolean alert){
        if(!notifications())return false;
        try{
            if(privateMode()){
                title="Call Scheduler";
                body=reminder?"Reminder ready":alert?"Open the app for details":"Activity updated";
            }
            boolean sound=alert||(reminder&&p.sound),vibrate=alert||(reminder&&p.vibrate);
            String channel=(alert||reminder)?"reminder"+(sound?"S":"")+(vibrate?"V":""):"notes";
            NotificationChannel nc=new NotificationChannel(channel,(alert||reminder)?
                (sound?(vibrate?"Sound and vibration":"Sound only"):(vibrate?"Vibration only":"Quiet reminders")):"Call notes",
                (sound||vibrate)?NotificationManager.IMPORTANCE_HIGH:NotificationManager.IMPORTANCE_LOW);
            nc.enableVibration(vibrate);if(!sound)nc.setSound(null,null);
            nm.createNotificationChannel(nc);
            if(nm.getNotificationChannel(channel).getImportance()==NotificationManager.IMPORTANCE_NONE)return false;
            Notification.Builder n=new Notification.Builder(c,channel).setSmallIcon(R.drawable.notice)
                .setContentTitle(title).setContentText(body).setStyle(new Notification.BigTextStyle().bigText(body))
                .setVisibility(Notification.VISIBILITY_PRIVATE).setAutoCancel(true)
                .setContentIntent(PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),FLAGS));
            if(reminder&&!store.prefs.getBoolean("locked",false)){
                long token=System.currentTimeMillis();store.prefs.edit().putLong("pending"+p.id,token).commit();
                if(voice()&&phone()&&Build.VERSION.SDK_INT>=31){
                    n.addAction(new Notification.Action.Builder(null,"Call now",action(p,"call",token)).setAuthenticationRequired(true).build());
                }else if(voice()){
                    Intent dialer=new Intent(Intent.ACTION_DIAL,Uri.fromParts("tel",p.number,null));
                    n.addAction(new Notification.Action.Builder(null,"Open dialer",PendingIntent.getActivity(c,p.id,dialer,FLAGS)).build());
                }
                n.addAction(new Notification.Action.Builder(null,"Snooze 5 min",action(p,"later",token)).build());
            }else n.setTimeoutAfter(alert?300000:3600000);
            nm.notify(p.id,n.build());return true;
        }catch(RuntimeException e){return false;}
    }
}
