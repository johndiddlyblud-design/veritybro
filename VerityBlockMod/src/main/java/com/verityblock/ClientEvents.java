package com.verityblock;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Verity.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void bake(ModelEvent.ModifyBakingResult e) {
        e.getModels().replaceAll((k, m) ->
                k.getNamespace().equals(Verity.ID) && k.getPath().equals("verity_block") ? new SphereModel(m) : m);
    }
}
