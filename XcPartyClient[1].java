package com.example.xcparty.client;

import com.example.xcparty.PartyMemberEntity;
import com.example.xcparty.XcParty;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = XcParty.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class XcPartyClient {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(XcParty.PARTY_MEMBER.get(), Renderer::new);
    }

    static class Renderer extends HumanoidMobRenderer<PartyMemberEntity, HumanoidModel<PartyMemberEntity>> {
        Renderer(EntityRendererProvider.Context ctx) {
            super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5f);
        }
        @Override
        public ResourceLocation getTextureLocation(PartyMemberEntity e) {
            ResourceLocation s = ClientSkins.get(e.getSkin());
            return s != null ? s : ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png");
        }
    }
}
