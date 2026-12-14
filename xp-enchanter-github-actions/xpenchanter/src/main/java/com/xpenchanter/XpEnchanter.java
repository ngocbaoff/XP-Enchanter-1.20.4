package com.xpenchanter;

import com.xpenchanter.network.ApplyEnchantPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod(XpEnchanter.MODID)
public class XpEnchanter {
    public static final String MODID = "xpenchanter";
    public static final int MAX_LEVEL = 400000;

    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public XpEnchanter() {
        CHANNEL.registerMessage(0, ApplyEnchantPacket.class,
                ApplyEnchantPacket::encode, ApplyEnchantPacket::decode, ApplyEnchantPacket::handle);
    }
}
