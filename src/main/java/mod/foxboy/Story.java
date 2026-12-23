package mod.foxboy;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// Сюжет «Голос лиса»: предметы, шум в пещерах, появление Эха и финал
public final class Story {
    public static final EntityType<EchoEntity> ECHO = Registry.register(Registries.ENTITY_TYPE, id("echo"),
            FabricEntityTypeBuilder.<EchoEntity>create(SpawnGroup.MONSTER, EchoEntity::new)
                    .dimensions(EntityDimensions.fixed(0.6F, 1.8F)).build());
    public static final Block CRYSTAL = Registry.register(Registries.BLOCK, id("echo_crystal"),
            new EchoCrystalBlock(AbstractBlock.Settings.copy(Blocks.AMETHYST_BLOCK).luminance(state -> 7)));
    public static final Item CRYSTAL_ITEM = item("echo_crystal", new BlockItem(CRYSTAL, new Item.Settings()));
    public static final Item TUNING_FORK = item("tuning_fork", new TuningForkItem(new Item.Settings().maxCount(1)));
    public static final Item SHARD = item("voice_shard", new Item(new Item.Settings()));
    public static final Item FOX_VOICE = item("fox_voice", new FoxVoiceItem(new Item.Settings().maxCount(1)));
    public static final Identifier SCREAM = id("scream");

    private static final String INTRO = "foxboy_intro";
    private static final String HEARD = "foxboy_heard";
    private static final String VOICE = "foxboy_voice";

    private static final Map<UUID, Integer> noise = new HashMap<>();
    private static final Map<UUID, SoundEvent> lastSound = new HashMap<>();
    private static final Map<UUID, Long> screamReady = new HashMap<>();

    private static Identifier id(String path) {
        return new Identifier("foxboy", path);
    }

    private static Item item(String name, Item item) {
        return Registry.register(Registries.ITEM, id(name), item);
    }

