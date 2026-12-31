package expandedui;
import java.nio.file.*;
import com.fs.starfarer.api.*;
import java.util.*;
import org.json.JSONObject;

public class Test {
    static volatile float sink;
    public static void main(String[] args) throws Throwable {
        JSONObject j=new JSONObject(Files.readString(Path.of("ExpandedUI/data/config/expanded_ui.json")));
        assert BlueprintRows.count(1080,1038)==20;
        assert BlueprintRows.count(768,980)==14;
        assert BlueprintRows.count(2160,980)==14;
        assert BlueprintRows.count(5120,5000)==60;
        int count=0;
        for(int[] dim:new int[][]{{1920,1080},{1920,1200},{2560,1440},{2560,1600},{3440,1440},{3840,2160},{5120,1440},{1377,889},{1024,768}})
            for(float scale:new float[]{1,1.25f,1.5f,2}) {
                float w=dim[0]/scale,h=dim[1]/scale;
                float[] plan=Limits.plan(j,w,h);
                for(int i=0;i<6;i++)
                    assert plan[i]==Math.max(Limits.BASE[i],Math.floor(((i%2==0?w:h)-20)*.98));
                count++;
            }
        System.out.println(count+" scale cases");
        // Both links in each shared group must act as independent vetoes.
        for(String key:new String[]{"expandIntel","expandCommand","expandMarkets","expandCargo","expandRefit"}){
            JSONObject flags=new JSONObject(j.toString()).put(key,false);
            int disabled=key.equals("expandRefit")?2:(key.equals("expandCargo")||key.equals("expandMarkets")?1:0);
            float[] values=Limits.plan(flags,3440,1440);
            for(int i=0;i<6;i++)
                assert (i/2==disabled ? values[i]==Limits.BASE[i] : values[i]>Limits.BASE[i]) : key;
        }
        JSONObject custom=new JSONObject(j.toString()).put("horizontalMargin",80).put("verticalMargin",40)
                .put("maximumWidthPercent",95).put("maximumHeightPercent",100);
        assert Arrays.equals(Limits.plan(custom,2560,1440),new float[]{2280,1360,2280,1360,2280,1360});
        custom.put("automaticSizing",false).put("maximumHeight",1150);
        assert Arrays.equals(Limits.plan(custom,2560,1440),new float[]{1600,1150,1004,1150,1250,1150});
        custom.put("maximumWidth",1900).put("maximumHeight",9999);
        assert Arrays.equals(Limits.plan(custom,2560,1440),new float[]{1900,1360,1900,1360,1900,1360});
        custom.put("horizontalMargin",100000).put("verticalMargin",100000);
        assert Arrays.equals(Limits.plan(custom,2560,1440),Limits.BASE);
        for(float invalid:new float[]{-1,0,Float.NaN,Float.POSITIVE_INFINITY}){
            try{Limits.plan(j,invalid,1440);throw new AssertionError();}
            catch(IllegalArgumentException expected){}
        }
        for(Object invalid:new Object[]{101,-1,0.5,"high"}){
            try{Limits.plan(new JSONObject(j.toString()).put("maximumHeightPercent",invalid),2560,1440);throw new AssertionError();}
            catch(IllegalArgumentException expected){}
        }
        System.out.println("Shared switches, margins, manual overrides and invalid inputs passed");
        for(String k:new String[]{"enabled","automaticSizing","vanillaFallback"}){
            boolean old=j.getBoolean(k);
            assert Arrays.equals(Limits.BASE,Limits.plan(j.put(k,!old),3440,1440));
            j.put(k,old);
        }
        assert Limits.plan(j.put("expandCommand",false),3440,1440)[0]==1600;
        assert Limits.plan(j.put("expandMarkets",false),3440,1440)[2]==1004;
        assert Limits.plan(j.put("expandRefit",false),3440,1440)[4]==1250;
        j.put("expandCommand",true).put("expandMarkets",true).put("expandRefit",true);
        assert Limits.plan(j.put("ultrawide",false),5120,1440)[0]==2489;
        assert Limits.plan(j.put("maximumWidth",1900),5120,1440)[0]==1900;
        try {Limits.plan(j.put("maximumWidth",-1),2560,1600);throw new AssertionError();}
        catch(IllegalArgumentException expected){}
        j.put("maximumWidth",0);
        try {new Limits(String.class);throw new AssertionError();}
        catch(NoSuchFieldException expected){}
        for(int round=0;round<3;round++){
            long start=System.nanoTime();
            for(int i=0;i<100000;i++) sink=Limits.BASE[i%6];
            long mid=System.nanoTime();
            for(int i=0;i<100000;i++) sink=Limits.plan(j,2560+i%10,1600)[i%6];
            System.out.printf("baseline %.1f plan %.1f ns%n",(mid-start)/1e5,(System.nanoTime()-mid)/1e5);
        }
        if(args.length==0)return;
        Class<?> type=Class.forName("com.fs.starfarer.ui.newui.oOOo");
        Limits real=new Limits(type);
        float[] p=Limits.plan(j,2560,1600);
        // Force failure at the third setter after the Intel pair has changed.
        var access=Limits.class.getDeclaredField("write");
        access.setAccessible(true);
        var handles=(java.lang.invoke.MethodHandle[])access.get(real);
        var third=handles[2];
        handles[2]=null;
        try{real.apply(p);throw new AssertionError();}
        catch(NullPointerException expected){}
        assert type.getField("MAX_INTEL_WIDTH").getFloat(null)==1600;
        assert type.getField("MAX_INTEL_HEIGHT").getFloat(null)==980;
        handles[2]=third;
        real.apply(p);
        var f=type.getField("MAX_CARGO_WIDTH");
        assert f.getFloat(null)==2489;
        f.setFloat(null,2222);
        try{real.apply(Limits.BASE);throw new AssertionError();}
        catch(IllegalStateException expected){}
        assert f.getFloat(null)==2222;
        f.setFloat(null,p[2]);
        real.apply(Limits.BASE);
        assert f.getFloat(null)==1004;
        System.out.println("RC10 write, conflict and restore passed");
        float[] screen={2560,1600};
        String[] version={"Starsector 0.98.5a-RC9"};
        Global.setSettings((SettingsAPI)java.lang.reflect.Proxy.newProxyInstance(
            Test.class.getClassLoader(),new Class[]{SettingsAPI.class},(proxy,method,params)->switch(method.getName()){
                case "getVersionString" -> version[0];
                case "loadJSON" -> j;
                case "getScreenWidth" -> screen[0];
                case "getScreenHeight" -> screen[1];
                default -> throw new UnsupportedOperationException(method.getName());
            }));
        var rowField=Class.forName("com.fs.starfarer.campaign.command.if").getField("TABLE_ROWS");
        assert rowField.getInt(null)==14;
        Plugin plugin=new Plugin();
        plugin.onApplicationLoad();
        assert f.getFloat(null)==1004;
        version[0]="Starsector 0.98.5a-RC10";
        plugin.onApplicationLoad();
        assert f.getFloat(null)==2489;
        assert rowField.getInt(null)==14;
        var scope=new BlueprintRows(rowField.getDeclaringClass());
        int[] called={0};
        try {
            scope.during(37,()->{
                called[0]++;
                try { assert rowField.getInt(null)==37; } catch(Exception e){throw new AssertionError(e);}
                throw new IllegalArgumentException();
            });
            throw new AssertionError();
        } catch(IllegalArgumentException expected) {}
        assert called[0]==1 && rowField.getInt(null)==14;
        plugin.onGameLoad(true);
        screen[0]=1024;
        screen[1]=768;
        plugin.onGameLoad(false);
        assert f.getFloat(null)==1004;
        assert rowField.getInt(null)==14;
        rowField.setInt(null,18);
        scope.during(37,()->{
            called[0]++;
            try { assert rowField.getInt(null)==18; } catch(Exception e){throw new AssertionError(e);}
        });
        assert called[0]==2 && rowField.getInt(null)==18;
        screen[0]=2560;
        screen[1]=1600;
        plugin.onGameLoad(false);
        assert rowField.getInt(null)==18;
        rowField.setInt(null,14);
        System.out.println("Lifecycle, blueprint sizing and foreign row override passed");
    }
}
