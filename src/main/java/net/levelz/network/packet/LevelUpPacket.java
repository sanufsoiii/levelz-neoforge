package net.levelz.network.packet;

import net.levelz.LevelzMain;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Request a LevelZ level up with vanilla XP.
 * Used by the skill screen when useIndependentExp is disabled.
 *
 * @param levels amount of levels to buy
 */
public record LevelUpPacket(int levels) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<LevelUpPacket> PACKET_ID = new CustomPacketPayload.Type<>(LevelzMain.identifierOf("level_up_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LevelUpPacket> PACKET_CODEC = StreamCodec.ofMember((value, buf) -> {
        buf.writeInt(value.levels);
    }, buf -> new LevelUpPacket(buf.readInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }

}
