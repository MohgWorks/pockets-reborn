package com.mohgworks.pockets.mixin;

import com.mohgworks.pockets.Pockets;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import org.apache.commons.lang3.math.Fraction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {
    @org.spongepowered.asm.mixin.Unique
    private static final int POCKETS_BAR_COLOR = ARGB.colorFromFloat(1.0F, 0.44F, 0.53F, 1.0F);
    @org.spongepowered.asm.mixin.Unique
    private static final int POCKETS_FULL_COLOR = ARGB.colorFromFloat(1.0F, 1.0F, 0.33F, 0.33F);

    /** A thin blue fullness bar, drawn above the durability bar like the original mod. */
    @Inject(method = "itemBar", at = @At("TAIL"))
    private void pockets$pocketBar(ItemStack stack, int x, int y, CallbackInfo ci) {
        if (!Pockets.hasPockets(stack)) return;
        BundleContents contents = Pockets.contents(stack);
        if (contents.isEmpty()) return;
        Fraction weight = contents.weight().result().orElse(Fraction.ONE);
        int width = Math.min(1 + Mth.mulAndTruncate(weight, 12), 13);
        int left = x + 2;
        int top = y + (stack.isBarVisible() ? 11 : 13);
        GuiGraphicsExtractor self = (GuiGraphicsExtractor) (Object) this;
        self.fill(GuiPipeline.DEFAULT, left, top, left + 13, top + 2, 0xFF000000);
        self.fill(GuiPipeline.DEFAULT, left, top, left + width, top + 1,
                weight.compareTo(Fraction.ONE) >= 0 ? POCKETS_FULL_COLOR : POCKETS_BAR_COLOR);
    }
}
