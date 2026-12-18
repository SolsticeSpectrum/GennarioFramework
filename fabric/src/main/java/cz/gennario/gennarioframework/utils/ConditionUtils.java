package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.platform.fabric.Permissions;
import cz.gennario.gennarioframework.platform.fabric.Placeholders;
import cz.gennario.gennarioframework.platform.fabric.Worlds;
import net.minecraft.server.level.ServerPlayer;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ConditionUtils {

    public static boolean checkCondition(ServerPlayer player, String condition) {
        if (condition.startsWith("permission:")) {
            return Permissions.has(player.createCommandSourceStack(), condition.replace("permission:", ""));
        } else if (condition.startsWith("world:")) {
            return Worlds.name(player.level()).equalsIgnoreCase(condition.replace("world:", ""));
        } else {
            String regex = "^(.*)(==Aa|==|>=|<=|>|<|!=Aa|!=)(\\d+(\\.\\d+)?)$";
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(condition);

            if (matcher.matches()) {
                String input = Placeholders.apply(player, matcher.group(1));
                String type = matcher.group(2);
                String output = matcher.group(3);

                switch (type) {
                    case "==Aa":
                        return input.equalsIgnoreCase(output);
                    case "==":
                        return input.equals(output);
                    case ">=":
                        return Double.parseDouble(input) >= Double.parseDouble(output);
                    case "<=":
                        return Double.parseDouble(input) <= Double.parseDouble(output);
                    case ">":
                        return Double.parseDouble(input) > Double.parseDouble(output);
                    case "<":
                        return Double.parseDouble(input) < Double.parseDouble(output);
                    case "!=":
                        return !input.equals(output);
                    case "!=Aa":
                        return !input.equalsIgnoreCase(output);
                }
            }
        }
        return false;
    }
}
