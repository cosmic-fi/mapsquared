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
public final class CancelRenderCommand extends MapSquaredCommand {
    @Inject
    private CancelRenderCommand(final Commands commands) {
        super(commands);
    }

    @Override
    public void register() {
        this.commands.registerSubcommand(builder ->
            builder.literal("cancelrender")
                .optional("world", mapWorldParser(), richDescription(Messages.OPTIONAL_WORLD_ARGUMENT_DESCRIPTION))
                .commandDescription(richDescription(Messages.CANCEL_RENDER_COMMAND_DESCRIPTION))
                .permission("mapsquared.command.cancelrender")
                .handler(this::executeCancelRender));
    }

    private void executeCancelRender(final CommandContext<Commander> context) {
        final Commander sender = context.sender();
        final MapWorldInternal world = CommandWorldResolver.resolveWorld(context);
        if (!world.renderScheduler().cancelRender()) {
            sender.sendMessage(Messages.RENDER_NOT_IN_PROGRESS.withPlaceholders(Components.worldPlaceholder(world)));
            return;
        }

        sender.sendMessage(Messages.CANCELLED_RENDER.withPlaceholders(Components.worldPlaceholder(world)));
    }
}
