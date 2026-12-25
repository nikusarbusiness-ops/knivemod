package at.knifemod;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import java.util.HashMap;
import java.util.Map;

public final class KnifeRenderer {
    private static final Map<String, ItemStack> PARTS = new HashMap<>();
    // Ruhehaltung je Typ: x, y, z, rx, ry, rz
    private static final float[][] REST = {
            {0.42f, -0.24f, -0.75f, -8, -15, 12},
            {0.40f, -0.30f, -0.72f, -8, -25, 28},
            {0.45f, -0.34f, -0.74f, -10, -30, 22}};

    public static void render(HeldItemRenderer renderer, AbstractClientPlayerEntity player, Hand hand, int type,
                              int material, float swing, float equip, MatrixStack matrices,
                              OrderedRenderCommandQueue queue, int light) {
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        int side = arm == Arm.RIGHT ? 1 : -1;
        float[] p = hand == Hand.MAIN_HAND ? KnifeMod.pose() : new float[Anims.N];
        float[] r = REST[type];
        float hit = (float) Math.sin(Math.sqrt(swing) * Math.PI);

        matrices.push();
        matrices.translate(side * (r[0] + p[Anims.X] - 0.18f * hit),
                r[1] + p[Anims.Y] - 0.6f * equip + 0.06f * hit,
                r[2] + p[Anims.Z] - 0.1f * hit);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (r[4] + p[Anims.RY] + 20 * hit)));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(r[3] + p[Anims.RX] - 60 * hit));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (r[5] + p[Anims.RZ])));
        matrices.scale(0.42f, 0.42f, 0.42f);

        String mat = Config.MATERIALS[material];
        if (type == 0) {
            part(renderer, player, "bali_blade_" + mat, matrices, queue, light);
            handle(renderer, player, "bali_handle_a", -side * 0.65f, side * p[Anims.A], 0.002f, matrices, queue, light);
            handle(renderer, player, "bali_handle_b", side * 0.65f, side * p[Anims.B], -0.002f, matrices, queue, light);
        } else {
            part(renderer, player, (type == 1 ? "karambit_" : "knife_") + mat, matrices, queue, light);
        }
        matrices.pop();
    }

    private static void handle(HeldItemRenderer renderer, AbstractClientPlayerEntity player, String name, float px,
                               float angle, float z, MatrixStack matrices, OrderedRenderCommandQueue queue, int light) {
        matrices.push();
        matrices.translate(px / 16f, 0, z);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angle));
        part(renderer, player, name, matrices, queue, light);
        matrices.pop();
    }

    private static void part(HeldItemRenderer renderer, AbstractClientPlayerEntity player, String name,
                             MatrixStack matrices, OrderedRenderCommandQueue queue, int light) {
        ItemStack stack = PARTS.computeIfAbsent(name, n -> {
            ItemStack s = new ItemStack(Items.STICK);
            s.set(DataComponentTypes.ITEM_MODEL, Identifier.of("knifemod", n));
            return s;
        });
        renderer.renderItem(player, stack, ItemDisplayContext.NONE, matrices, queue, light);
    }
}
