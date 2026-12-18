import java.io.File;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Collectors;

// calls every public constructor and method of the framework with generated arguments, one call per tick.
// paper and fabric types are normalised to one name, so the two result files line up
public final class Sweep {

    public interface Platform {
        // MISSING when the platform has nothing to offer for the type
        Object make(Class<?> type, int variant);

        // null when the value is not a platform type
        String canon(Object value);
    }

    public static final Object MISSING = new Object();

    private static final Map<String, String> NAMES = Map.ofEntries(
            Map.entry("Location", "Pos"), Map.entry("Player", "ServerPlayer"), Map.entry("OfflinePlayer", "NameAndId"),
            Map.entry("JavaPlugin", "ModPlugin"), Map.entry("Plugin", "ModPlugin"), Map.entry("World", "ServerLevel"),
            Map.entry("Material", "Item"), Map.entry("CommandSender", "CommandSourceStack"),
            Map.entry("Inventory", "SimpleContainer"), Map.entry("Vector", "Vec3"));

    // these end the server, never return or talk to real services
    private static final Set<String> SKIP_CLASSES = Set.of("Main", "PluginUpdater", "EmailAPI", "WorldManagerImpl");
    private static final Set<String> SKIP_METHODS = Set.of("shutdown", "wait", "notify", "notifyAll", "getClass",
            "onEnable", "onDisable", "onInitialize", "hashCode", "equals");

    private static final int VARIANTS = 2;

    private final Platform platform;
    private final List<Runnable> calls = new ArrayList<>();
    public final List<String> out = new ArrayList<>();
    private int next;

    public Sweep(Platform platform, File jar) throws Exception {
        this.platform = platform;
        List<String> names = new ArrayList<>();
        try (JarFile file = new JarFile(jar)) {
            for (Enumeration<JarEntry> entries = file.entries(); entries.hasMoreElements(); ) {
                String name = entries.nextElement().getName();
                if (name.startsWith("cz/gennario/gennarioframework/") && name.endsWith(".class")
                        && !name.matches(".*\\$\\d.*") && !name.contains("/mixin/")) {
                    names.add(name.substring(0, name.length() - 6).replace('/', '.'));
                }
            }
        }
        names.sort(null);
        for (String name : names) {
            try {
                collect(Class.forName(name, false, Sweep.class.getClassLoader()));
            } catch (Throwable e) {
                out.add(name + "\tcannot load " + e.getClass().getSimpleName());
            }
        }
    }

    // one call each time, so scheduled work gets to run in between. false when done
    public boolean step() {
        if (next >= calls.size()) return false;
        calls.get(next++).run();
        return true;
    }

    public int size() {
        return calls.size();
    }

    private void collect(Class<?> type) {
        String short_ = type.getName().substring("cz.gennario.gennarioframework.".length());
        if (!Modifier.isPublic(type.getModifiers()) || SKIP_CLASSES.contains(type.getSimpleName())) return;
        boolean concrete = !type.isInterface() && !Modifier.isAbstract(type.getModifiers()) && !type.isEnum();
        if (concrete) {
            for (Constructor<?> constructor : type.getConstructors()) {
                String signature = short_ + "(" + names(constructor.getParameterTypes()) + ")";
                add(signature, constructor.getParameterTypes(), args -> constructor.newInstance(args));
            }
        }
        Method[] methods = type.getDeclaredMethods();
        Arrays.sort(methods, Comparator.comparing((Method m) -> m.getName() + "(" + names(m.getParameterTypes()) + ")"));
        for (Method method : methods) {
            if (!Modifier.isPublic(method.getModifiers()) || method.isSynthetic() || method.isBridge()
                    || Modifier.isAbstract(method.getModifiers()) || SKIP_METHODS.contains(method.getName())) continue;
            String signature = short_ + "." + method.getName() + "(" + names(method.getParameterTypes()) + ")";
            add(signature, method.getParameterTypes(), args -> {
                Object target = null;
                if (!Modifier.isStatic(method.getModifiers())) {
                    target = instance(type, 0);
                    if (target == MISSING) throw new NoInstance();
                }
                Object result = method.invoke(target, args);
                return method.getReturnType() == void.class ? "void" : result;
            });
        }
    }

    private interface Call {
        Object run(Object[] args) throws Exception;
    }

    private static final class NoInstance extends Exception {
    }

    private void add(String signature, Class<?>[] types, Call call) {
        for (int variant = 0; variant < (types.length == 0 ? 1 : VARIANTS); variant++) {
            int v = variant;
            if (!signature.startsWith(System.getProperty("sweep.from", ""))) continue;
            calls.add(() -> {
                String result;
                // named before the call, so a hang shows what it was
                System.err.println("sweep " + signature + " #" + v);
                try {
                    Object[] args = new Object[types.length];
                    for (int i = 0; i < types.length; i++) {
                        args[i] = make(types[i], v, 0);
                        if (args[i] == MISSING) {
                            out.add(signature + " #" + v + "\tno argument of type " + name(types[i]));
                            return;
                        }
                    }
                    result = canon(call.run(args), 0);
                } catch (NoInstance e) {
                    result = "no instance";
                } catch (Throwable e) {
                    Throwable cause = e instanceof java.lang.reflect.InvocationTargetException ? e.getCause() : e;
                    result = "threw " + cause.getClass().getSimpleName();
                }
                out.add(signature + " #" + v + "\t" + result.replace("\n", "\\n"));
            });
        }
    }

    private final Set<Class<?>> building = new HashSet<>();

