package com.example.skibidi.alliance;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

public class AllianceClientRenderers {
    public static void registerClient() {
        EntityRendererRegistry.register(AllianceEntities.SKIBIDI_MUTANT_BOSS, ctx ->
                new MobEntityRenderer<>(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER)), 1.0f) {
                    @Override public Identifier getTexture(AllianceEntities.SkibidiMutantBossEntity entity) {
                        return Identifier.of("skibidi", "textures/entity/skibidi_mutant_boss.png");
                    }
                });

        EntityRendererRegistry.register(AllianceEntities.ALLIANCE_ALLY, ctx ->
                new BipedEntityRenderer<>(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER)), 0.5f) {
                    @Override public Identifier getTexture(AllianceEntities.AllianceAllyEntity entity) {
                        int t = entity.getUnitType() % 3;
                        if (t == 1) return Identifier.of("skibidi", "textures/entity/speakerman_ally.png");
                        if (t == 2) return Identifier.of("skibidi", "textures/entity/tvman_ally.png");
                        return Identifier.of("skibidi", "textures/entity/cameraman_ally.png");
                    }
                });
    }
}
