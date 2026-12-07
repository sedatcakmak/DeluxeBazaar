package me.sedattr.deluxebazaar.others;

import me.sedattr.deluxebazaar.DeluxeBazaar;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.function.Consumer;

public final class TaskUtils {
    public static boolean isFolia;

    // The Folia schedulers are not part of the Spigot API we compile against, so they are called through reflection.
    private static Object global;
    private static Object async;
    private static Method execute;
    private static Method runDelayed;
    private static Method runAtFixedRate;
    private static Method runNow;
    // entity schedulers (Entity#getScheduler), needed for everything that touches a player or its inventory
    private static Method getScheduler;
    private static Method entityRun;
    private static Method entityRunDelayed;

    static {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            isFolia = true;

            String pkg = "io.papermc.paper.threadedregions.scheduler.";
            Class<?> globalClass = Class.forName(pkg + "GlobalRegionScheduler");
            Class<?> asyncClass = Class.forName(pkg + "AsyncScheduler");
            global = Bukkit.class.getMethod("getGlobalRegionScheduler").invoke(null);
            async = Bukkit.class.getMethod("getAsyncScheduler").invoke(null);
            execute = globalClass.getMethod("execute", Plugin.class, Runnable.class);
            runDelayed = globalClass.getMethod("runDelayed", Plugin.class, Consumer.class, long.class);
            runAtFixedRate = globalClass.getMethod("runAtFixedRate", Plugin.class, Consumer.class, long.class, long.class);
            runNow = asyncClass.getMethod("runNow", Plugin.class, Consumer.class);

            Class<?> entityClass = Class.forName(pkg + "EntityScheduler");
            getScheduler = Entity.class.getMethod("getScheduler");
            entityRun = entityClass.getMethod("run", Plugin.class, Consumer.class, Runnable.class);
            entityRunDelayed = entityClass.getMethod("runDelayed", Plugin.class, Consumer.class, Runnable.class, long.class);
        } catch (final ReflectiveOperationException e) {
            isFolia = false;
        }
    }

    private static void call(Method method, Object target, Object... args) {
        try {
            method.invoke(target, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Folia scheduler call failed: " + e, e);
        }
    }

    public static void run(Runnable runnable) {
        if (isFolia) {
            call(execute, global, DeluxeBazaar.getInstance(), runnable);
        } else {
            Bukkit.getScheduler().runTask(DeluxeBazaar.getInstance(), runnable);
        }
    }

    public static void runLater(Runnable runnable, long delayTicks) {
        if (isFolia) {
            call(runDelayed, global, DeluxeBazaar.getInstance(), (Consumer<Object>) task -> runnable.run(), Math.max(1L, delayTicks));
        } else {
            Bukkit.getScheduler().runTaskLater(DeluxeBazaar.getInstance(), runnable, delayTicks);
        }
    }

    /** Runs on the thread that owns the entity (Folia entity scheduler). Same as {@link #run(Runnable)} when not on Folia. */
    public static void run(Entity entity, Runnable runnable) {
        if (isFolia) {
            if (entity == null)
                return;

            // retired (entity removed / player left) -> the task is simply dropped
            call(entityRun, entityScheduler(entity), DeluxeBazaar.getInstance(), (Consumer<Object>) task -> runnable.run(), null);
        } else {
            run(runnable);
        }
    }

    /** Entity bound {@link #runLater(Runnable, long)}. */
    public static void runLater(Entity entity, Runnable runnable, long delayTicks) {
        if (isFolia) {
            if (entity == null)
                return;

            // the Folia schedulers reject a delay below 1 tick
            call(entityRunDelayed, entityScheduler(entity), DeluxeBazaar.getInstance(), (Consumer<Object>) task -> runnable.run(), null, Math.max(1L, delayTicks));
        } else {
            runLater(runnable, delayTicks);
        }
    }

    /** Runs right now when not on Folia (so the caller can use the result), on the entity's thread on Folia. */
    public static void runFor(Entity entity, Runnable runnable) {
        if (isFolia)
            run(entity, runnable);
        else
            runnable.run();
    }

    private static Object entityScheduler(Entity entity) {
        try {
            return getScheduler.invoke(entity);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Folia scheduler call failed: " + e, e);
        }
    }

    public static void runAsync(Runnable runnable) {
        if (isFolia) {
            call(runNow, async, DeluxeBazaar.getInstance(), (Consumer<Object>) task -> runnable.run());
        } else {
            Bukkit.getScheduler().runTaskAsynchronously(DeluxeBazaar.getInstance(), runnable);
        }
    }

    public static void runTimer(Runnable runnable, long delayTicks, long periodTicks) {
        if (isFolia) {
            call(runAtFixedRate, global, DeluxeBazaar.getInstance(), (Consumer<Object>) task -> runnable.run(), Math.max(1L, delayTicks), Math.max(1L, periodTicks));
        } else {
            Bukkit.getScheduler().runTaskTimer(DeluxeBazaar.getInstance(), runnable, delayTicks, periodTicks);
        }
    }
}
