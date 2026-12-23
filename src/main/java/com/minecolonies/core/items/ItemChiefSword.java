package com.minecolonies.core.items;

import com.minecolonies.api.entity.mobs.RaiderMobUtils;
import com.minecolonies.api.entity.mobs.barbarians.AbstractEntityBarbarianRaider;
import com.minecolonies.api.items.IChiefSwordItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import static com.minecolonies.api.util.constant.Constants.GLOW_EFFECT_DISTANCE;
import static com.minecolonies.api.util.constant.Constants.GLOW_EFFECT_DURATION;

/**
 * Class handling the Chief Sword item.
 */
public class ItemChiefSword extends Item implements IChiefSwordItem
{
    private static final int LEVITATION_EFFECT_DURATION   = 20 * 10;
    private static final int LEVITATION_EFFECT_MULTIPLIER = 2;

    /**
     * Constructor method for the Chief Sword Item
     *
     * @param properties the properties.
     */
    public ItemChiefSword(final Properties properties)
    {
        // 26.1: sword stats come from Item.Properties#sword, set in ModItemsInitializer
        super(properties);
    }

    @Override
    public void inventoryTick(final ItemStack stack, final net.minecraft.server.level.ServerLevel worldIn, final Entity entityIn, @org.jetbrains.annotations.Nullable final net.minecraft.world.entity.EquipmentSlot slot)
    {
        if (entityIn instanceof Player && slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND)
        {
            RaiderMobUtils.getBarbariansCloseToEntity(entityIn, GLOW_EFFECT_DISTANCE)
                .forEach(entity -> entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW_EFFECT_DURATION, 0)));
        }
    }

    @Override
    public boolean hurtEnemy(final ItemStack stack, final LivingEntity target, @NotNull final LivingEntity attacker)
    {
        if (attacker instanceof Player && target instanceof AbstractEntityBarbarianRaider)
        {
            target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, LEVITATION_EFFECT_DURATION, LEVITATION_EFFECT_MULTIPLIER));
        }

        return super.hurtEnemy(stack, target, attacker);
    }
}
