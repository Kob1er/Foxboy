package mod.foxboy;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.EnumSet;

// Эхо: тень лиса, повторяет звуки игрока. Очарование лиса на него не действует
public class EchoEntity extends HostileEntity {
    private BlockPos lure;
    private int lureTicks;

    public EchoEntity(EntityType<? extends EchoEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new LureGoal());
        goalSelector.add(2, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 16F));
        targetSelector.add(1, new RevengeGoal(this));
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, false));
    }

    void lureTo(BlockPos pos, int ticks) {
        lure = pos;
        lureTicks = ticks;
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (lureTicks > 0) lureTicks--;
        if (age % 50 == 0 && getTarget() instanceof ServerPlayerEntity player) {
            playSound(Story.lastSoundOf(player.getUuid()), 1.5F, 0.6F);
            ((ServerWorld) getWorld()).spawnParticles(ParticleTypes.SCULK_SOUL,
                    getX(), getBodyY(0.5), getZ(), 2, 0.2, 0.4, 0.2, 0.01);
        }
    }

    // Идёт на звон кристалла вместо игрока
    private class LureGoal extends Goal {
        LureGoal() {
            setControls(EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
        }

        @Override
        public boolean canStart() {
            return lure != null && lureTicks > 0;
        }

        @Override
        public void tick() {
            if (getBlockPos().getSquaredDistance(lure) > 4) {
                getNavigation().startMovingTo(lure.getX() + 0.5, lure.getY(), lure.getZ() + 0.5, 1.1);
            } else {
                getNavigation().stop();
            }
        }
    }
}
