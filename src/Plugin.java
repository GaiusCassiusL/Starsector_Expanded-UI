package expandedui;

import com.fs.starfarer.api.*;
import java.lang.invoke.*;
import java.util.Arrays;
import org.json.JSONObject;

public final class Plugin extends BaseModPlugin {
    private static final String ID="expanded_ui";
    private Limits limits;
    private boolean rowsEnabled;
    private PanelSettings panels;
    private JSONObject config;
    private float width,height;

    @Override public void onApplicationLoad() { refresh(); }
    @Override public void onGameLoad(boolean newGame) {
        refresh();
        if (panels==null || Global.getSector()==null) return;
        if (panels.split()) {
            try {
                if (!Global.getSector().hasTransientScript(PanelButtons.class))
                    Global.getSector().addTransientScript(new PanelButtons(limits,panels));
            }
            catch (LinkageError | RuntimeException ex) { Global.getLogger(Plugin.class).warn("Panel setup failed",ex); }
        }
        if (panels.centerCommand || panels.centerPlanets || panels.centerCargo) {
            try {
                var manager=Global.getSector().getListenerManager();
                if (!manager.hasListenerOfClass(PanelPlacement.class))
                    manager.addListener(new PanelPlacement(panels),true);
            } catch (LinkageError | RuntimeException ex) { Global.getLogger(Plugin.class).warn("Panel placement unavailable",ex); }
        }
        if (!rowsEnabled) return;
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
                    String[] flags={"enabled","expandCommand","expandIntel","expandPlanets","expandCargo","expandMarkets","expandRefit","expandBlueprintRows"};
                    int i=0;
                    for (String name:new String[]{"enable","command","intel","planets","inventory","markets","refitPanel","rows"}) {
                        Boolean value=(Boolean)get.invokeExact(ID,"eui_"+name);
                        if (value!=null && (i!=0 || !value)) j.put(flags[i],value.booleanValue());
                        i++;
                    }
                }
                config=j;
            }
            if (!config.getBoolean("enabled") || config.getBoolean("vanillaFallback")) return;
            float w=s.getScreenWidth(),h=s.getScreenHeight();
            if (limits!=null && w==width && h==height) return;
            boolean diagnostics=config.getBoolean("diagnostics");
            PanelSettings next=new PanelSettings(config,w,h);
            float[] plan=next.rest;
            if (limits==null) limits=new Limits(Class.forName("com.fs.starfarer.ui.newui.oOOo"));
            panels=null;
            rowsEnabled=false;
            limits.apply(plan);
            panels=next;
            rowsEnabled=config.optBoolean("expandBlueprintRows",false) && BlueprintRows.count(h,next.command[1])>14;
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
