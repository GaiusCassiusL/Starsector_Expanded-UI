package expandedui;

import java.lang.invoke.*;
import org.json.JSONObject;

final class Limits {
    static final float[] BASE = {1600,980,1004,850,1250,850};
    private final MethodHandle[] read = new MethodHandle[6], write = new MethodHandle[6];
    private float[] last = BASE;

    Limits(Class<?> type) throws ReflectiveOperationException {
        var lookup = MethodHandles.publicLookup();
        String[] groups = {"INTEL","CARGO","REFIT"};
        for (int i=0; i<6; i++) {
            String key = "MAX_" + groups[i/2] + (i%2==0 ? "_WIDTH" : "_HEIGHT");
            read[i] = lookup.findStaticGetter(type,key,float.class);
            write[i] = lookup.findStaticSetter(type,key,float.class);
        }
    }

    private static int number(JSONObject j,String key,int max) throws Exception {
        Object value = j.get(key);
        if (!(value instanceof Number n) || n.doubleValue()!=n.intValue()
                || n.intValue()<0 || n.intValue()>max) throw new IllegalArgumentException(key);
        return n.intValue();
    }

    static float[] plan(JSONObject j,float w,float h) throws Exception {
        if (!Float.isFinite(w+h) || w<=0 || h<=0) throw new IllegalArgumentException("screen");
        float[] result = BASE.clone();
        if (!j.getBoolean("enabled") || j.getBoolean("vanillaFallback")) return result;
        boolean[] active = {j.getBoolean("expandCommand") && j.getBoolean("expandIntel"),
                j.getBoolean("expandCargo") && j.getBoolean("expandMarkets"), j.getBoolean("expandRefit")};
        if (!j.getBoolean("ultrawide")) w=Math.min(w,h*16/9);
        for (int axis=0; axis<2; axis++) {
            String key = axis==0 ? "maximumWidth" : "maximumHeight";
            int limit = number(j,key,100000);
            if (!j.getBoolean("automaticSizing") && limit==0) continue;
            int margin = number(j,axis==0 ? "horizontalMargin":"verticalMargin",100000);
            int percent = number(j,key+"Percent",100);
            double size = (axis==0?w:h)-2.0*margin;
            float target = (float)Math.floor(size*percent/100);
            if (limit>0) target=Math.min(target,limit);
            for (int i=axis;i<6;i+=2)
                if (active[i/2]) result[i]=Math.max(BASE[i],target);
        }
        return result;
    }

    void apply(float[] next) throws Throwable {
        for (int i=0;i<6;i++)
            if ((float)read[i].invokeExact()!=last[i])
                throw new IllegalStateException("Another writer changed UI limits at index "+i);
        int i=0;
        try {
            for (;i<6;i++)
                if (last[i]!=next[i]) write[i].invokeExact(next[i]);
            last=next.clone();
        } catch (Throwable failure) {
            while (--i>=0) if (next[i]!=last[i]) write[i].invokeExact(last[i]);
            throw failure;
        }
    }
}
