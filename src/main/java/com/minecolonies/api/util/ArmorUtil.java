package com.minecolonies.api.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;
import org.jetbrains.annotations.Nullable;

/**
 * Replaces the 1.21.1 ArmorItem checks: since 1.21.2 armor is any item that is equippable in a humanoid armor slot;
 * like ArmorItem, only items that give armor points count (not pumpkins, skulls or elytra).
 */
public final class ArmorUtil
{
    private ArmorUtil()
    {
    }

    public static boolean isArmor(final ItemStack stack)
    {
        if (stack.isEmpty() || stack.has(DataComponents.GLIDER))
        {
            return false;
        }
        final Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot().getType() != EquipmentSlot.Type.HUMANOID_ARMOR)
        {
            return false;
        }
        final ItemAttributeModifiers modifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        return modifiers.modifiers().stream().anyMatch(entry -> entry.attribute().equals(Attributes.ARMOR));
    }

    public static boolean isArmor(final Item item)
    {
        return isArmor(item.getDefaultInstance());
    }

    /**
     * @return the armor slot of the stack, or null if it is not armor.
     */
    @Nullable
    public static EquipmentSlot slot(final ItemStack stack)
    {
        final Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable == null ? null : equippable.slot();
    }

    @Nullable
    public static EquipmentSlot slot(final Item item)
    {
        return slot(item.getDefaultInstance());
    }
}
