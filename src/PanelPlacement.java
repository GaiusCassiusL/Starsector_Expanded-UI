package expandedui;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CoreUITabId;
import com.fs.starfarer.api.campaign.listeners.CoreUITabListener;
import com.fs.starfarer.ui.newui.oOOo;

/** RC10 centers full tabs above its navigation bar. Fit child content within that area. */
final class PanelPlacement implements CoreUITabListener {
    private final PanelSettings panels;

    PanelPlacement(PanelSettings panels) { this.panels=panels; }
    public void reportAboutToOpenCoreTab(CoreUITabId id,Object param) {}
    public void reportOpenedCoreTab(CoreUITabId id,Object param) {
        if (id!=CoreUITabId.INTEL && id!=CoreUITabId.CARGO && id!=CoreUITabId.OUTPOSTS) return;
        try {
            if (!(Global.getSector().getCampaignUI().getCore2() instanceof oOOo ui)) return;
            if (id==CoreUITabId.OUTPOSTS && panels.centerCommand &&
                    ui.getCurrentTab() instanceof com.fs.starfarer.campaign.command.F command)
                centerCommand(command);
            if (id==CoreUITabId.INTEL && panels.centerPlanets &&
                    ui.getCurrentTab() instanceof com.fs.starfarer.campaign.comms.F intel) {
                var planets=intel.getPlanetsPanel();
                if (planets==null || planets.getPlanetList2()!=null) return;
                var p=planets.getPosition();
                float w=ui.computePanelWidth(true), h=ui.computePanelHeight(true);
                float stockW=w>1600?Math.min(1600,w-100):w;
                float stockH=h>980?Math.min(980,h-100*h/w):h;
                float dx=Math.max(0,intel.getWidth()-stockW);
                float dy=Math.max(0,intel.getHeight()-stockH);
                if (dx+dy>0 && p.getWidth()>dx && p.getHeight()>dy && p.getWidth()==intel.getWidth())
                    p.setSize(p.getWidth()-dx,p.getHeight()-dy).inBL(Math.round(dx/2),Math.round(dy/2));
            }
            if (id==CoreUITabId.CARGO && panels.centerCargo && ui.getCurrentTab()!=null) {
                var panel=ui.getCurrentTab().getParent();
                if (panel==null || !panel.getClass().getName().equals("com.fs.starfarer.ui.newui.M")) return;
                var p=panel.getPosition();
                if (p.getWidth()<=Limits.BASE[2]+2 || ui.getLogistics()==null) return;
                // RC10 anchors the fixed colony overview to the right of the trade grid.
                // Preserve its native overhang and leave the trading rows untouched.
                if (ui.getCurrentTab() instanceof com.fs.starfarer.coreui.intnew cargo) {
                    var trade=cargo.getTradePanel();
                    if (trade!=null && trade.getOutpostPanelParams()!=null) {
                        for (var child:trade.getChildrenCopy2()) {
                            if (!(child instanceof com.fs.starfarer.campaign.ui.marketinfo.Objectsuper)) continue;
                            var info=child.getPosition();
                            float extra=trade.getWidth()-Limits.BASE[2];
                            if (extra>0 && info.getWidth()>=trade.getWidth())
                                info.setXAlignOffset(trade.getWidth()-info.getWidth()-Math.round(extra/2));
                        }
                    }
                }
                var side=ui.getLogistics().getPosition();
                // The logistics sidebar slides in from off screen. Its final RC10 inset is 12.
                float left=12+side.getWidth();
                float gap=(ui.getWidth()-left-p.getWidth())/2;
                if (left>0 && gap>=0) p.inBL(Math.round(left+gap),p.getY()-ui.getPosition().getY());
            }
        } catch (RuntimeException | LinkageError error) {
            Global.getLogger(Plugin.class).warn("Could not align native panel",error);
        }
    }

    // Only move native RC10 content. Leave the Command header, background and
    // any third-party tabs at their full width.
    private static void centerCommand(com.fs.starfarer.campaign.command.F command) {
        for (var tab:command.getButtonToTab().values()) {
            if (tab==null || tab.getWidth()<=Limits.BASE[0]) continue;
            String name=tab.getClass().getName();
            var p=tab.getPosition();
            if (name.equals("com.fs.starfarer.campaign.command.OutpostListPanel") ||
                name.equals("com.fs.starfarer.campaign.command.IntelIncomePanel")) {
                // Move only root anchors. Attached buttons and labels follow
                // their respective tables without rebuilding any rows.
                var parts=tab.getChildrenCopy2();
                float start=p.getWidth(),edge=0;
                for(var part:parts) {
                    var q=part.getPosition();
                    start=Math.min(start,q.getX()-p.getX());
                    edge=Math.max(edge,q.getX()-p.getX()+q.getWidth());
                }
                float offset=Math.round((p.getWidth()-edge-start)/2);
                if (start<0 || edge<=start || offset<=0) continue;
                for(var part:parts) {
                    var q=part.getPosition();
                    if (q.getParent()==p)
                        q.inBL(q.getX()-p.getX()+offset,q.getY()-p.getY());
                }
            } else if (name.equals("com.fs.starfarer.campaign.command.if") ||
                       name.equals("com.fs.starfarer.campaign.command.CustomProductionPanel")) {
                // RC10 places a 308-wide sidebar beside an 812-wide browser
                // with a 20-pixel gap and a further 10 pixels of padding.
                float offset=Math.round((p.getWidth()-1140)/2);
                p.setWidth(1150);
                p.inBL(offset,0);
            }
        }
    }
}
