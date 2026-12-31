package expandedui;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CoreUITabId;
import com.fs.starfarer.api.campaign.listeners.CoreUITabListener;
import com.fs.starfarer.ui.newui.oOOo;
import com.fs.starfarer.campaign.command.F;

final class BlueprintTabs implements CoreUITabListener {
    private final BlueprintRows rows;
    BlueprintTabs() throws ReflectiveOperationException {
        rows=new BlueprintRows(Class.forName("com.fs.starfarer.campaign.command.if"));
    }

    public void reportAboutToOpenCoreTab(CoreUITabId id,Object param) {}
    public void reportOpenedCoreTab(CoreUITabId id,Object param) {
        if (id!=CoreUITabId.OUTPOSTS) return;
        try {
            var core=Global.getSector().getCampaignUI().getCore2();
            if (!(core instanceof oOOo ui) || !(ui.getCurrentTab() instanceof F panel)) return;
            int count=BlueprintRows.count(Global.getSettings().getScreenHeight(),oOOo.MAX_INTEL_HEIGHT);
            if (count<=BlueprintRows.STOCK) return;
            for (var entry:panel.getButtonToTab().entrySet()) {
                var button=entry.getKey();
                var original=button.getListener();
                if (original!=panel || entry.getValue()==null) continue;
                String name=entry.getValue().getClass().getName();
                if (name.equals("com.fs.starfarer.campaign.command.if")) {
                    button.setListener((a,b)->rows.during(count,()->original.actionPerformed(a,b)));
                }
            }
        } catch (Throwable error) { BlueprintRows.warn(error); }
    }
}
