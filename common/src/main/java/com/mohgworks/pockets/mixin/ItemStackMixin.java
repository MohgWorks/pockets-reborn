package com.mohgworks.pockets.mixin;

import com.mohgworks.pockets.Pockets;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * When pocketed armor breaks, drop what was inside instead of deleting it.
 * Vanilla (Fabric) has applyDamage(int, ServerPlayer, Consumer); NeoForge also has a
 * LivingEntity overload, so both are targeted and each is optional.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "applyDamage(ILnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"), require = 0)
    private void pockets$dropOnBreak(int newDamage, @Nullable ServerPlayer player, Consumer<ItemStack> onBreak, CallbackInfo ci) {
        Pockets.spillOnBreak((ItemStack) (Object) this, player);
    }

    @Inject(method = "applyDamage(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"), require = 0)
    private void pockets$dropOnBreakLiving(int newDamage, @Nullable LivingEntity owner, Consumer<ItemStack> onBreak, CallbackInfo ci) {
        Pockets.spillOnBreak((ItemStack) (Object) this, owner);
    }
}
