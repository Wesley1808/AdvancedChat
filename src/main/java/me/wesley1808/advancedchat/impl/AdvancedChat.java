package me.wesley1808.advancedchat.impl;

import com.mojang.logging.LogUtils;
import eu.pb4.styledchat.StyledChatEvents;
import me.wesley1808.advancedchat.impl.channels.ChannelMessageHandler;
import me.wesley1808.advancedchat.impl.channels.Channels;
import me.wesley1808.advancedchat.impl.commands.*;
import me.wesley1808.advancedchat.impl.config.ConfigManager;
import me.wesley1808.advancedchat.impl.data.DataManager;
import me.wesley1808.advancedchat.impl.predicates.Predicates;
import me.wesley1808.advancedchat.impl.utils.Filter;
import me.wesley1808.advancedchat.impl.utils.ModCompat;
import me.wesley1808.advancedchat.impl.utils.PlaceHolders;
import me.wesley1808.advancedchat.impl.utils.Util;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

public class AdvancedChat implements ModInitializer {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Identifier POST_PHASE = Identifier.fromNamespaceAndPath("advancedchat", "post_phase");

    public static Logger getLogger() {
        return LOGGER;
    }

    @Override
    public void onInitialize() {
        LOGGER.info("[AdvancedChat] Initializing...");
        Predicates.register();
        DataManager.initialize();
        PlaceHolders.register();

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            ConfigManager.load();
            Channels.register();
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> {
            AdvancedChatCommands.register(dispatcher);
            ChatCommand.register(dispatcher);
            IgnoreCommand.register(dispatcher);
            SocialspyCommand.register(dispatcher);
            ReplyCommand.register(dispatcher);
        });

        ServerMessageEvents.ALLOW_CHAT_MESSAGE.addPhaseOrdering(Event.DEFAULT_PHASE, POST_PHASE);
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, type) ->
                Util.canSendChatMessage(sender, message, false) && !Util.shouldHideMessage(sender, message)
        );

        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register(POST_PHASE, ChannelMessageHandler::handleChannelMessage);

        if (ModCompat.STYLEDCHAT) {
            StyledChatEvents.PRE_MESSAGE_CONTENT.register((message, context) -> context.hasPlayer() && Filter.isEnabled()
                    ? Filter.process(message).filteredOrEmpty()
                    : message
            );
        }
    }
}