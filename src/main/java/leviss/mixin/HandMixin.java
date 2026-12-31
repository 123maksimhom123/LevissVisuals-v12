package leviss.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import leviss.Visuals;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemInHandRenderer.class)
public class HandMixin {
    @WrapMethod(method = "renderArmWithItem")
    private void leviss$hand(AbstractClientPlayer player, float delta, float pitch, InteractionHand hand, float swing,
            ItemStack stack, float equip, PoseStack pose, SubmitNodeCollector out, int light, Operation<Void> original) {
        boolean right = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
        pose.pushPose();
        float left = Visuals.hand(pose, right ? 1 : -1, swing, stack, out);
        original.call(player, delta, pitch, hand, left, stack, equip, pose, out, light);
        pose.popPose();
    }
}
