package com.wrakeeb.callscheduler;
import android.content.*;

public final class Receiver extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent i){
        Engine e=new Engine(c);
        switch(String.valueOf(i.getAction())){
            case "due": e.fire(i.getIntExtra("id",0),i.getLongExtra("due",0));break;
            case "call": case "later": e.respond(i);break;
            case "timer": e.timer(i);break;
            case "stop": e.stop(i.getIntExtra("id",0),i.getLongExtra("stamp",0),"Retries stopped");break;
            default: e.restore();
        }
    }
}
