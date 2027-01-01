package expandedui;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CoreUITabId;
import com.fs.starfarer.campaign.command.OutpostListPanel;
import com.fs.starfarer.ui.U;
import com.fs.starfarer.ui.newui.oOOo;
import java.util.Arrays;

/** Only installed when native shared limits must differ between tabs. */
final class PanelButtons implements EveryFrameScript {
    private final Limits limits;
    private final PanelSettings settings;
    private final boolean intel,command,cargo;
    private int delay;
    private boolean failed;

    PanelButtons(Limits limits,PanelSettings settings) {
        this.limits=limits;
        this.settings=settings;
        intel=!Arrays.equals(settings.rest,settings.intel);
        command=!Arrays.equals(settings.rest,settings.command);
        cargo=!Arrays.equals(settings.rest,settings.cargo);
    }

    public boolean runWhilePaused(){ return true; }
    public boolean isDone(){ return failed; }
    public void advance(float amount) {
        // RC10 has no button-replacement event. Check only the affected slots,
        // including while paused, without retaining any screen or button here.
        if(delay>0){ delay--; return; }
        try {
            var campaign=Global.getSector().getCampaignUI();
            if (campaign==null || !(campaign.getCore2() instanceof oOOo ui) || ui.getButtons()==null) return;
            boolean ready=true;
            if(intel) ready &= bind(ui,CoreUITabId.INTEL,settings.intel);
            if(command) ready &= bind(ui,CoreUITabId.OUTPOSTS,settings.command);
            if(cargo) ready &= bind(ui,CoreUITabId.CARGO,settings.cargo);
            delay=ready?29:4;
        } catch (RuntimeException | LinkageError error) {
            failed=true;
            Global.getLogger(Plugin.class).warn("Using shared panel settings",error);
        }
    }

    private boolean bind(oOOo ui,CoreUITabId id,float[] plan) {
        var button=ui.getButtons().getButton(id);
        if (button==null) return false;
        U original=button.getListener();
        if (original==null) return false;
        if (!(original instanceof Handler)) button.setListener(new Handler(ui,id,original,plan));
        return true;
    }

    private final class Handler implements U {
        private final oOOo ui;
        private final CoreUITabId id;
        private final U original;
        private final float[] plan;

        Handler(oOOo ui,CoreUITabId id,U original,float[] plan) {
            this.ui=ui;
            this.id=id;
            this.original=original;
            this.plan=plan;
        }

        public void actionPerformed(Object a,Object b) {
            // A colony row opens through Cargo before RC10 assigns getOther().
            if (id==CoreUITabId.CARGO && (a instanceof OutpostListPanel.Oo || ui.getOther()!=null))
                original.actionPerformed(a,b);
            else limits.during(plan,()->original.actionPerformed(a,b));
        }
    }
}
