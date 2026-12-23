package mod.foxboy;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class TuningForkItem extends Item {
    private static final List<TagKey<Block>> ORES = List.of(BlockTags.COAL_ORES, BlockTags.IRON_ORES,
            BlockTags.COPPER_ORES, BlockTags.GOLD_ORES, BlockTags.REDSTONE_ORES, BlockTags.LAPIS_ORES,
            BlockTags.DIAMOND_ORES, BlockTags.EMERALD_ORES);

    public TuningForkItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world instanceof ServerWorld serverWorld && user instanceof ServerPlayerEntity player) {
            ping(serverWorld, player);
            user.getItemCooldownManager().set(this, 60);
        }
        return TypedActionResult.success(stack, world.isClient);
    }

    private static void ping(ServerWorld world, ServerPlayerEntity player) {
        world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 2F, 1.4F);
        Vec3d eye = player.getEyePos();
        Vec3d look = player.getRotationVec(1F);

        // Пустота: первый воздух за камнем по направлению взгляда
        int hollow = 0;
        boolean wall = false;
        for (double d = 1; d <= 24; d += 0.5) {
            boolean air = world.isAir(BlockPos.ofFloored(eye.add(look.multiply(d))));
            if (!air) {
                wall = true;
            } else if (wall) {
                hollow = (int) Math.ceil(d);
                break;
            }
        }

        // Ближайшая руда в радиусе 8 блоков
        BlockPos origin = player.getBlockPos();
        BlockPos ore = null;
        for (BlockPos pos : BlockPos.iterate(origin.add(-8, -8, -8), origin.add(8, 8, 8))) {
            BlockState state = world.getBlockState(pos);
            if (ORES.stream().anyMatch(tag -> state.isIn(tag))
                    && (ore == null || pos.getSquaredDistance(origin) < ore.getSquaredDistance(origin))) {
                ore = pos.toImmutable();
            }
        }

        MutableText message = Text.literal(hollow > 0 ? "Пустота: " + hollow + " бл." : "Пустот впереди не слышно");
        if (ore != null) {
            message.append(" | ").append(world.getBlockState(ore).getBlock().getName())
                    .append(": " + (int) Math.sqrt(ore.getSquaredDistance(origin)) + " бл.");
            Vec3d way = Vec3d.ofCenter(ore).subtract(eye);
            for (int i = 2; i <= 12; i++) {
                Vec3d point = eye.add(way.multiply(i / 12.0));
                world.spawnParticles(ParticleTypes.END_ROD, point.x, point.y, point.z, 1, 0, 0, 0, 0);
            }
        }
        player.sendMessage(message, true);
        Story.addNoise(player, 15, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME);
        Story.onForkUsed(player);
    }
}
