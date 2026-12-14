package com.xpenchanter;

import com.xpenchanter.network.ApplyEnchantPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.SimpleChannel;

@Mod(XpEnchanter.MODID)
public class XpEnchanter {
    public static final String MODID = "xpenchanter";
    public static final int MAX_LEVEL = 400000;

    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(MODID, "main"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(PROTOCOL::equals)
            .serverAcceptedVersions(PROTOCOL::equals)
            .simpleChannel();

    public XpEnchanter() {
        CHANNEL.messageBuilder(ApplyEnchantPacket.class, 0)
                .encoder(ApplyEnchantPacket::encode)
                .decoder(ApplyEnchantPacket::decode)
                .consumerMainThread(ApplyEnchantPacket::handle)
                .add();
    }
}
