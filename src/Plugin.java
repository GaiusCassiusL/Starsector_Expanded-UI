package expandedui;

import com.fs.starfarer.api.*;
import java.lang.invoke.*;
import java.util.Arrays;
import org.json.JSONObject;

public final class Plugin extends BaseModPlugin {
    private static final String ID="expanded_ui";
    private Limits limits;
    private boolean rowsEnabled;
    private JSONObject config;
    private float width,height;

    @Override public void onApplicationLoad() { refresh(); }
    @Override public void onGameLoad(boolean newGame) {
        refresh();
        if (!rowsEnabled || Global.getSector()==null) return;
        try {
            var manager=Global.getSector().getListenerManager();
            if (!manager.hasListenerOfClass(BlueprintTabs.class)) manager.addListener(new BlueprintTabs(),true);
        } catch (Throwable error) { BlueprintRows.warn(error); }
    }

    private void refresh() {
        try {
            SettingsAPI s=Global.getSettings();
            String version=s.getVersionString();
            if (!"Starsector 0.98.5a-RC10".equals(version) && !"0.98.5a-RC10".equals(version)) return;
            if (config==null) {
                JSONObject j=s.loadJSON("data/config/expanded_ui.json",ID);
                if (j.getBoolean("useLunaSettings") && s.getModManager().isModEnabled("lunalib")) {
                    var get=MethodHandles.publicLookup().findStatic(
                        s.getScriptClassLoader().loadClass("lunalib.lunaSettings.LunaSettings"),
                        "getBoolean",MethodType.methodType(Boolean.class,String.class,String.class));
                    j=new JSONObject(j.toString());
                    String[] flags={"enabled","expandCommand","expandCargo","expandRefit"};
                    int i=0;
                    for (String name:new String[]{"enable","command","cargo","refit"}) {
                        Boolean value=(Boolean)get.invokeExact(ID,"eui_"+name);
                        if (Boolean.FALSE.equals(value)) j.put(flags[i],false);
                        i++;
                    }
                }
                config=j;
            }
            if (!config.getBoolean("enabled") || config.getBoolean("vanillaFallback")) return;
            float w=s.getScreenWidth(),h=s.getScreenHeight();
            if (limits!=null && w==width && h==height) return;
            boolean diagnostics=config.getBoolean("diagnostics");
            float[] plan=Limits.plan(config,w,h);
            if (limits==null) limits=new Limits(Class.forName("com.fs.starfarer.ui.newui.oOOo"));
            rowsEnabled=false;
            limits.apply(plan);
            rowsEnabled=config.optBoolean("expandBlueprintRows",true) && BlueprintRows.count(h,plan[1])>14;
            width=w;
            height=h;
            if (diagnostics)
                Global.getLogger(Plugin.class).info("Expanded UI "+w+" x "+h+" caps "+Arrays.toString(plan));
        } catch (Throwable ex) {
            if (ex instanceof VirtualMachineError fatal) throw fatal;
            if (ex instanceof ThreadDeath death) throw death;
            Global.getLogger(Plugin.class).warn("Expanded UI skipped",ex);
        }
    }
}
