package com.wrakeeb.callscheduler;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.widget.RemoteViews;
import java.util.*;

public final class ScheduleWidget extends AppWidgetProvider {
    public void onUpdate(Context c,AppWidgetManager manager,int[] ids){refresh(c);}
    static void refresh(Context c){
        try{
            AppWidgetManager m=AppWidgetManager.getInstance(c);
            ComponentName provider=new ComponentName(c,ScheduleWidget.class);
            if(m==null||m.getAppWidgetIds(provider).length==0)return;
            RemoteViews views=new RemoteViews(c.getPackageName(),R.layout.schedule_widget);
            Store store=new Store(c);
            Plan next=null;
            for(Plan p:store.list())if(p.enabled&&!p.number.isEmpty()){
                if(next==null||p.retrying())next=p;
                if(p.retrying())break;
            }
            PendingIntent open=PendingIntent.getActivity(c,41,new Intent(c,MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),Engine.FLAGS);
            views.setOnClickPendingIntent(R.id.widget,open);
            views.setOnClickPendingIntent(R.id.control,open);
            views.setTextViewText(R.id.label,"Call Scheduler");
            views.setTextViewText(R.id.control,"Open schedules  ›");
            views.setTextViewText(R.id.when,"All clear");
            if(next!=null){
                String label=next.retrying()?"Attempt "+(next.used+1)+" of "+next.limit:next.auto?"Next call":"Next reminder";
                if(!store.prefs.getBoolean("privacy",false))label+="  ·  "+next.name();
                views.setTextViewText(R.id.label,label);
                views.setTextViewText(R.id.when,android.text.format.DateFormat.format("MMM d",next.due)+"  ·  "+
                    android.text.format.DateFormat.getTimeFormat(c).format(new Date(next.due)));
                Intent i=new Intent(c,Receiver.class).setAction(next.retrying()?"stop":"pause")
                    .setData(Uri.parse("callscheduler://widget/"+next.id+"/"+next.due))
                    .putExtra("id",next.id).putExtra("stamp",next.due);
                views.setTextViewText(R.id.control,next.retrying()?"Stop retries":"Pause schedule");
                views.setOnClickPendingIntent(R.id.control,PendingIntent.getBroadcast(c,next.id,i,Engine.FLAGS));
            }
            m.updateAppWidget(provider,views);
        }catch(RuntimeException ignored){}
    }
}
