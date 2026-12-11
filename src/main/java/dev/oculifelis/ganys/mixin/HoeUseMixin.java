package dev.oculifelis.ganys.mixin;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.config.GanysConfig;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
abstract class HoeUseMixin {
    @Unique
    private static final ResourceKey<BlockTransformer> ganys$TILL_NETHERRACK =
            ResourceKey.create(Registries.BLOCK_TRANSFORMER, GanysCollection.id("till_netherrack"));

    @Inject(method = "useOn", at = @At("RETURN"), cancellable = true)
    private void ganys$tillNetherrack(UseOnContext context, CallbackInfoReturnable<InteractionResult> result) {
        if (result.getReturnValue() != InteractionResult.PASS || !GanysConfig.enabled("tilled_netherrack")) {
            return;
        }
        var tool = context.getItemInHand().get(DataComponents.BLOCK_TRANSFORMER);
        if (tool == null || !tool.is(BlockTransformers.HOE)) {
            return;
        }
        context.getLevel().registryAccess().lookupOrThrow(Registries.BLOCK_TRANSFORMER).get(ganys$TILL_NETHERRACK)
                .ifPresent(rules -> result.setReturnValue(rules.value().transformBlock(context, rules)));
    }
}
