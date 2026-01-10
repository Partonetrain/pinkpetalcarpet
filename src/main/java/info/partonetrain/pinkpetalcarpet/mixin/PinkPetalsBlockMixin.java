package info.partonetrain.pinkpetalcarpet.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(PinkPetalsBlock.class)
public class PinkPetalsBlockMixin extends BushBlock {

	public PinkPetalsBlockMixin(Properties properties) {
		super(properties);
	}

	PinkPetalsBlock self = (PinkPetalsBlock) (Object) this;

	@ModifyArgs(method = "<init>", at= @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;setValue(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;", ordinal = 1))
	private void init(Args args) {
		args.set(1, 4);
	}

	/**
	 * @author Partonetrain
	 * @reason we want to make this block place like a carpet
	 */
	@Overwrite
	public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
		return self.defaultBlockState().setValue(PinkPetalsBlock.FACING, Direction.NORTH);
	}

	/**
	 * @author Partonetrain
	 * @reason because I said so
	 */
	@Overwrite
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
		spread(level, random, pos);
	}

	/**
	 * @author Partonetrain
	 * @reason because I said so
	 */
	@Overwrite
	public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext){
		return false;
	}

	/**
	 * @author Partonetrain
	 * @reason because I said so
	 */
	@Overwrite
	public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
		return CarpetBlock.SHAPE;
	}

	/**
	 * @author Partonetrain
	 * @reason because I said so
	 */
	@Overwrite
	public @NotNull BlockState rotate(BlockState blockState, Rotation rotation) {
		return blockState.setValue(PinkPetalsBlock.FACING, Direction.NORTH);
	}

	/**
	 * @author Partonetrain
	 * @reason because I said so
	 */
	@Overwrite
	public @NotNull BlockState mirror(BlockState blockState, Mirror mirror) {
		return blockState.setValue(PinkPetalsBlock.FACING, Direction.NORTH);
	}

	@Override
	public boolean mayPlaceOn(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
		FluidState fluidState = blockGetter.getFluidState(blockPos);
		FluidState fluidState2 = blockGetter.getFluidState(blockPos.above());
		if ((fluidState.getType() == Fluids.WATER || blockState.getBlock() instanceof IceBlock) && fluidState2.getType() == Fluids.EMPTY){
			return true;
		}
		return true;
	}

	@Override
	public boolean canSurvive(BlockState blockState, LevelReader levelReader, BlockPos blockPos) {
		return !levelReader.isEmptyBlock(blockPos.below());
	}

	//The following methods are adapted from:
	//https://github.com/Trikzon/flourish/blob/1.20.1/common/src/main/java/com/diontryban/flourish/mixin/FlowerBlockMixin.java
	//Flourish is licensed GLP-3.0-only
	@Unique
	private void spread(ServerLevel level, RandomSource random, BlockPos pos) {
		final int maxSuccesses = random.nextIntBetweenInclusive(1, 7);
		int successCounter = 0;
		for (int i = 0; i < 64 && successCounter < maxSuccesses; i++) {
			BlockPos newPos = pos;
			for (int j = 0; j < i / 22 + 1; j++) {
				newPos = newPos.offset(
						random.nextIntBetweenInclusive(-1, 1),
						0,
						random.nextIntBetweenInclusive(-1, 1)
				);
			}
			newPos = newPos.offset(0, random.nextIntBetweenInclusive(-1, 1), 0);
			final BlockPos below = newPos.below();
			if (self.mayPlaceOn(level.getBlockState(below), level, below)) {
				if (level.getBlockState(newPos).isAir()) {
					level.setBlock(newPos, self.defaultBlockState(), 1 | 2);
					addGrowthParticles(level, newPos, random.nextInt(14));
					successCounter++;
				}
			}
		}
	}
	@Unique
	private static void addGrowthParticles(ServerLevel pLevel, BlockPos pPos, int pData) {
		if (pData == 0) {
			pData = 15;
		}

		BlockState blockstate = pLevel.getBlockState(pPos);
		double d0 = 0.5D;
		double d1;
		if (blockstate.is(Blocks.WATER)) {
			pData *= 3;
			d1 = 1.0D;
			d0 = 3.0D;
		} else if (blockstate.isSolidRender(pLevel, pPos)) {
			pPos = pPos.above();
			pData *= 3;
			d0 = 3.0D;
			d1 = 1.0D;
		} else {
			d1 = blockstate.getShape(pLevel, pPos).max(Direction.Axis.Y);
		}

		pLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, (double)pPos.getX() + 0.5D, (double)pPos.getY() + 0.5D, (double)pPos.getZ() + 0.5D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		RandomSource randomsource = pLevel.getRandom();

		for(int i = 0; i < pData; ++i) {
			double d2 = randomsource.nextGaussian() * 0.02D;
			double d3 = randomsource.nextGaussian() * 0.02D;
			double d4 = randomsource.nextGaussian() * 0.02D;
			double d9 = randomsource.nextGaussian() * 0.02D;
			double d5 = 0.5D - d0;
			double d6 = (double)pPos.getX() + d5 + randomsource.nextDouble() * d0 * 2.0D;
			double d7 = (double)pPos.getY() + randomsource.nextDouble() * d1;
			double d8 = (double)pPos.getZ() + d5 + randomsource.nextDouble() * d0 * 2.0D;
			if (!pLevel.getBlockState(BlockPos.containing(d6, d7, d8).below()).isAir()) {
				pLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, d6, d7, d8, 1, d2, d3, d4, d9);
			}
		}
	}
}