package com.example.skibidi.alliance;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;
import org.lwjgl.glfw.GLFW;

public class AllianceSummonAbility {
    public static final Identifier SUMMON_PACKET_ID = Identifier.of("skibidi", "summon_alliance");
    private static KeyBinding summonKey;

    public record SummonPayload() implements CustomPayload {
        public static final Id<SummonPayload> ID = new Id<>(SUMMON_PACKET_ID);
        public static final PacketCodec<RegistryByteBuf, SummonPayload> CODEC = PacketCodec.unit(new SummonPayload());
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public static void registerServer() {
        PayloadTypeRegistry.playC2S().register(SummonPayload.ID, SummonPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SummonPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> handleSummon(player));
        });
    }

    public static void registerClient() {
        summonKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.skibidi.summon_alliance", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.skibidi.controls"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (summonKey.wasPressed()) { if (client.player != null) ClientPlayNetworking.send(new SummonPayload()); }
        });
    }

    private static void handleSummon(ServerPlayerEntity player) {
        if (!AllianceProgressState.isBaseLiberated(player.getServerWorld()) && !player.isCreative()) {
            player.sendMessage(Text.literal("§cСначала освободите захваченную базу Камераменов!"), true);
            return;
        }
        if (player.getItemCooldownManager().isCoolingDown(AllianceItems.TITAN_CAMERA_HEART)) {
            player.sendMessage(Text.literal("§eПодкрепление Альянса ещё перезаряжается..."), true);
            return;
        }
        ServerWorld world = player.getServerWorld();
        Random rnd = world.getRandom();
        int count = rnd.nextBetween(5, 30);
        for (int i = 0; i < count; i++) {
            AllianceEntities.AllianceAllyEntity ally = AllianceEntities.ALLIANCE_ALLY.create(world);
            if (ally != null) {
                ally.configureUnit(rnd.nextInt(9), player.getUuid());
                ally.refreshPositionAndAngles(player.getX() + rnd.nextBetween(-6, 6), player.getY(), player.getZ() + rnd.nextBetween(-6, 6), player.getYaw(), 0.0f);
                world.spawnEntity(ally);
            }
        }
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL, SoundCategory.PLAYERS, 1.5f, 1.0f);
        player.sendMessage(Text.literal("§bАльянс прибыл на помощь! Призвано бойцов: §l" + count), true);
        player.getItemCooldownManager().set(AllianceItems.TITAN_CAMERA_HEART, 600);
    }
}
