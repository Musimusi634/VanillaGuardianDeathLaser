// Includes code from DraconicEvolution (ClientPacketHandler)

package io.github.musimusi634.guardiandeathlaser.network;

import io.github.musimusi634.guardiandeathlaser.GuardianDeathLaserMod;
import io.github.musimusi634.guardiandeathlaser.interfaces.IGuardianMixin;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public class GuardianDeathLaserNetwork {
    public static final String PROTOCOL_VERSION = "1";
    private static int id = 0;
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(GuardianDeathLaserMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void register() {
        CHANNEL.registerMessage(
                id++,
                GuardianLaserPacket.class,
                GuardianLaserPacket::encode,
                GuardianLaserPacket::decode,
                GuardianLaserPacket::handle
                );
        CHANNEL.registerMessage(
                id++,
                GuardianLaserStopPacket.class,
                GuardianLaserStopPacket::encode,
                GuardianLaserStopPacket::decode,
                GuardianLaserStopPacket::handle
        );
    }
    public static class GuardianLaserPacket {
        private final int guardianId;
        private final int chargeTime;
        private final int chargedTime;

        public GuardianLaserPacket(int guardianId, int chargeTime, int chargedTime) {
            this.guardianId = guardianId;
            this.chargedTime = chargedTime;
            this.chargeTime = chargeTime;

        }

        public void encode(FriendlyByteBuf buf) {
            buf.writeInt(guardianId);
            buf.writeInt(chargeTime);
            buf.writeInt(chargedTime);
        }
        public static GuardianLaserPacket decode(FriendlyByteBuf buf) {
            return new GuardianLaserPacket(buf.readInt(),buf.readInt(),buf.readInt());
        }

        public static void handle(GuardianLaserPacket packet, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handlePacket(packet.guardianId, packet.chargeTime, packet.chargedTime))
            );
            ctx.get().setPacketHandled(true);
        }

        private static void handlePacket(int guardianId,int chargeTime,int chargedTime) {
            Level level = Minecraft.getInstance().level;
            if (level == null) return;
            Entity entity = level.getEntity(guardianId);
            if (!(entity instanceof IGuardianMixin guardian)) return;
            guardian.vanillaGuardianDeathLaser$syncProgress(chargeTime,chargedTime);
        }
    }

    public static class GuardianLaserStopPacket {
        private final int guardianId;

        public GuardianLaserStopPacket(int guardianId) {
            this.guardianId = guardianId;
        }

        public void encode(FriendlyByteBuf buf) {
            buf.writeInt(guardianId);
        }
        public static GuardianLaserStopPacket decode(FriendlyByteBuf buf) {
            return new GuardianLaserStopPacket(buf.readInt());
        }

        public static void handle(GuardianLaserStopPacket packet, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handlePacket(packet.guardianId))
            );
            ctx.get().setPacketHandled(true);
        }

        private static void handlePacket(int guardianId) {
            Level level = Minecraft.getInstance().level;
            if (level == null) return;
            Entity entity = level.getEntity(guardianId);
            if (entity == null) return;
            if (!(entity instanceof IGuardianMixin guardian)) return;
            guardian.vanillaGuardianDeathLaser$endLaser();
        }
    }
}
