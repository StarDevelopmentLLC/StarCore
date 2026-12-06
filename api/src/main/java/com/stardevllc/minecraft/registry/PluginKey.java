package com.stardevllc.minecraft.registry;

import com.stardevllc.starlib.objects.key.Key;
import org.bukkit.plugin.java.JavaPlugin;

public final class PluginKey implements Key {
    
    private final JavaPlugin plugin;
    private final String value;
    private final String string;
    
    public static PluginKey of(JavaPlugin plugin, String value) {
        return new PluginKey(plugin, value);
    }
    
    public PluginKey(JavaPlugin plugin, String value) {
        this.plugin = plugin;
        this.value = value;
        this.string = plugin.getName().toLowerCase() + ":" + value;
    }
    
    public JavaPlugin getPlugin() {
        return plugin;
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public int compareTo(Key key) {
        return string.compareTo(key.toString());
    }
    
    @Override
    public String toString() {
        return string;
    }
    
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Key pluginKey)) return false;
        
        return string.equals(pluginKey.toString());
    }
    
    @Override
    public int hashCode() {
        return string.hashCode();
    }
}
