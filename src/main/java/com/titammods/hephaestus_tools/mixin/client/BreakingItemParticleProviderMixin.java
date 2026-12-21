package com.titammods.hephaestus_tools.mixin.client;

import com.titammods.hephaestus_tools.client.PartColorHandler;
import com.titammods.hephaestus_tools.client.ToolColorHandler;
import com.titammods.hephaestus_tools.tools.item.ModifiableItem;
import com.titammods.hephaestus_tools.tools.part.ToolPartItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BreakingItemParticle.Provider.class)
public abstract class BreakingItemParticleProviderMixin {

    @Inject(method = "createParticle(Lnet/minecraft/core/particles/ItemParticleOption;Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/util/RandomSource;)Lnet/minecraft/client/particle/Particle;",
            at = @At("RETURN"))
    private void hephaestusTools$tintParticle(ItemParticleOption options, ClientLevel level, double x, double y, double z,
                                              double xAux, double yAux, double zAux, RandomSource random,
                                              CallbackInfoReturnable<Particle> cir) {
        if (!(cir.getReturnValue() instanceof SingleQuadParticle particle)) return;
        ItemStackTemplate template = options.getItem();
        Item item = template.item().value();
        int color;
        if (item instanceof ModifiableItem) color = ToolColorHandler.INSTANCE.getParticleColor(template.create());
        else if (item instanceof ToolPartItem) color = PartColorHandler.INSTANCE.getColor(template.create(), 0);
        else return;
        particle.setColor(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color));
    }
}
