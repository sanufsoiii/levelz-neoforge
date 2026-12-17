package net.levelz.init;

import net.levelz.LevelzMain;
import net.levelz.access.LevelManagerAccess;
import net.levelz.compat.TreeChopCompat;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CompatInit {
    private static final Logger LOGGER = LoggerFactory.getLogger("levelz");

    public static void init(IEventBus gameBus) {
        if (ModList.get().isLoaded("placeholder-api")) {
            registerPlaceholderApiCompat();
        }
        if (ModList.get().isLoaded("treechop")) {
            TreeChopCompat.register(gameBus);
        }
    }

    private static void registerPlaceholderApiCompat() {
        try {
            Class<?> placeholdersClass = Class.forName("eu.pb4.placeholders.api.Placeholders");
            Class<?> handlerInterface = Class.forName("eu.pb4.placeholders.api.PlaceholderHandler");
            Class<?> resultClass = Class.forName("eu.pb4.placeholders.api.PlaceholderResult");
            Method registerMethod = placeholdersClass.getMethod("register", ResourceLocation.class, handlerInterface);
            Method valueMethod = resultClass.getMethod("value", String.class);
            Method invalidMethod = resultClass.getMethod("invalid", String.class);

            Object handler = Proxy.newProxyInstance(
                    handlerInterface.getClassLoader(),
                    new Class<?>[]{handlerInterface},
                    (proxy, method, args) -> {
                        if ("onPlaceholderRequest".equals(method.getName()) && args != null && args.length >= 1) {
                            Object ctx = args[0];
                            boolean hasPlayer = (Boolean) ctx.getClass().getMethod("hasPlayer").invoke(ctx);
                            if (hasPlayer) {
                                Object player = ctx.getClass().getMethod("player").invoke(ctx);
                                int level = ((LevelManagerAccess) player).getLevelManager().getOverallLevel();
                                return valueMethod.invoke(null, Integer.toString(level));
                            }
                            return invalidMethod.invoke(null, "No player!");
                        }
                        return null;
                    }
            );
            registerMethod.invoke(null, LevelzMain.identifierOf("playerlevel"), handler);
        } catch (LinkageError | ReflectiveOperationException e) {
            LOGGER.warn("Placeholder API detected, but failed to register levelz:playerlevel placeholder", e);
        }
    }
}
