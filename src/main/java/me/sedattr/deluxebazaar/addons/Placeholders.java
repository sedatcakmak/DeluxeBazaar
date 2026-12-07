package me.sedattr.deluxebazaar.addons;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.sedattr.deluxebazaar.DeluxeBazaar;
import me.sedattr.deluxebazaar.managers.BazaarItem;
import me.sedattr.deluxebazaar.managers.PlayerBazaar;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public class Placeholders extends PlaceholderExpansion {
    @Override
    public @NotNull String getIdentifier() {
        return "bazaar";
    }

    @Override
    public @NotNull String getAuthor() {
        return "SedatTR";
    }

    @Override
    public @NotNull String getVersion() {
        return "2.0";
    }

    @Override
    public String onRequest(OfflinePlayer player, String identifier) {
        // Item placeholders: %bazaar_buyprice_formatted_ITEM%, %bazaar_sell_amount_ITEM% ... (item names can contain "_")
        String lower = identifier.toLowerCase(Locale.ROOT);
        for (String prefix : ITEM_PREFIXES) {
            if (lower.startsWith(prefix + "_"))
                return getItemPlaceholder(player, prefix, identifier.substring(prefix.length() + 1));
        }

        // %bazaar_buy_orders%
        if (identifier.contains("buy_orders")) {
            PlayerBazaar playerBazaar = DeluxeBazaar.getInstance().players.get(player.getUniqueId());
            if (playerBazaar == null)
                return "0";

            return String.valueOf(playerBazaar.getBuyOrders().size());
        }

        // %bazaar_sell_offers%
        if (identifier.contains("sell_offers")) {
            PlayerBazaar playerBazaar = DeluxeBazaar.getInstance().players.get(player.getUniqueId());
            if (playerBazaar == null)
                return "0";

            return String.valueOf(playerBazaar.getSellOffers().size());
        }

        // %bazaar_balance_formatted%
        if (identifier.contains("balance_formatted")) {
            return DeluxeBazaar.getInstance().numberFormat.format(DeluxeBazaar.getInstance().economyManager.getBalance(player));
        }

        // %bazaar_balance%
        if (identifier.contains("balance")) {
            return String.valueOf(DeluxeBazaar.getInstance().economyManager.getBalance(player));
        }

        // %bazaar_mode%
        if (identifier.contains("mode")) {
            PlayerBazaar playerBazaar = DeluxeBazaar.getInstance().players.get(player.getUniqueId());
            if (playerBazaar == null)
                return DeluxeBazaar.getInstance().configFile.getString("settings.default_mode", "direct");

            return playerBazaar.getMode();
        }

        // %bazaar_category%
        if (identifier.contains("category")) {
            PlayerBazaar playerBazaar = DeluxeBazaar.getInstance().players.get(player.getUniqueId());
            if (playerBazaar == null)
                return DeluxeBazaar.getInstance().configFile.getString("settings.default_category", "mining");

            return playerBazaar.getCategory();
        }

        return "";
    }

    private static final String[] ITEM_PREFIXES = {
            "buyprice_formatted", "buy_price_formatted", "sellprice_formatted", "sell_price_formatted",
            "buyprice_fixed", "buy_price_fixed", "sellprice_fixed", "sell_price_fixed",
            "buy_amount", "buy_count", "sell_amount", "sell_count",
            "buy_stock", "buystock", "sell_stock", "sellstock"
    };

    private String getItemPlaceholder(OfflinePlayer player, String prefix, String item) {
        BazaarItem bazaarItem = DeluxeBazaar.getInstance().bazaarItems.get(item);
        if (bazaarItem == null)
            for (String key : DeluxeBazaar.getInstance().bazaarItems.keySet())
                if (key.equalsIgnoreCase(item)) {
                    item = key;
                    bazaarItem = DeluxeBazaar.getInstance().bazaarItems.get(key);
                    break;
                }
        if (bazaarItem == null)
            return "0";

        switch (prefix) {
            case "buyprice_formatted":
            case "buy_price_formatted":
                return DeluxeBazaar.getInstance().numberFormat.format(bazaarItem.getBuyPrice());
            case "sellprice_formatted":
            case "sell_price_formatted":
                return DeluxeBazaar.getInstance().numberFormat.format(bazaarItem.getSellPrice());
            case "buyprice_fixed":
            case "buy_price_fixed":
                return String.valueOf(bazaarItem.getBuyPrice());
            case "sellprice_fixed":
            case "sell_price_fixed":
                return String.valueOf(bazaarItem.getSellPrice());
            case "buy_amount":
            case "buy_count":
                return DeluxeBazaar.getInstance().numberFormat.format(bazaarItem.getTotalBuyCount());
            case "sell_amount":
            case "sell_count":
                return DeluxeBazaar.getInstance().numberFormat.format(bazaarItem.getTotalSellCount());
            default: {
                String type = prefix.startsWith("buy") ? "buy" : "sell";
                boolean stockEnabled = DeluxeBazaar.getInstance().orderHandler.isStockEnabled(item, type);
                int stock = stockEnabled ? DeluxeBazaar.getInstance().orderHandler.getStockCount(player, item, type) : 0;
                if (stock <= 0)
                    return stockEnabled ? "0" : "false";

                return String.valueOf(stock);
            }
        }
    }
}
