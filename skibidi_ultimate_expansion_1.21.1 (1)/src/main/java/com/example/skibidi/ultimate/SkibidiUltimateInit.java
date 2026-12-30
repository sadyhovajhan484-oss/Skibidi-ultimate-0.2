package com.example.skibidi.ultimate;

import com.example.skibidi.alliance.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class SkibidiUltimateInit {
    public static final SoundEvent LASER_FIRE = registerSound("laser_fire");
    public static final SoundEvent ROCKET_LAUNCH = registerSound("rocket_launch");
    public static final SoundEvent BUNKER_DOOR_OPEN = registerSound("bunker_door_open");
    public static final SoundEvent SCIENTIST_INTRO = registerSound("scientist_intro");
    public static final SoundEvent BASE_LIBERATED = registerSound("base_liberated");
    public static final SoundEvent ALLIANCE_HORN = registerSound("alliance_horn");

    private static SoundEvent registerSound(String name) {
        Identifier id = Identifier.of("skibidi", name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void registerCommon() {
        AllianceItems.register();
        AllianceEntities.register();
        AllianceUpgradeTableBlock.register();
        AllianceSummonAbility.registerServer();
        CameraBaseStructure.register();
        CameraBaseGenerator.registerCommand();
    }
}
