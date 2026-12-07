package me.sedattr.deluxebazaar.economy;

import me.sedattr.deluxebazaar.DeluxeBazaar;
import org.bukkit.OfflinePlayer;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * CoinsEngine is no longer published to a public Maven repository, so its API is called through
 * reflection instead of a compile-time dependency. Behaviour is the same as before.
 */
public class CoinsEngineEconomy implements EconomyManager {
    private final Class<?> api;
    private final Object currency;
    private final Method add;
    private final Method remove;
    private final Method balance;

    public CoinsEngineEconomy() {
        try {
            this.api = Class.forName("su.nightexpress.coinsengine.api.CoinsEngineAPI");
            Class<?> currencyClass = Class.forName("su.nightexpress.coinsengine.api.currency.Currency");
            this.currency = this.api.getMethod("getCurrency", String.class).invoke(null,
                    DeluxeBazaar.getInstance().configFile.getString("economy.coinsengine_settings.currency_name", "coins"));
            this.add = this.api.getMethod("addBalance", UUID.class, currencyClass, double.class);
            this.remove = this.api.getMethod("removeBalance", UUID.class, currencyClass, double.class);
            this.balance = this.api.getMethod("getBalance", UUID.class, currencyClass);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("CoinsEngine API is not available: " + e, e);
        }
    }

    @Override
    public boolean addBalance(OfflinePlayer player, Double count) {
        return (boolean) call(this.add, player, count);
    }

    @Override
    public boolean removeBalance(OfflinePlayer player, Double count) {
        return (boolean) call(this.remove, player, count);
    }

    @Override
    public double getBalance(OfflinePlayer player) {
        return (double) call(this.balance, player);
    }

    private Object call(Method method, OfflinePlayer player, Object... extra) {
        try {
            Object[] args = new Object[extra.length + 2];
            args[0] = player.getUniqueId();
            args[1] = this.currency;
            System.arraycopy(extra, 0, args, 2, extra.length);
            return method.invoke(null, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("CoinsEngine call failed: " + e, e);
        }
    }
}
