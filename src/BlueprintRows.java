package expandedui;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

/** RC10 shares this setting among all four native blueprint browsers. */
final class BlueprintRows {
    static final int STOCK = 14;
    private static final int ROW_PIXELS = 30;
    private final MethodHandle read, write, height;


    BlueprintRows(Class<?> type) throws ReflectiveOperationException {
        var lookup = MethodHandles.publicLookup();
        read = lookup.findStaticGetter(type, "TABLE_ROWS", int.class);
        write = lookup.findStaticSetter(type, "TABLE_ROWS", int.class);
        height = lookup.findStaticGetter(type, "ROW_HEIGHT", int.class);
    }

    static int count(float screenHeight, float commandCap) {
        // Leave 100 pixels for game chrome and 380 for filters, headings and buttons.
        if (commandCap <= Limits.BASE[1]) return STOCK;
        float available = Math.min(screenHeight - 100, commandCap) - 380;
        return Math.max(STOCK, Math.min(60, (int)(available / ROW_PIXELS)));
    }


    void during(int requested, Runnable action) {
        boolean changed=false;
        try {
            if (requested>STOCK && (int)read.invokeExact()==STOCK && (int)height.invokeExact()==ROW_PIXELS) {
                write.invokeExact(requested);
                changed=true;
            }
        } catch (Throwable error) { warn(error); }
        try { action.run(); }
        finally {
            if (changed) try {
                if ((int)read.invokeExact()==requested) write.invokeExact(STOCK);
            } catch (Throwable error) { warn(error); }
        }
    }
    static void warn(Throwable error) {
        if (error instanceof VirtualMachineError fatal) throw fatal;
        if (error instanceof ThreadDeath death) throw death;
        com.fs.starfarer.api.Global.getLogger(Plugin.class).warn("Optional blueprint sizing unavailable",error);
    }
}
