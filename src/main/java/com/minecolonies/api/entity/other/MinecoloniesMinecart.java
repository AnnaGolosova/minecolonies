package com.minecolonies.api.entity.other;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/**
 * Minecart used by citizens to travel along colony tracks.
 * 26.1 port: the 1.21.1 class carried a copy of the old vanilla rail movement (moveAlongTrack and tick) with a
 * higher speed cap. Since 1.21.2 vanilla runs that same algorithm in OldMinecartBehavior, so only the colony specific
 * parts are kept: the speed cap, no player interaction, no item drop, a lowered seat and despawning when empty.
 */
public class MinecoloniesMinecart extends Minecart
{
    /**
     * Speed cap of the 1.21.1 copy of moveAlongTrack (vanilla caps at 0.4 blocks per tick on rails).
     */
    private static final double MAX_SPEED = 2.0D;

    private static final Vec3 LOWERED_PASSENGER_ATTACHMENT = new Vec3(0.0, 0.0, 0.0);

    public MinecoloniesMinecart(final EntityType<?> type, final Level world)
    {
        super(type, world);
    }

    @Override
    protected double getMaxSpeed(@NotNull final ServerLevel level)
    {
        return MAX_SPEED;
    }

    @Override
    protected void destroy(@NotNull final ServerLevel level, @NotNull final DamageSource source)
    {
        this.kill(level);
    }

    @Override
    public InteractionResult interact(@NotNull final Player player, @NotNull final InteractionHand hand, @NotNull final Vec3 location)
    {
        return InteractionResult.FAIL;
    }

    @Override
    public boolean isPickable()
    {
        return false;
    }

    @Override
    public void push(@NotNull final Entity entityIn)
    {
        // Do nothing
    }

    @Override
    public void playerTouch(@NotNull final Player entityIn)
    {
        // Do nothing
    }

    @Override
    public boolean isPushable()
    {
        return false;
    }

    @Override
    public boolean canCollideWith(@NotNull final Entity entity)
    {
        return false;
    }

    @Override
    public void tick()
    {
        super.tick();
        if (!this.level().isClientSide() && this.tickCount % 20 == 19 && getPassengers().isEmpty())
        {
            this.remove(RemovalReason.DISCARDED);
        }
    }

    @Override
    @NotNull
    protected Vec3 getPassengerAttachmentPoint(@NotNull final Entity passenger, @NotNull final EntityDimensions dimensions, final float scale)
    {
        return LOWERED_PASSENGER_ATTACHMENT;
    }
}
