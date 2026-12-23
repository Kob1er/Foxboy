package mod.foxboy;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

// Звенит по ПКМ или сигналу редстоуна: отвлекает мобов и гасит шум
public class EchoCrystalBlock extends Block {
    public EchoCrystalBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(Properties.POWERED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(Properties.POWERED);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world instanceof ServerWorld serverWorld) ring(serverWorld, pos);
        return ActionResult.success(world.isClient);
    }

    @Override
    public void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        boolean powered = world.isReceivingRedstonePower(pos);
        if (powered == state.get(Properties.POWERED)) return;
        world.setBlockState(pos, state.with(Properties.POWERED, powered), Block.NOTIFY_LISTENERS);
        if (powered && world instanceof ServerWorld serverWorld) ring(serverWorld, pos);
    }

    private static void ring(ServerWorld world, BlockPos pos) {
        world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 3F, 0.7F);
        world.spawnParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 6, 0.4, 0.2, 0.4, 1);
        for (MobEntity mob : world.getEntitiesByClass(MobEntity.class, new Box(pos).expand(24), m -> m instanceof Monster)) {
            if (mob instanceof EchoEntity echo) {
                echo.lureTo(pos, 160);
            } else {
                mob.getNavigation().startMovingTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1.1);
            }
        }
        Story.hush(world, pos);
    }
}
