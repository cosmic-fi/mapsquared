package io.github.cosmicfi.mapsquared.common.command;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Singleton;
import io.leangen.geantyref.TypeToken;
import java.util.List;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.incendo.cloud.Command;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.key.CloudKey;
import io.github.cosmicfi.mapsquared.common.command.commands.CancelRenderCommand;
import io.github.cosmicfi.mapsquared.common.command.commands.ConfirmCommand;
import io.github.cosmicfi.mapsquared.common.command.commands.FullRenderCommand;
import io.github.cosmicfi.mapsquared.common.command.commands.HelpCommand;
import io.github.cosmicfi.mapsquared.common.command.commands.HideShowCommands;
import io.github.cosmicfi.mapsquared.common.command.commands.LinkCommand;
import io.github.cosmicfi.mapsquared.common.command.commands.PauseRenderCommand;
import io.github.cosmicfi.mapsquared.common.command.commands.ProgressLoggingCommand;
import io.github.cosmicfi.mapsquared.common.command.commands.RadiusRenderCommand;
import io.github.cosmicfi.mapsquared.common.command.commands.ReloadCommand;
import io.github.cosmicfi.mapsquared.common.command.commands.ResetMapCommand;
import io.github.cosmicfi.mapsquared.common.config.Config;
import io.github.cosmicfi.mapsquared.common.config.ConfigManager;
import io.github.cosmicfi.mapsquared.common.player.AbstractPlayerManager;
import io.github.cosmicfi.mapsquared.common.server.ServerAccess;
import io.github.cosmicfi.mapsquared.common.world.WorldManager;

@DefaultQualifier(NonNull.class)
@Singleton
public final class Commands {
    public static final CloudKey<AbstractPlayerManager> PLAYER_MANAGER = createTypeKey(AbstractPlayerManager.class);
    public static final CloudKey<ServerAccess> SERVER_ACCESS = createTypeKey(ServerAccess.class);
    public static final CloudKey<ConfigManager> CONFIG_MANAGER = createTypeKey(ConfigManager.class);
    public static final CloudKey<WorldManager> WORLD_MANAGER = createTypeKey(WorldManager.class);

    private final Injector injector;
    private final CommandManager<Commander> commandManager;

    @Inject
    private Commands(
        final Injector injector,
        final PlatformCommands platformCommands,
        final ExceptionHandler exceptionHandler,
        final AbstractPlayerManager playerManager,
        final ServerAccess serverAccess,
        final ConfigManager configManager,
        final WorldManager worldManager
    ) {
        this.injector = injector;
        this.commandManager = platformCommands.createCommandManager();

        this.commandManager.registerCommandPreProcessor(preprocessContext -> {
            final CommandContext<Commander> commandContext = preprocessContext.commandContext();
            commandContext.store(PLAYER_MANAGER, playerManager);
            commandContext.store(SERVER_ACCESS, serverAccess);
            commandContext.store(CONFIG_MANAGER, configManager);
            commandContext.store(WORLD_MANAGER, worldManager);
        });

        exceptionHandler.registerExceptionHandlers(this.commandManager);
    }

    public void registerCommands() {
        final List<Class<? extends MapSquaredCommand>> commands = List.of(
            HelpCommand.class,
            ReloadCommand.class,
            ConfirmCommand.class,
            FullRenderCommand.class,
            CancelRenderCommand.class,
            PauseRenderCommand.class,
            ResetMapCommand.class,
            ProgressLoggingCommand.class,
            RadiusRenderCommand.class,
            HideShowCommands.class,
            LinkCommand.class
        );

        for (final Class<? extends MapSquaredCommand> command : commands) {
            this.injector.getInstance(command).register();
        }
    }

    public void register(final Command.Builder<? extends Commander> builder) {
        this.commandManager.command(builder);
    }

    public void registerSubcommand(final Function<Command.Builder<Commander>, Command.Builder<? extends Commander>> builderModifier) {
        this.register(builderModifier.apply(this.rootBuilder()));
    }

    public Command.Builder<Commander> rootBuilder() {
        return this.commandManager.commandBuilder(
            Config.MAIN_COMMAND_LABEL,
            Description.of(String.format("mapsquared command. '/%s help'", Config.MAIN_COMMAND_LABEL)),
            Config.MAIN_COMMAND_ALIASES.toArray(String[]::new)
        );
    }

    public CommandManager<Commander> commandManager() {
        return this.commandManager;
    }

    private static <T> CloudKey<T> createTypeKey(final Class<T> type) {
        return CloudKey.of("mapsquared-" + type.getName(), TypeToken.get(type));
    }
}
