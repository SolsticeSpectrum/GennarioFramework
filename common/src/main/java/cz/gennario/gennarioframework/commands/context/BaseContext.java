package cz.gennario.gennarioframework.commands.context;

import cz.gennario.gennarioframework.commands.GennarioCommand;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

// everything of a CommandContext but its sender
@Getter
public abstract class BaseContext {

    private final String label;
    private final String[] rawArgs;
    private final GennarioCommand command;
    private final Map<String, Object> parsedArgs;
    private final Map<String, Object> metadata;

    protected BaseContext(String label, String[] rawArgs, GennarioCommand command, Map<String, Object> parsedArgs) {
        this.label = label;
        this.rawArgs = rawArgs;
        this.command = command;
        this.parsedArgs = parsedArgs != null ? parsedArgs : new LinkedHashMap<>();
        this.metadata = new LinkedHashMap<>();
    }

    @SuppressWarnings("unchecked")
    public <T> T arg(String name) {
        Object val = parsedArgs.get(name);
        if (val == null) return null;
        return (T) val;
    }

    /**
     * Get a parsed argument with a default value if not present.
     */
    @SuppressWarnings("unchecked")
    public <T> T arg(String name, T defaultValue) {
        Object val = parsedArgs.get(name);
        if (val == null) return defaultValue;
        return (T) val;
    }

    /**
     * Check if an argument was provided.
     */
    public boolean hasArg(String name) {
        return parsedArgs.containsKey(name);
    }

    /**
     * Get argument as string (raw).
     */
    public String argString(String name) {
        Object val = parsedArgs.get(name);
        return val != null ? val.toString() : null;
    }

    /**
     * Get argument as int.
     */
    public int argInt(String name) {
        return arg(name);
    }

    /**
     * Get argument as int with default.
     */
    public int argInt(String name, int defaultValue) {
        Integer val = arg(name);
        return val != null ? val : defaultValue;
    }

    /**
     * Get argument as double.
     */
    public double argDouble(String name) {
        return arg(name);
    }

    public double argDouble(String name, double defaultValue) {
        Double val = arg(name);
        return val != null ? val : defaultValue;
    }

    /**
     * Get argument as boolean.
     */
    public boolean argBool(String name) {
        return arg(name);
    }

    public boolean argBool(String name, boolean defaultValue) {
        Boolean val = arg(name);
        return val != null ? val : defaultValue;
    }

    public CommandContext meta(String key, Object value) {
        metadata.put(key, value);
        return (CommandContext) this;
    }

    @SuppressWarnings("unchecked")
    public <T> T meta(String key) {
        return (T) metadata.get(key);
    }

    /**
     * Get all parsed arguments as unmodifiable map.
     */
    public Map<String, Object> allArgs() {
        return Collections.unmodifiableMap(parsedArgs);
    }

}
