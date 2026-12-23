package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.Hooks;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class ChatPrefix {
    private ChatPrefix() {
    }

    public static Component apply(Component message) {
        String prefix = Hooks.chatPrefix();
        if (prefix == null) {
            return message;
        }
        return Component.empty().append(Component.literal(prefix).withStyle(ChatFormatting.GRAY)).append(message);
    }
}
