package cz.gennario.gennarioframework.utils.commands;

import net.minecraft.commands.CommandSourceStack;

/**
 * @deprecated Use {@link cz.gennario.gennarioframework.commands.executor.CommandExecutor} instead.
 */
@Deprecated
public interface CommandResponse {

    void cmd(CommandSourceStack sender, String label, CommandArg[] commandArgs);

}
