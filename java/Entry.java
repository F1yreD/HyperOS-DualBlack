package local.clock.dualblack;
import android.app.KeyguardManager;
import android.content.Context;
import android.graphics.Canvas;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewParent;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.util.Locale;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public final class Entry implements IXposedHookLoadPackage {
    private static final String UI="com.android.systemui";
    private static final String MARK="dualblack.original";
    private static int logs;
    private static long until;
    private static boolean locked;
    private static KeyguardManager keyguard;
    private static PowerManager power;
    @SuppressWarnings("deprecation")
    private static boolean active(Context c) {
        long now=SystemClock.uptimeMillis();
        if(now>=until) {
            if(keyguard==null) keyguard=(KeyguardManager)c.getSystemService(Context.KEYGUARD_SERVICE);
            if(power==null) power=(PowerManager)c.getSystemService(Context.POWER_SERVICE);
            locked=keyguard!=null && power!=null && power.isScreenOn() && keyguard.isKeyguardLocked();
            until=now+12;
        }
        return locked;
    }
    private static String id(View v) {
        if(v.getId()>0) try { return v.getResources().getResourceEntryName(v.getId()); }
        catch(RuntimeException ignored) {}
        return "";
    }
    private static boolean target(View v) {
        StringBuilder b=new StringBuilder();
        for(int i=0;i<14;i++) {
            b.append(v.getClass().getName()).append('/').append(id(v)).append(' ');
            ViewParent p=v.getParent();
            if(!(p instanceof View)) break;
            v=(View)p;
        }
        return Rule.target(b.toString().toLowerCase(Locale.ROOT));
    }
    private static final class Original {
        final int color;
        final boolean bold;
        Original(TextView v,Field f) throws IllegalAccessException {
            color=f.getInt(v); bold=v.getPaint().isFakeBoldText();
        }
    }
    @Override public void handleLoadPackage(LoadPackageParam p) {
        if(!UI.equals(p.packageName) || !UI.equals(p.processName)) return;
        try {
            final Field color=XposedHelpers.findField(TextView.class,"mCurTextColor");
            // Change only this draw pass. Never call setTextColor from onDraw.
            XposedHelpers.findAndHookMethod(TextView.class,"onDraw",Canvas.class,new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam param) {
                    try {
                        TextView v=(TextView)param.thisObject;
                        if(v instanceof android.widget.EditText || !active(v.getContext()) || !target(v)) return;
                        Original old=new Original(v,color);
                        param.setObjectExtra(MARK,old);
                        color.setInt(v,Rule.BLACK);
                        v.getPaint().setFakeBoldText(true);
                        if(logs<10) { logs++; XposedBridge.log("DualBlack: draw "+id(v)); }
                    } catch(Exception ignored) {}
                }
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    Original old=(Original)param.getObjectExtra(MARK);
                    if(old==null) return;
                    try {
                        TextView v=(TextView)param.thisObject;
                        color.setInt(v,old.color);
                        v.getPaint().setFakeBoldText(old.bold);
                        v.getPaint().setColor(old.color);
                    } catch(Exception ignored) {}
                }
            });
            XposedBridge.log("DualBlack 2.0 installed");
        } catch(LinkageError | RuntimeException e) { XposedBridge.log("DualBlack: "+e.getClass().getName()); }
    }
}
