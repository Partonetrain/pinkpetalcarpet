package info.partonetrain.pinkpetalcarpet.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public class BlockItemMixin extends Item {
    public BlockItemMixin(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand){
        if(this.getDefaultInstance().is(Items.PINK_PETALS)){
            BlockHitResult blockHitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
            BlockHitResult blockHitResult2 = blockHitResult.withPosition(blockHitResult.getBlockPos().above());
            InteractionResult interactionResult = useOn(new UseOnContext(player, interactionHand, blockHitResult2));
            return new InteractionResultHolder(interactionResult, player.getItemInHand(interactionHand));
        }

        return super.use(level, player, interactionHand);
    }

    @Inject(method = "useOn", at=@At("HEAD"), cancellable = true)
    public void useOn(UseOnContext useOnContext, CallbackInfoReturnable<InteractionResult> cir) {
        if(this.getDefaultInstance().is(Items.PINK_PETALS)) {
            FluidState fluidState = useOnContext.getLevel().getBlockState(useOnContext.getClickedPos()).getFluidState();
            FluidState fluidState2 = useOnContext.getLevel().getBlockState(useOnContext.getClickedPos().above()).getFluidState();
            if( (fluidState.getType() == Fluids.WATER || useOnContext.getLevel().getBlockState(useOnContext.getClickedPos()).getBlock() instanceof IceBlock) && fluidState2.getType() == Fluids.EMPTY){
                cir.setReturnValue(InteractionResult.PASS);
            }

        }
    }
}
