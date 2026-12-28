package com.wrakeeb.callscheduler;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.widget.RemoteViews;
import java.util.*;

public final class ScheduleWidget extends AppWidgetProvider {
    public void onUpdate(Context c,AppWidgetManager manager,int[] ids){refresh(c);}
    @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,android.os.Bundle options){refresh(c);}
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
            boolean locked=store.prefs.getBoolean("locked",false);
            boolean hide=store.prefs.getBoolean("privacy",false)||locked;
            Intent add=new Intent(c,MainActivity.class).setAction("newReminder").setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            views.setOnClickPendingIntent(R.id.add,PendingIntent.getActivity(c,42,add,Engine.FLAGS));
            if(next!=null){
                String label=next.retrying()?"Attempt "+(next.used+1)+" of "+next.limit:next.auto?"Next call":"Next reminder";
                if(!hide)label+="  ·  "+next.name();
                views.setTextViewText(R.id.label,label);
                views.setTextViewText(R.id.when,android.text.format.DateFormat.format("MMM d",next.due)+"  ·  "+
                    android.text.format.DateFormat.getTimeFormat(c).format(new Date(next.due)));
                if(!locked){
                Intent i=new Intent(c,Receiver.class).setAction(next.retrying()?"stop":"pause")
                    .setData(Uri.parse("callscheduler://widget/"+next.id+"/"+next.due))
                    .putExtra("id",next.id).putExtra("stamp",next.due);
                views.setTextViewText(R.id.control,next.retrying()?"Stop retries":"Pause schedule");
                views.setOnClickPendingIntent(R.id.control,PendingIntent.getBroadcast(c,next.id,i,Engine.FLAGS));
            }
            }
            Plan second=null;
            for(Plan p:store.list())if(next!=null&&p.enabled&&p.id!=next.id&&!p.number.isEmpty()){second=p;break;}
            for(int id:m.getAppWidgetIds(provider)){
                boolean wide=m.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)>=260;
                boolean tall=m.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)>=150;
                views.setViewVisibility(R.id.detail,tall&&second!=null?0:8);
                if(second!=null)views.setTextViewText(R.id.detail,"Then · "+android.text.format.DateFormat.format("MMM d · HH:mm",second.due)+(hide?"":" · "+second.name()));
                views.setTextViewText(R.id.control,locked||next==null?(wide?"Open schedules":"Open"):next.retrying()?"Stop retries":wide?"Pause schedule":"Pause");
                m.updateAppWidget(id,views);
            }
        }catch(RuntimeException ignored){}
    }
}
