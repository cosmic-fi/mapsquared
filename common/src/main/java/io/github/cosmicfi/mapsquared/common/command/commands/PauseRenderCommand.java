package io.github.cosmicfi.mapsquared.common.command.commands;

import com.google.inject.Inject;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.incendo.cloud.context.CommandContext;
import io.github.cosmicfi.mapsquared.common.command.CommandWorldResolver;
import io.github.cosmicfi.mapsquared.common.command.Commander;
import io.github.cosmicfi.mapsquared.common.command.Commands;
import io.github.cosmicfi.mapsquared.common.command.MapSquaredCommand;
import io.github.cosmicfi.mapsquared.common.config.Messages;
import io.github.cosmicfi.mapsquared.common.util.text.Components;
import io.github.cosmicfi.mapsquared.common.world.MapWorldInternal;

import static org.incendo.cloud.minecraft.extras.RichDescription.richDescription;
import static io.github.cosmicfi.mapsquared.common.command.argument.parser.MapWorldParser.mapWorldParser;

@DefaultQualifier(NonNull.class)
public final class PauseRenderCommand extends MapSquaredCommand {
    @Inject
    private PauseRenderCommand(final Commands commands) {
        super(commands);
    }

    @Override
    public void register() {
        this.commands.registerSubcommand(builder ->
            builder.literal("pauserender")
                .optional("world", mapWorldParser(), richDescription(Messages.OPTIONAL_WORLD_ARGUMENT_DESCRIPTION))
                .commandDescription(richDescription(Messages.PAUSE_RENDER_COMMAND_DESCRIPTION))
                .permission("mapsquared.command.pauserender")
                .handler(this::executePauseRender));
    }

    private void executePauseRender(final CommandContext<Commander> context) {
        final Commander sender = context.sender();
        final MapWorldInternal world = CommandWorldResolver.resolveWorld(context);

        world.renderScheduler().pauseRenders(!world.renderScheduler().rendersPaused());

        if (world.renderScheduler().rendersPaused()) {
            sender.sendMessage(Messages.PAUSED_RENDER.withPlaceholders(Components.worldPlaceholder(world)));
        } else {
            sender.sendMessage(Messages.UNPAUSED_RENDER.withPlaceholders(Components.worldPlaceholder(world)));
        }
    }
}
