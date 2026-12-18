package fr.kuramo.paidquests;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Check the base Sophisticated Backpacks item without mutating its components.
 * The upstream 3.26.25.2272 BackpackWrapper caches slot counts automatically,
 * so a freshly given/crafted item is not identical to new ItemStack(item).
 * Only those two caches are ignored. In particular we retain storage_uuid,
 * legacy custom data, linked storage metadata, render data and all other
 * components. An unknown difference fails closed rather than losing items.
 */
public final class BackpackGuard {
    private BackpackGuard() {}

    public static boolean isUnusedBaseBackpack(ItemStack stack) {
        if (stack.isEmpty() || !ResourceLocation.parse("sophisticatedbackpacks:backpack")
            .equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
            return false;
        }
        // Never strip metadata from the actual stack or the staged transaction.
        ItemStack candidate = stack.copy();
        ItemStack pristine = new ItemStack(stack.getItem());
        for (String id : BackpackPolicy.VOLATILE_CAPACITY_COMPONENTS) {
            var component = BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.parse(id));
            if (component == null) {
                // Unexpected dependency version: fall back to the old conservative check.
                return ItemStack.isSameItemSameComponents(stack, pristine);
            }
            candidate.remove(component);
        }
        // The freshly constructed stack starts with no backpack capacity cache.
        // Remove the same cache components from the reference as well.
        for (String id : BackpackPolicy.VOLATILE_CAPACITY_COMPONENTS) {
            var component = BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.parse(id));
            pristine.remove(component);
        }
        return ItemStack.isSameItemSameComponents(candidate, pristine);
    }
}
