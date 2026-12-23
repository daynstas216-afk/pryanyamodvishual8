package myvisual.mixin;

import myvisual.Module;
import myvisual.Opt;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HandMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void myvisual$push(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
            float swing, ItemStack item, float equip, MatrixStack m, VertexConsumerProvider v, int light,
            CallbackInfo ci) {
        m.push();
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == Arm.RIGHT ? 1 : -1;
        if (Module.HAND.on) m.translate(Opt.HX.val * side, Opt.HY.val, Opt.HZ.val);
        // поворот и размер вокруг руки, а не камеры
        m.translate(0.56f * side, -0.52f, -0.72f);
        if (Module.HAND.on) m.scale(Opt.HS.val, Opt.HS.val, Opt.HS.val);
        if (Module.SWING.on && swing > 0) {
            float s = (float) Math.sin(swing * Math.PI);
            int style = (int) Opt.SWING_STYLE.val;
            if (style == 0) m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(swing * 360 * side));
            else if (style == 1) m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-70 * s));
            else m.translate(0, 0, -0.35f * s);
        }
        m.translate(-0.56f * side, 0.52f, 0.72f);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void myvisual$pop(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
            float swing, ItemStack item, float equip, MatrixStack m, VertexConsumerProvider v, int light,
            CallbackInfo ci) {
        m.pop();
    }
}
