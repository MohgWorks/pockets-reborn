package com.mohgworks.pockets.mixin;

import com.mohgworks.pockets.Pockets;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.component.BundleContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemMixin {
    /**
     * Right-click an item onto pocketed armor to put it in. Right-click the armor with an
     * empty cursor to take the last item out.
     */
    @Inject(method = "overrideOtherStackedOnMe", at = @At("HEAD"), cancellable = true)
    private void pockets$stackOnArmor(ItemStack self, ItemStack other, Slot slot, ClickAction action, Player player,
                                      SlotAccess carried, CallbackInfoReturnable<Boolean> cir) {
        if (action != ClickAction.SECONDARY || !Pockets.hasPockets(self) || !slot.allowModification(player)) return;
        BundleContents.Mutable contents = Pockets.contents(self).asMutable();
        if (other.isEmpty()) {
            ItemStack removed = contents.removeOne();
            if (removed == null) return;
            Pockets.playRemoveOneSound(player);
            carried.set(removed);
        } else {
            if (!Pockets.isAllowedInPockets(other)) return;
            if (contents.tryInsert(other) <= 0) {
                // Full: swallow the click so the armor and the cursor item don't swap.
                cir.setReturnValue(true);
                return;
            }
            Pockets.playInsertSound(player);
        }
        self.set(DataComponents.BUNDLE_CONTENTS, contents.toImmutable());
        if (player.containerMenu != null) {
            player.containerMenu.slotsChanged(player.getInventory());
        }
        cir.setReturnValue(true);
    }

    @Inject(method = "getTooltipImage", at = @At("HEAD"), cancellable = true)
    private void pockets$tooltip(ItemStack stack, CallbackInfoReturnable<Optional<TooltipComponent>> cir) {
        if (!Pockets.hasPockets(stack)) return;
        BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (contents != null && !contents.isEmpty()) {
            cir.setReturnValue(Optional.of(new BundleTooltip(contents)));
        }
    }

    /** Spill the pockets when the armor's item entity is destroyed (lava, cactus...). */
    @Inject(method = "onDestroyed", at = @At("HEAD"))
    private void pockets$spill(ItemEntity entity, CallbackInfo ci) {
        ItemStack stack = entity.getItem();
        BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (contents != null && !contents.isEmpty() && stack.is(Pockets.HAS_POCKETS)) {
            stack.set(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
            ItemUtils.onContainerDestroyed(entity, contents.itemCopies());
        }
    }
}
