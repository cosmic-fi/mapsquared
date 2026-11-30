package io.github.cosmicfi.mapsquared.common.command.commands;

import com.google.inject.Inject;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.incendo.cloud.context.CommandContext;
import io.github.cosmicfi.mapsquared.common.MapSquaredCommon;
import io.github.cosmicfi.mapsquared.common.command.Commander;
import io.github.cosmicfi.mapsquared.common.command.Commands;
import io.github.cosmicfi.mapsquared.common.command.MapSquaredCommand;
import io.github.cosmicfi.mapsquared.common.config.Messages;

import static org.incendo.cloud.minecraft.extras.RichDescription.richDescription;

@DefaultQualifier(NonNull.class)
public final class ReloadCommand extends MapSquaredCommand {
    private final MapSquaredCommon common;

    @Inject
    private ReloadCommand(
        final Commands commands,
        final MapSquaredCommon common
    ) {
        super(commands);
        this.common = common;
    }

    @Override
    public void register() {
        this.commands.registerSubcommand(builder ->
            builder.literal("reload")
                .commandDescription(richDescription(Messages.RELOAD_COMMAND_DESCRIPTION))
                .permission("mapsquared.command.reload")
                .handler(this::execute));
    }

    public void execute(final CommandContext<Commander> context) {
        this.common.reload(context.sender());
    }
}
