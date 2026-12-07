package me.sedattr.deluxebazaar.inventoryapi;

import lombok.Getter;
import me.sedattr.deluxebazaar.DeluxeBazaar;
import me.sedattr.deluxebazaar.others.Utils;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import me.sedattr.deluxebazaar.inventoryapi.inventory.InventoryVariables;
import me.sedattr.deluxebazaar.inventoryapi.item.ClickableItem;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class HInventory implements InventoryHolder {
    private final Inventory bukkitInventory;
    private final HashMap<Integer, ClickableItem> clickableItems;
    @Getter private final String id;
    @Getter private boolean closeable;

    public HInventory(String title, InventoryType inventoryType, int size, String id, boolean closeable) {
        this.clickableItems = new HashMap<>();
        this.id = id;
        this.closeable = closeable;

        if (inventoryType.equals(InventoryType.CHEST))
            this.bukkitInventory = Bukkit.createInventory(this, size * 9, title);
        else
            this.bukkitInventory = Bukkit.createInventory(this, inventoryType, title);
    }

    public void open(final Player player) {
        if (player == null)
            return;

        parsePlaceholders(player);
        player.openInventory(this.bukkitInventory);
        InventoryVariables.addPlayerInventory(player, this);
    }

    // Placeholders of other plugins (PlaceholderAPI) in item names and lores.
    private void parsePlaceholders(Player player) {
        if (!DeluxeBazaar.getInstance().placeholderApi)
            return;

        for (int slot = 0; slot < this.bukkitInventory.getSize(); slot++) {
            ItemStack item = this.bukkitInventory.getItem(slot);
            if (item == null || !item.hasItemMeta())
                continue;

            ItemMeta meta = item.getItemMeta();
            boolean changed = false;

            if (meta.hasDisplayName() && meta.getDisplayName().contains("%")) {
                meta.setDisplayName(Utils.placeholderApi(player, meta.getDisplayName()));
                changed = true;
            }

            List<String> lore = meta.hasLore() ? meta.getLore() : null;
            if (lore != null && lore.stream().anyMatch(line -> line != null && line.contains("%"))) {
                List<String> newLore = new ArrayList<>();
                for (String line : lore)
                    newLore.add(line == null ? null : Utils.placeholderApi(player, line));

                meta.setLore(newLore);
                changed = true;
            }

            if (changed) {
                item.setItemMeta(meta);
                this.bukkitInventory.setItem(slot, item);
            }
        }
    }

    public void close(Player player) {
        if (player == null)
            return;

        this.closeable = true;
        player.closeInventory();
    }

    public @NotNull Inventory getInventory() {
        return this.bukkitInventory;
    }

    public void setItem(int slot, ClickableItem clickableItem) {
        if (slot < 0 || slot >= this.bukkitInventory.getSize())
            return;

        if (clickableItem != null && clickableItem.getItem() != null && !clickableItem.getItem().getType().equals(Material.AIR)) {
            this.clickableItems.put(slot, clickableItem);
            this.bukkitInventory.setItem(slot, clickableItem.getItem());
        } else {
            this.clickableItems.remove(slot);
            this.bukkitInventory.setItem(slot, new ItemStack(Material.AIR));
        }
    }

    public ClickableItem getItem(int slot) {
        return this.clickableItems.getOrDefault(slot, null);
    }
}