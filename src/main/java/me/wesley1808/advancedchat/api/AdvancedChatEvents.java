package me.wesley1808.advancedchat.api;

import me.wesley1808.advancedchat.impl.channels.ChatChannel;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;

public class AdvancedChatEvents {

    public static final Event<ChannelMessageEvent> CHANNEL_MESSAGE = EventFactory.create(ChannelMessageEvent.class);

    public static final Event<MessageFilteredEvent> MESSAGE_FILTERED = EventFactory.create(MessageFilteredEvent.class);

    @FunctionalInterface
    public interface ChannelMessageEvent {
        void onChannelMessage(ChatChannel channel, PlayerChatMessage message, ServerPlayer sender, ChatType.Bound type);
    }

    @FunctionalInterface
    public interface MessageFilteredEvent {
        void onMessageFiltered(ServerPlayer sender, String message);
    }
}
