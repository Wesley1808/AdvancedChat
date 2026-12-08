package me.wesley1808.advancedchat.impl.channels;

import me.wesley1808.advancedchat.api.AdvancedChatEvents;
import me.wesley1808.advancedchat.impl.data.AdvancedChatData;
import me.wesley1808.advancedchat.impl.data.DataManager;
import me.wesley1808.advancedchat.impl.utils.Socialspy;
import me.wesley1808.advancedchat.impl.utils.Util;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;

import java.time.Instant;
import java.util.List;
import java.util.function.Predicate;

public class ChannelMessageHandler {

    public static boolean handleChannelMessage(PlayerChatMessage message, ServerPlayer sender, ChatType.Bound type) {
        if (!type.chatType().is(ChatType.CHAT.identifier())) {
            // Command messages are always global
            return true;
        }

        AdvancedChatData data = DataManager.get(sender);
        if (data.channel == null) {
            // Chat messages in the global channel
            return true;
        }

        broadcastChannelMessage(data.channel, message, sender::shouldFilterMessageTo, sender, type);
        return false;
    }

    private static void broadcastChannelMessage(ChatChannel channel, PlayerChatMessage message, Predicate<ServerPlayer> isFiltered, ServerPlayer sender, ChatType.Bound type) {
        MinecraftServer server = sender.level().getServer();
        boolean trusted = message.hasSignature() && !message.hasExpiredServer(Instant.now());

        server.logChatMessage(message.decoratedContent(), type, trusted ? null : "Not Secure");
        AdvancedChatEvents.CHANNEL_MESSAGE.invoker().onChannelMessage(channel, message, sender, type);

        List<ServerPlayer> receivers = Util.filterIgnored(channel, sender, server.getPlayerList().getPlayers());
        if (!receivers.isEmpty()) {
            receivers = Util.filterByChannel(channel, sender, receivers);
            Socialspy.send(sender, receivers, message);
        }

        OutgoingChatMessage tracked = OutgoingChatMessage.create(message);
        boolean wasFullyFiltered = false;

        for (ServerPlayer player : receivers) {
            boolean filtered = isFiltered.test(player);
            player.sendChatMessage(tracked, filtered, type);
            wasFullyFiltered |= filtered && message.isFullyFiltered();
        }

        if (wasFullyFiltered) {
            sender.sendSystemMessage(PlayerList.CHAT_FILTERED_FULL);
        }
    }
}
