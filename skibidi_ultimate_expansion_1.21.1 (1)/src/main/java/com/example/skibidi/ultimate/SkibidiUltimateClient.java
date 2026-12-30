package com.example.skibidi.ultimate;

import com.example.skibidi.alliance.AllianceClientRenderers;
import com.example.skibidi.alliance.AllianceSummonAbility;

public class SkibidiUltimateClient {
    public static void registerClient() {
        AllianceSummonAbility.registerClient();
        AllianceClientRenderers.registerClient();
    }
}
