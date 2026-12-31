package local.clock.dualblack;
public final class Test {
    public static void main(String[] args) {
        assert Rule.BLACK==0xff000000;
        for(String section:new String[]{"local","resident"})
            for(String field:new String[]{"time","date","city_name"})
                assert Rule.target(section+"_"+field+" "+section+"_time_layout miuidualclock");
        for(String id:new String[]{"carrier_text","battery_percentage_view","keyguard_indication_text_bottom","expandablenotificationrow","keyguard_signature_layer"})
            assert Rule.target(id);
        for(String id:new String[]{"keyguard_pin_view","keyguard_bouncer","keyguard_password","aod miuidualclock","quicksettings","launchericon","notificationrow remoteinput"})
            assert !Rule.target(id);
        assert Rule.city("America/Los_Angeles",true).equals("洛杉矶");
        assert Rule.city("Asia/Shanghai",false).equals("北京");
        System.out.println("DualBlack 2.0 rules passed");
    }
}
