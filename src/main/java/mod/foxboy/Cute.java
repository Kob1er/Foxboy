package mod.foxboy;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// Умиление: враги теряются и нападают друг на друга
public final class Cute {
    public static final Identifier CHARM = new Identifier("foxboy", "charm");

    private record Confused(MobEntity mob, long until) {}

    private static final List<Confused> confused = new ArrayList<>();
    private static final Map<UUID, Long> ready = new HashMap<>();

    static void init() {
        ServerPlayNetworking.registerGlobalReceiver(CHARM, (server, player, handler, buf, sender) ->
                server.execute(() -> activate(player)));
        ServerTickEvents.END_SERVER_TICK.register(server -> tick(server.getTicks()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            confused.clear();
            ready.clear();
        });
    }

    private static void activate(ServerPlayerEntity player) {
        if (!player.isAlive() || player.isSpectator() || !player.hasStatusEffect(Foxboy.FORM)) return;
        long now = player.getServer().getTicks();
        long wait = ready.getOrDefault(player.getUuid(), 0L) - now;
        if (wait > 0) {
            player.sendMessage(Text.literal("Умиление перезаряжается: " + (wait + 19) / 20 + " с"), true);
            return;
        }
        ServerWorld world = player.getServerWorld();
        List<MobEntity> mobs = world.getEntitiesByClass(MobEntity.class, player.getBoundingBox().expand(12),
                m -> m instanceof Monster && m.isAlive() && !(m instanceof WitherEntity)
                        && !(m instanceof EnderDragonEntity) && !(m instanceof WardenEntity));
        if (mobs.isEmpty()) {
            player.sendMessage(Text.literal("Рядом некого умилять"), true);
            return;
        }
        ready.put(player.getUuid(), now + 400);
        for (MobEntity mob : mobs) {
            // Эхо повторяет жест и замирает, но ненадолго
            int duration = mob instanceof EchoEntity ? 60 : 160;
            confused.removeIf(c -> c.mob() == mob);
            confused.add(new Confused(mob, now + duration));
            mob.setTarget(null);
            if (mob instanceof EchoEntity || mob instanceof CreeperEntity) stun(mob, duration);
        }
        world.spawnParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.5, player.getZ(), 15, 0.8, 0.5, 0.8, 0.1);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_FOX_AMBIENT, SoundCategory.PLAYERS, 1.5F, 1.4F);
        player.sendMessage(Text.literal("Враги растерялись от такой милоты"), true);
    }

    private static void stun(MobEntity mob, int duration) {
        mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, duration, 6));
        mob.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, duration, 1));
    }

    private static void tick(long now) {
        if (confused.isEmpty()) return;
        confused.removeIf(c -> {
            if (!c.mob().isAlive()) return true;
            if (now < c.until()) return false;
            c.mob().setTarget(null);
            return true;
        });
        if (now % 5 != 0) return;
        for (Confused c : confused) {
            MobEntity mob = c.mob();
            if (now % 10 == 0) {
                ((ServerWorld) mob.getWorld()).spawnParticles(ParticleTypes.HEART,
                        mob.getX(), mob.getY() + mob.getHeight() + 0.3, mob.getZ(), 1, 0.2, 0.1, 0.2, 0);
            }
            // Эхо и криперы просто стоят: крипер не должен взрываться
            if (mob instanceof EchoEntity || mob instanceof CreeperEntity) {
                mob.setTarget(null);
                mob.getNavigation().stop();
                continue;
            }
            MobEntity other = confused.stream().map(Confused::mob)
                    .filter(m -> m != mob && m.getWorld() == mob.getWorld() && !(m instanceof EchoEntity))
                    .min(Comparator.comparingDouble(m -> mob.squaredDistanceTo(m)))
                    .orElse(null);
            if (other != null) {
                mob.setTarget(other);
            } else {
                mob.setTarget(null);
                mob.getNavigation().stop();
                stun(mob, 10);
            }
        }
    }
}
