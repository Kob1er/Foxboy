package mod.foxboy;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CandleBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Foxboy implements ModInitializer {
    public static final StatusEffect FORM = new StatusEffect(StatusEffectCategory.BENEFICIAL, 0xB070D0) {};
    static final String TAG = "foxboy_form";   // ритуал пройден
    static final String OFF = "foxboy_off";    // облик сейчас скрыт
    public static final Identifier TOGGLE = new Identifier("foxboy", "toggle");
    public static final Identifier SKIN = new Identifier("foxboy", "skin");
    private static final String SKIN_TAG = "foxboy_skin_";
    private static final String[] NAMES = {"свой скин и наряд", "белый", "розовый", "чёрно-розовый", "чёрный"};
    private final Map<UUID, Integer> ritual = new HashMap<>();
    private final Map<UUID, Long> drainReady = new HashMap<>();

    @Override
    public void onInitialize() {
        Registry.register(Registries.STATUS_EFFECT, new Identifier("foxboy", "form"), FORM);
        Story.init();
        Cute.init();

        // Форма сохраняется после смерти
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            for (String tag : oldPlayer.getCommandTags()) {
                if (tag.startsWith("foxboy_")) newPlayer.addCommandTag(tag);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                tickRitual(player);
                if (player.getCommandTags().contains(TAG) && !player.getCommandTags().contains(OFF)) tickForm(player);
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(TOGGLE, (server, player, handler, buf, sender) ->
                server.execute(() -> toggle(player)));

        ServerPlayNetworking.registerGlobalReceiver(SKIN, (server, player, handler, buf, sender) ->
                server.execute(() -> nextSkin(player)));

        // Присесть + ПКМ пустой рукой по мобу: выкачать силы
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (hand != Hand.MAIN_HAND || player.isSpectator() || !player.isSneaking()
                    || !player.getMainHandStack().isEmpty() || !player.hasStatusEffect(FORM)
                    || !(entity instanceof LivingEntity target) || entity instanceof PlayerEntity) {
                return ActionResult.PASS;
            }
            if (!world.isClient && world.getTime() >= drainReady.getOrDefault(player.getUuid(), 0L)
                    && target.damage(world.getDamageSources().indirectMagic(player, player), 4F)) {
                drainReady.put(player.getUuid(), world.getTime() + 60);
                player.heal(4F);
                player.getHungerManager().add(2, 0.5F);
                ((ServerWorld) world).spawnParticles(ParticleTypes.WITCH,
                        target.getX(), target.getBodyY(0.5), target.getZ(), 20, 0.3, 0.4, 0.3, 0.02);
            }
            return ActionResult.SUCCESS;
        });
    }

    private static int skinOf(ServerPlayerEntity player) {
        for (int i = 1; i < NAMES.length; i++) {
            if (player.getCommandTags().contains(SKIN_TAG + i)) return i;
        }
        return 0;
    }

    private void nextSkin(ServerPlayerEntity player) {
        if (!player.isAlive() || player.isSpectator() || !player.getCommandTags().contains(TAG)) return;
        int old = skinOf(player);
        int skin = (old + 1) % NAMES.length;
        player.removeScoreboardTag(SKIN_TAG + old);
        player.addCommandTag(SKIN_TAG + skin);
        if (!player.getCommandTags().contains(OFF)) tickForm(player);
        player.sendMessage(Text.literal("Скин: " + NAMES[skin]), true);
    }

    private void toggle(ServerPlayerEntity player) {
        if (!player.isAlive() || player.isSpectator()) return;
        if (!player.getCommandTags().contains(TAG)) {
            player.sendMessage(Text.literal("Сначала проведите ритуал"), true);
            return;
        }
        if (player.getCommandTags().contains(OFF)) {
            player.removeScoreboardTag(OFF);
            tickForm(player);
        } else {
            player.addCommandTag(OFF);
            removeForm(player);
        }
        player.getServerWorld().spawnParticles(ParticleTypes.WITCH,
                player.getX(), player.getY() + 1, player.getZ(), 20, 0.4, 0.6, 0.4, 0.02);
    }

    private static void removeForm(ServerPlayerEntity player) {
        player.removeStatusEffect(FORM);
        // Снимаем только бесконечные эффекты облика, зелья не трогаем
        for (StatusEffect effect : new StatusEffect[]{StatusEffects.NIGHT_VISION, StatusEffects.STRENGTH,
                StatusEffects.SPEED, StatusEffects.JUMP_BOOST}) {
            StatusEffectInstance active = player.getStatusEffect(effect);
            if (active != null && active.getDuration() == StatusEffectInstance.INFINITE) {
                player.removeStatusEffect(effect);
            }
        }
    }

    private void tickForm(ServerPlayerEntity player) {
        // Эффект возвращается после молока и смерти
        int skin = skinOf(player);
        StatusEffectInstance form = player.getStatusEffect(FORM);
        if (form != null && form.getAmplifier() != skin) player.removeStatusEffect(FORM);
        if (!player.hasStatusEffect(FORM)) {
            player.addStatusEffect(new StatusEffectInstance(FORM, StatusEffectInstance.INFINITE, skin, true, false, true));
        }
        keep(player, StatusEffects.NIGHT_VISION, 0);
        // Уровень II: сила, скорость, прыжок
        keep(player, StatusEffects.STRENGTH, 1);
        keep(player, StatusEffects.SPEED, 1);
        keep(player, StatusEffects.JUMP_BOOST, 1);
        // Крылья: присесть в воздухе, чтобы планировать
        if (player.isSneaking() && !player.isOnGround() && player.getVelocity().y < 0) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 10, 0, true, false, false));
        }
        if (player.age % 10 == 0) {
            for (MobEntity mob : player.getServerWorld().getEntitiesByClass(MobEntity.class,
                    player.getBoundingBox().expand(32), m -> m.getTarget() == player && !(m instanceof EchoEntity))) {
                mob.setTarget(null);
            }
        }
    }

    private static void keep(ServerPlayerEntity player, StatusEffect effect, int level) {
        if (!player.hasStatusEffect(effect)) {
            player.addStatusEffect(new StatusEffectInstance(effect, StatusEffectInstance.INFINITE, level, true, false, true));
        }
    }

    private void tickRitual(ServerPlayerEntity player) {
        boolean transformed = player.getCommandTags().contains(TAG);
        ItemStack held = player.getMainHandStack();
        // Превращение: сладкие ягоды. Обратно: ведро молока.
        boolean rightItem = held.isOf(transformed ? Items.MILK_BUCKET : Items.SWEET_BERRIES);
        if (!rightItem || !player.isSneaking() || !player.isAlive() || player.isSpectator() || !circleReady(player)) {
            ritual.remove(player.getUuid());
            return;
        }
        int ticks = ritual.merge(player.getUuid(), 1, Integer::sum);
        ServerWorld world = player.getServerWorld();
        world.spawnParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1, player.getZ(), 4, 0.8, 0.8, 0.8, 0.02);
        if (ticks < 60) return;

        ritual.remove(player.getUuid());
        if (transformed) {
            player.removeScoreboardTag(TAG);
            player.removeScoreboardTag(OFF);
            removeForm(player);
            player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.BUCKET));
            player.sendMessage(Text.literal("Вы снова обычный человек"), true);
        } else {
            player.addCommandTag(TAG);
            if (!player.isCreative()) held.decrement(1);
            player.sendMessage(Text.literal("Ритуал завершён!"), true);
            Story.onTransformed(player);
            player.sendMessage(Text.literal("Клавиша Z: умилить врагов"), false);
        }
        world.spawnParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1, player.getZ(), 25, 0.8, 0.8, 0.8, 0.1);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_FOX_AMBIENT, SoundCategory.PLAYERS, 1F, 1F);
    }

    // Ночь, под ногами аметистовый блок, в двух блоках по сторонам света горят свечи
    static boolean circleReady(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        BlockPos pos = player.getBlockPos();
        if (!world.isNight() || !world.getBlockState(pos.down()).isOf(Blocks.AMETHYST_BLOCK)) return false;
        for (Direction dir : Direction.Type.HORIZONTAL) {
            BlockPos spot = pos.offset(dir, 2);
            if (!lit(world.getBlockState(spot)) && !lit(world.getBlockState(spot.down()))) return false;
        }
        return true;
    }

    private static boolean lit(BlockState state) {
        return state.getBlock() instanceof CandleBlock && state.get(CandleBlock.LIT);
    }
}
