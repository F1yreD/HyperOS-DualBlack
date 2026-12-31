package local.clock.dualblack;

final class Rule {
    static final int BLACK=0xff000000;
    static boolean target(String path) {
        if (path.contains("bouncer") || path.contains("password") || path.contains("keyguard_pin")
            || path.contains("keyguard_security") || path.contains("sim_pin") || path.contains("sim_puk")
            || path.contains("aod") || path.contains("alwayson") || path.contains("doze")
            || path.contains("quicksettings") || path.contains("controlcenter")
            || path.contains("qs_panel") || path.contains("remoteinput")) return false;
        return path.contains("keyguard") || path.contains("lockscreen") || path.contains("lock_screen")
            || path.contains("miuidualclock") || path.contains("local_time_layout")
            || path.contains("resident_time_layout") || path.contains("carrier_text")
            || path.contains("battery_percentage") || path.contains("indication_text")
            || path.contains("notificationrow") || path.contains("notification_row")
            || path.contains("notificationcontentview") || path.contains("media_control")
            || path.contains("statusbarclock") || path.contains("statusbar.views.miuiclock");
    }
    static String city(String zone, boolean first) {
        if ("Asia/Shanghai".equals(zone)) return "北京";
        if ("America/Los_Angeles".equals(zone)) return "洛杉矶";
        if ("America/New_York".equals(zone)) return "纽约";
        if ("Asia/Tokyo".equals(zone)) return "东京";
        if ("Europe/London".equals(zone)) return "伦敦";
        return first ? "本地" : "常驻地";
    }
}
