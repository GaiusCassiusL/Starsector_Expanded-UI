package expandedui;

import org.json.JSONObject;
import java.util.Arrays;

/** Native Command/Intel and Cargo/market pairs share fields. Use a scoped
 * override for the campaign buttons only when the two preferences differ. */
final class PanelSettings {
    final float[] rest,command,intel,cargo;

    PanelSettings(JSONObject j,float w,float h) throws Exception {
        float[] shared=Limits.plan(j,w,h);
        JSONObject flags=new JSONObject(j.toString());
        for (String key:new String[]{"expandCommand","expandIntel","expandMarkets","expandCargo"})
            flags.put(key,true);
        float[] full=Limits.plan(flags,w,h);
        rest=shared.clone();
        setPair(rest,2,j.getBoolean("expandMarkets")?full:Limits.BASE);
        command=rest.clone();
        intel=rest.clone();
        cargo=rest.clone();
        if (j.getBoolean("expandCommand")) setPair(command,0,full);
        if (j.getBoolean("expandIntel")) setPair(intel,0,full);
        setPair(cargo,2,j.getBoolean("expandCargo")?full:Limits.BASE);
        centerCommand=command[0]>Limits.BASE[0];
        centerPlanets=!j.optBoolean("expandPlanets",false) && (intel[0]>Limits.BASE[0] || intel[1]>Limits.BASE[1]);
        centerCargo=cargo[2]>Limits.BASE[2] || rest[2]>Limits.BASE[2];
    }

    final boolean centerCommand,centerPlanets,centerCargo;

    private static void setPair(float[] target,int offset,float[] from) {
        System.arraycopy(from,offset,target,offset,2);
    }
    boolean split() {
        return !Arrays.equals(rest,command) || !Arrays.equals(rest,intel) || !Arrays.equals(rest,cargo);
    }
}
