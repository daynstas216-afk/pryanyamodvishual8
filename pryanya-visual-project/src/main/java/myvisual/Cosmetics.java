
package myvisual;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class Cosmetics {

    private static LivingEntity target;
    private static long until;
    private static VertexConsumer vc;
    private static Matrix4f mat;

    // Контуры крыльев: {в сторону, вверх}
    private static final float[][][] WINGS = {
            {
                    {0.3f, 0.5f}, {1.0f, 0.8f},
                    {1.5f, 0.5f}, {1.1f, 0.25f},
                    {1.3f, 0}, {0.8f, -0.15f},
                    {0.9f, -0.5f}, {0.2f, -0.3f}
            },
            {
                    {0.4f, 0.7f}, {1.6f, 0.9f},
                    {1.3f, 0.1f}, {1.1f, 0.3f},
                    {0.9f, -0.4f}, {0.6f, 0},
                    {0.3f, -0.6f}
            },
            {
                    {0.5f, 0.8f}, {1.2f, 0.9f},
                    {1.3f, 0.4f}, {0.3f, 0},
                    {1.0f, -0.3f}, {0.8f, -0.8f},
                    {0.2f, -0.4f}
            }
    };

    public static void render(WorldRenderContext ctx) {

        MinecraftClient client = MinecraftClient.getInstance();
        var p = client.player;

        if (p == null || ctx.consumers() == null || ctx.matrixStack() == null) {
            return;
        }

        float td = ctx.tickCounter().getTickDelta(false);
        Vec3d cam = ctx.camera().getPos();

        vc = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        mat = ctx.matrixStack().peek().getPositionMatrix();

        int col = 0xC0000000 | Module.color();
        double time = System.currentTimeMillis() / 1000.0;

        // Своя косметика: только от третьего лица
        if (!client.options.getPerspective().isFirstPerson() && !p.isInvisible()) {

            Vec3d o = p.getLerpedPos(td).subtract(cam);
            double head = o.y + p.getHeight();

            // Шляпа
            if (Module.HAT.on) {
                for (int i = 0; i < 32; i++) {

                    double a = i * Math.PI / 16;
                    double b = (i + 1) * Math.PI / 16;

                    Vec3d top = new Vec3d(o.x, head + 0.3, o.z);

                    quad(
                            top,
                            top,
                            new Vec3d(
                                    o.x + Math.cos(b) * 0.6,
                                    head,
                                    o.z + Math.sin(b) * 0.6
                            ),
                            new Vec3d(
                                    o.x + Math.cos(a) * 0.6,
                                    head,
                                    o.z + Math.sin(a) * 0.6
                            ),
                            col
                    );
                }
            }

            // Нимб
            if (Module.HALO.on) {
                ring(o.x, head + 0.4, o.z, 0.28, 0.38, col);
            }

            // Уши и рога
            double hy = Math.toRadians(p.headYaw);
            double rx = Math.cos(hy);
            double rz = Math.sin(hy);

            for (int dir = -1; dir <= 1; dir += 2) {

                Vec3d base = new Vec3d(
                        o.x + rx * 0.18 * dir,
                        head,
                        o.z + rz * 0.18 * dir
                );

                Vec3d l = base.add(-rx * 0.09, 0, -rz * 0.09);
                Vec3d r = base.add(rx * 0.09, 0, rz * 0.09);

                if (Module.EARS.on) {
                    quad(
                            l,
                            base.add(0, 0.25, 0),
                            base.add(0, 0.25, 0),
                            r,
                            col
                    );
                }

                if (Module.HORNS.on) {

                    Vec3d tip = base.add(
                            rx * 0.18 * dir,
                            0.3,
                            rz * 0.18 * dir
                    );

                    quad(l, tip, tip, r, 0xF0DD2222);
                }
            }

            // Плащ
            if (Module.CAPE.on) {

                double yaw = Math.toRadians(p.bodyYaw);

                double fx = -Math.sin(yaw);
                double fz = Math.cos(yaw);

                double sx = fz * 0.3;
                double sz = -fx * 0.3;

                double sway = 0.3
                        + Math.sin(time * 3) * 0.08
                        + Math.min(0.5, p.getVelocity().horizontalLength() * 2);

                Vec3d top = new Vec3d(
                        o.x - fx * 0.17,
                        o.y + p.getHeight() * 0.75,
                        o.z - fz * 0.17
                );

                Vec3d low = top.add(
                        -fx * sway,
                        -0.95,
                        -fz * sway
                );

                quad(
                        top.add(sx, 0, sz),
                        top.add(-sx, 0, -sz),
                        low.add(-sx, 0, -sz),
                        low.add(sx, 0, sz),
                        col
                );
            }

            // Крылья
            if (Module.WINGS.on) {

                double yaw = Math.toRadians(p.bodyYaw);

                double fx = -Math.sin(yaw);
                double fz = Math.cos(yaw);

                double flap = 0.35 + Math.sin(time * 3) * 0.25;

                for (int dir = -1; dir <= 1; dir += 2) {

                    double sx = fz * dir * Math.cos(flap)
                            - fx * Math.sin(flap);

                    double sz = -fx * dir * Math.cos(flap)
                            - fz * Math.sin(flap);

                    Vec3d root = new Vec3d(
                            o.x - fx * 0.2,
                            o.y + 1.2,
                            o.z - fz * 0.2
                    );

                    int wingStyle = Math.max(
                            0,
                            Math.min(WINGS.length - 1, (int) Opt.WING_STYLE.val)
                    );

                    float[][] shape = WINGS[wingStyle];
                    double k = Opt.WING_SIZE.val;

                    for (int i = 0; i + 1 < shape.length; i++) {

                        Vec3d q = root.add(
                                sx * shape[i][0] * k,
                                shape[i][1] * k,
                                sz * shape[i][0] * k
                        );

                        Vec3d n = root.add(
                                sx * shape[i + 1][0] * k,
                                shape[i + 1][1] * k,
                                sz * shape[i + 1][0] * k
                        );

                        quad(
                                root,
                                q,
                                n,
                                n,
                                i % 2 == 0 ? col : col & 0x90FFFFFF
                        );
                    }
                }
            }
        }

        // Круг под игроком
        if (Module.CIRCLE.on) {

            Vec3d o = p.getLerpedPos(td).subtract(cam);

            double pulse = Math.sin(time * 4) * 0.08;

            ring(
                    o.x,
                    o.y + 0.06,
                    o.z,
                    Opt.CIRCLE_SIZE.val * 0.8 + pulse,
                    Opt.CIRCLE_SIZE.val + pulse,
                    col
            );

            ring(o.x, o.y + 0.06, o.z, 0.45, 0.52, col);
        }

        // Определение цели
        if (client.targetedEntity instanceof LivingEntity e) {
            target = e;
            until = System.currentTimeMillis() + 2000;
        }

        // ESP
        if (!Module.ESP.on
                || target == null
                || !target.isAlive()
                || System.currentTimeMillis() > until) {
            return;
        }

        Vec3d t = target.getLerpedPos(td).subtract(cam);

        double r = target.getWidth() * 0.8 * Opt.ESP_SIZE.val;
        double th = target.getHeight();

        int style = (int) Opt.ESP_STYLE.val;

        if (style == 0) {

            ring(
                    t.x,
                    t.y + (Math.sin(time * 3) + 1) / 2 * th,
                    t.z,
                    r,
                    r + 0.1,
                    col
            );

        } else if (style == 1) {

            for (int k = 0; k < 3; k++) {

                for (int i = 0; i < 10; i++) {

                    double a = time * 4 + k * 2.1 - i * 0.14;

                    diamond(
                            t.x + Math.cos(a) * r,
                            t.y + th * (0.25 + 0.25 * k),
                            t.z + Math.sin(a) * r,
                            0.07 - i * 0.006,
                            col
                    );
                }
            }

        } else if (style == 3) {

            double yaw = Math.toRadians(ctx.camera().getYaw());

            Vec3d right = new Vec3d(
                    -Math.cos(yaw),
                    0,
                    -Math.sin(yaw)
            );

            // Немного ближе к камере
            Vec3d mid = t.add(0, th / 2, 0);
            mid = mid.subtract(
                    mid.normalize().multiply(target.getWidth())
            );

            double sz = 0.45 * Opt.ESP_SIZE.val;
            double rot = time * 2;

            for (int k = 0; k < 4; k++) {

                double an = rot + k * Math.PI / 2;

                Vec3d u = right.multiply(Math.cos(an))
                        .add(0, Math.sin(an), 0);

                Vec3d v = right.multiply(-Math.sin(an))
                        .add(0, Math.cos(an), 0);

                Vec3d corner = mid.add(
                        u.multiply(sz)
                ).add(
                        v.multiply(sz)
                );

                for (Vec3d d : new Vec3d[]{u, v}) {

                    Vec3d in = (d == u ? v : u)
                            .multiply(-sz * 0.15);

                    Vec3d end = corner.subtract(
                            d.multiply(sz * 0.6)
                    );

                    quad(
                            corner,
                            end,
                            end.add(in),
                            corner.add(in),
                            col
                    );
                }
            }

        } else if (style == 4) {

            for (int k = 0; k < 3; k++) {

                for (int i = 0; i < 25; i++) {

                    double a = time * 4 + k * 2.1 - i * 0.07;

                    diamond(
                            t.x + Math.cos(a) * r,
                            t.y + th / 2
                                    + Math.sin(a + k * 2) * th * 0.3,
                            t.z + Math.sin(a) * r,
                            0.09 * (1 - i / 27.0),
                            col
                    );
                }
            }

        } else {

            diamond(
                    t.x,
                    t.y + th + 0.5 + Math.sin(time * 3) * 0.1,
                    t.z,
                    0.25 * Opt.ESP_SIZE.val,
                    col
            );
        }
    }

    // Отрисовка кольца
    private static void ring(
            double x,
            double y,
            double z,
            double in,
            double out,
            int col
    ) {

        for (int i = 0; i < 32; i++) {

            double a = i * Math.PI / 16;
            double b = (i + 1) * Math.PI / 16;

            quad(
                    new Vec3d(
                            x + Math.cos(a) * in,
                            y,
                            z + Math.sin(a) * in
                    ),
                    new Vec3d(
                            x + Math.cos(a) * out,
                            y,
                            z + Math.sin(a) * out
                    ),
                    new Vec3d(
                            x + Math.cos(b) * out,
                            y,
                            z + Math.sin(b) * out
                    ),
                    new Vec3d(
                            x + Math.cos(b) * in,
                            y,
                            z + Math.sin(b) * in
                    ),
                    col
            );
        }
    }

    // Отрисовка ромба
    private static void diamond(
            double x,
            double y,
            double z,
            double s,
            int col
    ) {

        Vec3d c = new Vec3d(x, y, z);

        Vec3d up = c.add(0, s * 1.5, 0);
        Vec3d down = c.add(0, -s * 1.5, 0);

        quad(
                up,
                c.add(s, 0, 0),
                down,
                c.add(-s, 0, 0),
                col
        );

        quad(
                up,
                c.add(0, 0, s),
                down,
                c.add(0, 0, -s),
                col
        );
    }

    // Отрисовка четырёхугольника
    private static void quad(
            Vec3d a,
            Vec3d b,
            Vec3d c,
            Vec3d d,
            int col
    ) {

        for (Vec3d v : new Vec3d[]{a, b, c, d, d, c, b, a}) {

            vc.vertex(
                    mat,
                    (float) v.x,
                    (float) v.y,
                    (float) v.z
            ).color(col);
        }
    }
}
