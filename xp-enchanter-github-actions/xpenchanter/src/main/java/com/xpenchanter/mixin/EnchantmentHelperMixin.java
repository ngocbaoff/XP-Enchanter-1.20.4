package com.xpenchanter.mixin;

import com.xpenchanter.XpEnchanter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla stores the enchantment level as a 16-bit short and clamps it to 0..255 when reading.
 * To allow levels up to 400000 we store it as an int and clamp to MAX_LEVEL when reading.
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    @Inject(method = "getEnchantmentLevel(Lnet/minecraft/nbt/CompoundTag;)I",
            at = @At("HEAD"), cancellable = true)
    private static void xpenchanter$readLevel(CompoundTag tag, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(Mth.clamp(tag.getInt("lvl"), 0, XpEnchanter.MAX_LEVEL));
    }

    @Inject(method = "storeEnchantment(Lnet/minecraft/resources/ResourceLocation;I)Lnet/minecraft/nbt/CompoundTag;",
            at = @At("RETURN"))
    private static void xpenchanter$writeLevel(ResourceLocation id, int level,
                                               CallbackInfoReturnable<CompoundTag> cir) {
        cir.getReturnValue().putInt("lvl", Mth.clamp(level, 0, XpEnchanter.MAX_LEVEL));
    }
}
