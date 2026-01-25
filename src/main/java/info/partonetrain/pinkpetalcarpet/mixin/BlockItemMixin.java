package info.partonetrain.pinkpetalcarpet.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin extends Item {

    @Shadow
    public abstract Block getBlock();

    @Shadow
    public abstract InteractionResult place(BlockPlaceContext blockPlaceContext);

    public BlockItemMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    public void useOn(UseOnContext useOnContext, CallbackInfoReturnable<InteractionResult> cir) {
        if (!this.getDefaultInstance().is(Items.PINK_PETALS)) {
            return;
        }

        Level level = useOnContext.getLevel();
        Player player = useOnContext.getPlayer();

        if (player == null) {
            return;
        }

        BlockHitResult waterHit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);

        if (waterHit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        BlockPos waterPos = waterHit.getBlockPos();
        FluidState fluidState = level.getFluidState(waterPos);
        BlockState blockState = level.getBlockState(waterPos);

        if (fluidState.getType() != Fluids.WATER && !(blockState.getBlock() instanceof IceBlock)) {
            return;
        }

        BlockPos abovePos = waterPos.above();
        FluidState fluidAbove = level.getFluidState(abovePos);

        if (fluidAbove.getType() != Fluids.EMPTY || !level.getBlockState(abovePos).isAir()) {
            return;
        }

        BlockHitResult adjustedHit = waterHit.withPosition(abovePos);
        BlockPlaceContext placeContext = new BlockPlaceContext(new UseOnContext(player, useOnContext.getHand(), adjustedHit));
        InteractionResult result = this.place(placeContext);

        if (result.consumesAction()) {
            cir.setReturnValue(result);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (!itemStack.is(Items.PINK_PETALS)) {
            return super.use(level, player, hand);
        }

        BlockHitResult waterHit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);

        if (waterHit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(itemStack);
        }

        BlockPos waterPos = waterHit.getBlockPos();
        FluidState fluidState = level.getFluidState(waterPos);
        BlockState blockState = level.getBlockState(waterPos);

        if (fluidState.getType() != Fluids.WATER && !(blockState.getBlock() instanceof IceBlock)) {
            return InteractionResultHolder.pass(itemStack);
        }

        BlockPos abovePos = waterPos.above();
        FluidState fluidAbove = level.getFluidState(abovePos);

        if (fluidAbove.getType() != Fluids.EMPTY || !level.getBlockState(abovePos).isAir()) {
            return InteractionResultHolder.pass(itemStack);
        }

        BlockHitResult adjustedHit = waterHit.withPosition(abovePos);
        BlockPlaceContext placeContext = new BlockPlaceContext(new UseOnContext(player, hand, adjustedHit));
        InteractionResult result = this.place(placeContext);

        return new InteractionResultHolder<>(result, player.getItemInHand(hand));
    }
}
