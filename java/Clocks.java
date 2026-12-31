package local.clock.dualblack;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.widget.RemoteViews;
import java.util.TimeZone;
import java.time.ZoneId;

public final class Clocks extends AppWidgetProvider {
    private static void clock(RemoteViews r,int id,String zone,String fmt) {
        r.setCharSequence(id,"setFormat12Hour",fmt);
        r.setCharSequence(id,"setFormat24Hour",fmt);
        r.setString(id,"setTimeZone",zone);
    }
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids) {
        if(ids==null || ids.length==0) return;
        String first=TimeZone.getDefault().getID(), second="Asia/Shanghai";
        try {
            String value=Settings.System.getString(c.getContentResolver(),"resident_timezone");
            if(value!=null) second=ZoneId.of(value).getId();
        } catch(RuntimeException ignored) {}
        RemoteViews r=new RemoteViews(c.getPackageName(),R.layout.dual);
        r.setTextViewText(R.id.local_city,Rule.city(first,true));
        r.setTextViewText(R.id.resident_city,Rule.city(second,false));
        clock(r,R.id.local_time,null,"HH:mm");
        clock(r,R.id.resident_time,second,"HH:mm");
        clock(r,R.id.local_date,null,"M月d日 E");
        clock(r,R.id.resident_date,second,"M月d日 E");
        m.updateAppWidget(ids,r);
    }
    @Override public void onReceive(Context c,Intent i) {
        super.onReceive(c,i);
        if(Intent.ACTION_TIMEZONE_CHANGED.equals(i.getAction()) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction())) {
            AppWidgetManager m=AppWidgetManager.getInstance(c);
            onUpdate(c,m,m.getAppWidgetIds(new ComponentName(c,Clocks.class)));
        }
    }
}