    static void init() {
        FabricDefaultAttributeRegistry.register(ECHO, EchoEntity.createAttributes());

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(TUNING_FORK);
            entries.add(CRYSTAL_ITEM);
            entries.add(SHARD);
            entries.add(FOX_VOICE);
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.player;
            if (player.addCommandTag(INTRO)) {
                tell(player, "Иногда из-под земли доносится твой собственный голос...");
                tell(player, "Сделай камертон (3 железных слитка и осколок аметиста) и прозвони им пещеру.");
            }
        });

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (player instanceof ServerPlayerEntity serverPlayer) {
                addNoise(serverPlayer, 8, state.getSoundGroup().getBreakSound());
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player instanceof ServerPlayerEntity serverPlayer && !player.isSpectator()) {
                addNoise(serverPlayer, 6, SoundEvents.ENTITY_PLAYER_ATTACK_STRONG);
            }
            return ActionResult.PASS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 10 != 0) return;
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) tickNoise(player);
        });

        ServerPlayNetworking.registerGlobalReceiver(SCREAM, (server, player, handler, buf, sender) ->
                server.execute(() -> scream(player)));

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            noise.clear();
            lastSound.clear();
            screamReady.clear();
        });
    }

    static SoundEvent lastSoundOf(UUID player) {
        return lastSound.getOrDefault(player, SoundEvents.BLOCK_STONE_STEP);
    }

    // Эхо охотится только на тех, кто принял облик и ещё не вернул голос
    private static boolean hunted(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        return player.isAlive() && !player.isCreative() && !player.isSpectator()
                && player.getCommandTags().contains(Foxboy.TAG) && !player.getCommandTags().contains(VOICE)
                && world.getRegistryKey() == World.OVERWORLD && world.getDifficulty() != Difficulty.PEACEFUL
                && player.getBlockY() < 50 && !world.isSkyVisible(player.getBlockPos());
    }

    static void addNoise(ServerPlayerEntity player, int amount, SoundEvent sound) {
        if (!hunted(player)) return;
        lastSound.put(player.getUuid(), sound);
        noise.put(player.getUuid(), Math.min(100, noise.getOrDefault(player.getUuid(), 0) + amount));
    }

    static void hush(ServerWorld world, BlockPos pos) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.getBlockPos().getSquaredDistance(pos) < 256) noise.remove(player.getUuid());
        }
    }

    private static void tickNoise(ServerPlayerEntity player) {
        UUID uuid = player.getUuid();
        if (!hunted(player)) {
            noise.remove(uuid);
            return;
        }
        ServerWorld world = player.getServerWorld();
        // Пока одно Эхо рядом, второе не появляется
        if (!world.getEntitiesByClass(EchoEntity.class, player.getBoundingBox().expand(48), LivingEntity::isAlive).isEmpty()) {
            noise.remove(uuid);
            return;
        }
        if (player.isSprinting()) addNoise(player, 5, SoundEvents.BLOCK_STONE_STEP);
        int level = noise.getOrDefault(uuid, 0);
        if (level >= 100) {
            if (spawnEcho(player)) noise.remove(uuid);
            return;
        }
        if (!player.isSprinting() && level > 0) {
            level = Math.max(0, level - (player.isSneaking() ? 8 : 2));
            noise.put(uuid, level);
        }
        if (level >= 20) {
            int bars = level / 10;
            player.sendMessage(Text.literal("Шум: " + "▮".repeat(bars) + "▯".repeat(10 - bars))
                    .formatted(Formatting.DARK_PURPLE), true);
        }
    }

    private static boolean spawnEcho(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        EchoEntity echo = ECHO.create(world);
        if (echo == null) return false;
        Random random = world.getRandom();
        for (int attempt = 0; attempt < 400; attempt++) {
            BlockPos pos = player.getBlockPos().add(random.nextBetween(-12, 12),
                    random.nextBetween(-3, 3), random.nextBetween(-12, 12));
            if (pos.getSquaredDistance(player.getBlockPos()) < 36 || world.isSkyVisible(pos)
                    || !world.getBlockState(pos.down()).isSolidBlock(world, pos.down())
                    || !world.getFluidState(pos).isEmpty()) continue;
            echo.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360F, 0F);
            if (!world.isSpaceEmpty(echo)) continue;
            world.spawnEntity(echo);
            echo.setTarget(player);
            world.playSound(null, pos, SoundEvents.ENTITY_FOX_SCREECH, SoundCategory.HOSTILE, 1F, 0.6F);
            player.sendMessage(Text.literal("Кто-то кричит твоим голосом...").formatted(Formatting.DARK_PURPLE), true);
            return true;
        }
        return false;
    }

    // Глава 1: первый звон камертона под землёй
    static void onForkUsed(ServerPlayerEntity player) {
        if (player.getBlockY() >= 50 || player.getServerWorld().isSkyVisible(player.getBlockPos())) return;
        if (!player.addCommandTag(HEARD)) return;
        tell(player, "Кто-то повторил звон камертона. Это не эхо.");
        if (player.getCommandTags().contains(Foxboy.TAG)) {
            onTransformed(player);
            return;
        }
        tell(player, "«...мне оставили только облик. Прими его...»");
        tell(player, "Ритуал: ночь, под ногами аметистовый блок, по четырём сторонам в двух блоках горят свечи. "
                + "Возьми сладкие ягоды, присядь и жди.");
    }

    // Глава 2: ритуал пройден
    static void onTransformed(ServerPlayerEntity player) {
        if (player.getCommandTags().contains(VOICE)) return;
        tell(player, "«Пещеры разбили мой голос на осколки. Тот, кто их носит, повторяет всё за тобой.»");
        tell(player, "Шуми в пещерах ниже Y=50, чтобы выманить Эхо. Три осколка и аметистовый блок вернут голос.");
    }

    // Финал: вернуть голос в ритуальном круге
    static void finale(ServerPlayerEntity player, ItemStack stack) {
        if (player.getCommandTags().contains(VOICE)) {
            player.sendMessage(Text.literal("Голос уже вернулся"), true);
            return;
        }
        if (!player.getCommandTags().contains(Foxboy.TAG) || player.getCommandTags().contains(Foxboy.OFF)
                || !Foxboy.circleReady(player)) {
            player.sendMessage(Text.literal("Голос молчит. Нужны лисий облик и ночной ритуальный круг"), true);
            return;
        }
        player.addCommandTag(VOICE);
        if (!player.isCreative()) stack.decrement(1);
        ServerWorld world = player.getServerWorld();
        for (EchoEntity echo : world.getEntitiesByClass(EchoEntity.class,
                player.getBoundingBox().expand(64), LivingEntity::isAlive)) {
            echo.discard();
        }
        world.spawnParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1, player.getZ(), 80, 1, 1, 1, 0.15);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_FOX_SCREECH, SoundCategory.PLAYERS, 2F, 1F);
        tell(player, "«Я снова слышу себя. Спасибо.»");
        tell(player, "Пещеры замолчали. Теперь тебе доступен лисий крик: клавиша V.");
    }

    private static void scream(ServerPlayerEntity player) {
        if (!player.isAlive() || player.isSpectator() || !player.getCommandTags().contains(VOICE)
                || !player.hasStatusEffect(Foxboy.FORM)) return;
        ServerWorld world = player.getServerWorld();
        long now = world.getTime();
        if (now < screamReady.getOrDefault(player.getUuid(), 0L)) return;
        screamReady.put(player.getUuid(), now + 200);
        for (MobEntity mob : world.getEntitiesByClass(MobEntity.class,
                player.getBoundingBox().expand(10), m -> m instanceof Monster)) {
            mob.takeKnockback(1.5, player.getX() - mob.getX(), player.getZ() - mob.getZ());
            mob.velocityModified = true;
            mob.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 200));
        }
        world.spawnParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1, player.getZ(), 60, 2, 1, 2, 0.1);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_FOX_SCREECH, SoundCategory.PLAYERS, 2F, 1.2F);
    }

    private static void tell(ServerPlayerEntity player, String line) {
        player.sendMessage(Text.literal(line).formatted(Formatting.LIGHT_PURPLE), false);
    }
}