    private Object instance(Class<?> type, int depth) {
        if (depth > 3 || !building.add(type)) return MISSING;
        try {
            try {
                Object shared = type.getMethod("getInstance").invoke(null);
                if (shared != null) return shared;
            } catch (ReflectiveOperationException ignored) {
            }
            List<Constructor<?>> constructors = new ArrayList<>(List.of(type.getConstructors()));
            constructors.sort(Comparator.comparingInt((Constructor<?> c) -> c.getParameterCount())
                    .thenComparing(c -> names(c.getParameterTypes())));
            if (!Modifier.isAbstract(type.getModifiers())) {
                for (Constructor<?> constructor : constructors) {
                    Object made = tryCall(constructor.getParameterTypes(), constructor::newInstance, depth);
                    if (made != MISSING) return made;
                }
            }
            Method[] methods = type.getMethods();
            Arrays.sort(methods, Comparator.comparing((Method m) -> m.getName() + names(m.getParameterTypes())));
            for (Method method : methods) {
                if (Modifier.isStatic(method.getModifiers()) && type.isAssignableFrom(method.getReturnType())) {
                    Object made = tryCall(method.getParameterTypes(), args -> method.invoke(null, args), depth);
                    if (made != MISSING && made != null) return made;
                }
            }
            return MISSING;
        } finally {
            building.remove(type);
        }
    }

    private Object tryCall(Class<?>[] types, Call call, int depth) {
        try {
            Object[] args = new Object[types.length];
            for (int i = 0; i < types.length; i++) {
                args[i] = make(types[i], 0, depth + 1);
                if (args[i] == MISSING) return MISSING;
            }
            return call.run(args);
        } catch (Throwable e) {
            return MISSING;
        }
    }

    private Object make(Class<?> type, int variant, int depth) throws Exception {
        if (type == String.class) return variant == 0 ? "probe" : "world(1,2,3)";
        if (type == int.class || type == Integer.class) return variant == 0 ? 1 : 7;
        if (type == long.class || type == Long.class) return variant == 0 ? 1L : 70L;
        if (type == double.class || type == Double.class) return variant == 0 ? 0.5 : 3.0;
        if (type == float.class || type == Float.class) return variant == 0 ? 0.5f : 3f;
        if (type == boolean.class || type == Boolean.class) return variant == 0;
        if (type == short.class) return (short) variant;
        if (type == byte.class) return (byte) variant;
        if (type == char.class) return 'a';
        if (type == Object.class) return "object";
        if (type == UUID.class) return new UUID(1, variant);
        if (type == Class.class) return String.class;
        if (type == File.class) return new File("probe-files", "f" + variant);
        if (type == URL.class) return new URL("http://127.0.0.1:9/probe");
        if (type == java.io.InputStream.class) return new java.io.ByteArrayInputStream("a: 1\n".getBytes());
        if (type == Runnable.class) return (Runnable) () -> {
        };
        if (type == List.class || type == java.util.Collection.class || type == Iterable.class) return new ArrayList<>(List.of("probe"));
        if (type == Set.class) return new HashSet<>(List.of("probe"));
        if (type == Map.class) return new LinkedHashMap<>(Map.of("probe", "value"));
        if (type.isArray()) {
            Object element = make(type.getComponentType(), variant, depth);
            if (element == MISSING) return MISSING;
            Object array = Array.newInstance(type.getComponentType(), 1);
            Array.set(array, 0, element);
            return array;
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants[variant % constants.length];
        }
        Object platformValue = platform.make(type, variant);
        if (platformValue != MISSING) return platformValue;
        // a made up minecraft type cannot be sent to a client
        if (type.isInterface() && !type.getName().startsWith("java.") && !type.getName().startsWith("net.minecraft.")) {
            return Proxy.newProxyInstance(Sweep.class.getClassLoader(), new Class<?>[]{type}, (self, method, args) -> {
                if (method.getName().equals("hashCode")) return System.identityHashCode(self);
                if (method.getName().equals("equals")) return self == args[0];
                if (method.getName().equals("toString")) return "callback";
                Class<?> result = method.getReturnType();
                if (result == void.class) return null;
                Object value = make(result, 0, depth + 1);
                return value == MISSING ? null : value;
            });
        }
        if (type.getName().startsWith("cz.gennario.")) return instance(type, depth);
        return MISSING;
    }

    private String canon(Object value, int depth) {
        if (value == null) return "null";
        if (value instanceof String || value instanceof Boolean || value instanceof Character) return value.toString();
        if (value instanceof Double || value instanceof Float) return String.format("%.5f", ((Number) value).doubleValue());
        if (value instanceof Number || value instanceof UUID) return value.toString();
        if (value instanceof Enum<?> e) return e.name();
        String own = platform.canon(value);
        if (own != null) return own;
        if (depth > 2) return name(value.getClass());
        if (value instanceof Map<?, ?> map) {
            Map<String, String> sorted = new TreeMap<>();
            map.forEach((k, v) -> sorted.put(canon(k, depth + 1), canon(v, depth + 1)));
            return sorted.toString();
        }
        if (value instanceof Set<?> set) {
            return set.stream().map(v -> canon(v, depth + 1)).sorted().collect(Collectors.joining(",", "{", "}"));
        }
        if (value instanceof List<?> list) {
            return list.stream().limit(50).map(v -> canon(v, depth + 1)).collect(Collectors.joining(",", "[", "]"));
        }
        if (value.getClass().isArray()) {
            List<String> parts = new ArrayList<>();
            for (int i = 0; i < Math.min(50, Array.getLength(value)); i++) parts.add(canon(Array.get(value, i), depth + 1));
            return parts.toString();
        }
        return name(value.getClass());
    }

    private static String name(Class<?> type) {
        String simple = type.getSimpleName();
        if (type.isArray()) return name(type.getComponentType()) + "[]";
        return NAMES.getOrDefault(simple, simple);
    }

    private static String names(Class<?>[] types) {
        return Arrays.stream(types).map(Sweep::name).collect(Collectors.joining(","));
    }

}
