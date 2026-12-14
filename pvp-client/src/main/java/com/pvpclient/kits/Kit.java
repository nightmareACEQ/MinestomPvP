package com.pvpclient.kits;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A named SMP kit loadout: armor, weapons, consumables and utility items.
 * Kits are data (item id -> count), applied by the kit screen in creative or
 * via server commands where permitted. See docs/MODULES.md (Kits).
 */
public class Kit {
    private String name;
    private String description;
    private Map<String, Integer> items = new LinkedHashMap<>();

    public Kit() {
    }

    public Kit(String name, String description, Map<String, Integer> items) {
        this.name = name;
        this.description = description;
        this.items = items;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Map<String, Integer> getItems() {
        return items;
    }

    public void setItems(Map<String, Integer> items) {
        this.items = items;
    }

    public void addItem(String itemId, int count) {
        items.put(itemId, count);
    }

    public int countOf(String itemId) {
        return items.getOrDefault(itemId, 0);
    }
}
