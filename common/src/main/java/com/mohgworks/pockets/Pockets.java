package com.mohgworks.pockets;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;

/**
 * Pockets: armor in the {@code pockets:has_pockets} item tag stores items like a bundle.
 * Contents live in the vanilla bundle_contents component, so they save, sync and
 * nest inside real bundles with no extra work.
 */
public final class Pockets {
    public static final String MOD_ID = "pockets";
    public static final TagKey<Item> HAS_POCKETS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "has_pockets"));
    public static final TagKey<Item> BLACKLIST = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "pocket_blacklist"));

    private Pockets() {}

    public static boolean hasPockets(ItemStack stack) {
        return !stack.isEmpty() && stack.getCount() == 1 && stack.is(HAS_POCKETS);
    }

    public static boolean isAllowedInPockets(ItemStack stack) {
        return !stack.is(BLACKLIST) && BundleContents.canItemBeInBundle(stack);
    }

    public static BundleContents contents(ItemStack stack) {
        return stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
    }

    /** Drops the pocket contents of a breaking armor piece at its owner. */
    public static void spillOnBreak(ItemStack stack, LivingEntity owner) {
        if (owner == null || owner.level().isClientSide() || !hasPockets(stack)) return;
        BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (contents == null || contents.isEmpty()) return;
        stack.set(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        contents.itemCopies().forEach(item -> owner.drop(item, true, Prediction.SERVER_ONLY));
        playDropContentsSound(owner);
    }

    public static void playRemoveOneSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    public static void playInsertSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    public static void playDropContentsSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_DROP_CONTENTS, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }
}
