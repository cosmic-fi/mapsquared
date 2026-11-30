package io.github.cosmicfi.mapsquared.common.command.commands;

import com.google.inject.Inject;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.incendo.cloud.context.CommandContext;
import io.github.cosmicfi.mapsquared.common.command.CommandWorldResolver;
import io.github.cosmicfi.mapsquared.common.command.Commander;
import io.github.cosmicfi.mapsquared.common.command.Commands;
import io.github.cosmicfi.mapsquared.common.command.PlayerCommander;
import io.github.cosmicfi.mapsquared.common.command.MapSquaredCommand;
import io.github.cosmicfi.mapsquared.common.config.Messages;
import io.github.cosmicfi.mapsquared.common.util.text.Components;
import io.github.cosmicfi.mapsquared.common.world.MapWorldInternal;

import static org.incendo.cloud.minecraft.extras.RichDescription.richDescription;
import static io.github.cosmicfi.mapsquared.common.command.argument.parser.MapWorldParser.mapWorldParser;

@DefaultQualifier(NonNull.class)
public final class FullRenderCommand extends MapSquaredCommand {
    @Inject
    private FullRenderCommand(final Commands commands) {
        super(commands);
    }

    @Override
    public void register() {
        this.commands.registerSubcommand(builder ->
            builder.literal("fullrender")
                .optional("world", mapWorldParser(), richDescription(Messages.OPTIONAL_WORLD_ARGUMENT_DESCRIPTION))
                .commandDescription(richDescription(Messages.FULLRENDER_COMMAND_DESCRIPTION))
                .permission("mapsquared.command.fullrender")
                .handler(this::executeFullRender));
    }

    private void executeFullRender(final CommandContext<Commander> context) {
        final Commander sender = context.sender();
        final MapWorldInternal world = CommandWorldResolver.resolveWorld(context);
        if (!world.renderScheduler().startFullRender()) {
            sender.sendMessage(Messages.RENDER_IN_PROGRESS.withPlaceholders(Components.worldPlaceholder(world)));
            return;
        }

        if (sender instanceof PlayerCommander) {
            sender.sendMessage(Components.miniMessage(Messages.LOG_STARTED_FULLRENDER, Components.worldPlaceholder(world)));
        }
    }
}
