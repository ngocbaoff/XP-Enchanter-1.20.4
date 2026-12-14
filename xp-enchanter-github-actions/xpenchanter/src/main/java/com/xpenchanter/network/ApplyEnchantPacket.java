package com.xpenchanter.network;

import com.xpenchanter.XpEnchanter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
import java.util.function.Supplier;

/** Client -> server: "set enchantment X to level N on the item in my main hand". */
public class ApplyEnchantPacket {
    public final ResourceLocation id;
    public final int level;

    public ApplyEnchantPacket(ResourceLocation id, int level) {
        this.id = id;
        this.level = level;
    }

    public static void encode(ApplyEnchantPacket msg, FriendlyByteBuf buf) {
        buf.writeResourceLocation(msg.id);
        buf.writeVarInt(msg.level);
    }

    public static ApplyEnchantPacket decode(FriendlyByteBuf buf) {
        return new ApplyEnchantPacket(buf.readResourceLocation(), buf.readVarInt());
    }

    public static void handle(ApplyEnchantPacket msg, Supplier<NetworkEvent.Context> sup) {
        NetworkEvent.Context ctx = sup.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                apply(player, msg.id, msg.level);
            }
        });
        ctx.setPacketHandled(true);
    }

    /** All validation happens here on the server; never trust the client. */
    private static void apply(ServerPlayer player, ResourceLocation id, int level) {
        if (level < 0 || level > XpEnchanter.MAX_LEVEL) return;

        Enchantment ench = ForgeRegistries.ENCHANTMENTS.getValue(id);
        if (ench == null) return;

        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty() || !ench.canEnchant(stack)) return;

        Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(stack);

        // Level 0 = remove the enchantment (free).
        if (level == 0) {
            if (map.remove(ench) != null) {
                EnchantmentHelper.setEnchantments(map, stack);
                player.containerMenu.broadcastChanges();
            }
            return;
        }

        // Cost: exactly 1 experience point per action (free in creative).
        if (!player.isCreative()) {
            boolean hasXp = player.experienceLevel > 0 || player.totalExperience > 0;
            if (!hasXp) {
                player.displayClientMessage(Component.translatable("msg.xpenchanter.no_xp"), true);
                return;
            }
            player.giveExperiencePoints(-1);
        }

        map.put(ench, level);
        EnchantmentHelper.setEnchantments(map, stack);
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
    }
}
