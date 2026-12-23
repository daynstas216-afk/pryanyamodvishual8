package myvisual;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class MyVisual implements ClientModInitializer {
    private boolean gaveVision = false;
    private boolean wasOnGround = true;

    @Override
    public void onInitializeClient() {
        // правый Shift - меню
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Меню Пряня Визуал", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Пряня Визуал"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new MenuScreen());
            tick(client);
        });

        WorldRenderEvents.AFTER_ENTITIES.register(Cosmetics::render);
        HudRenderCallback.EVENT.register((context, tickCounter) -> drawHud(context));

        // частицы при ударе
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (Module.HIT.on && world.isClient) {
                MinecraftClient.getInstance().particleManager.addEmitter(entity, ParticleTypes.ENCHANTED_HIT);
            }
            return ActionResult.PASS;
        });
    }

    private void tick(MinecraftClient client) {
        var p = client.player;
        if (p == null || client.world == null || client.isPaused()) return;

        if (Module.AUTO_SPRINT.on && client.options.forwardKey.isPressed() && !p.isSneaking()
                && !p.isUsingItem() && !p.horizontalCollision && p.getHungerManager().getFoodLevel() > 6) {
            p.setSprinting(true);
        }

        if (Module.AUTO_JUMP.on && client.options.forwardKey.isPressed() && p.isOnGround()
                && p.horizontalCollision) {
            p.jump();
        }

        if (Module.CIRCLE.on && wasOnGround && !p.isOnGround() && p.getVelocity().y > 0) {
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2 * i / 40;
                client.world.addParticle(new DustParticleEffect(Module.color(), 0.8f),
                        p.getX() + Math.cos(a) * 0.8, p.prevY + 0.05, p.getZ() + Math.sin(a) * 0.8, 0, 0, 0);
            }
        }
        wasOnGround = p.isOnGround();

        if (Module.AMBIENT.on) {
            var r = p.getRandom();
            client.world.addParticle(ParticleTypes.END_ROD, p.getX() + r.nextDouble() * 20 - 10,
                    p.getY() + r.nextDouble() * 6, p.getZ() + r.nextDouble() * 20 - 10, 0, 0.01, 0);
        }

        if (Module.FULLBRIGHT.on) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            gaveVision = true;
        } else if (gaveVision) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveVision = false;
        }

        if (Module.TRAIL.on && p.getVelocity().horizontalLengthSquared() > 0.005) {
            client.world.addParticle(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 0.2, p.getZ(), 0, 0, 0);
        }
    }

    private void box(DrawContext c, int x, int y, int w, int h) {
        c.fill(x + 2, y, x + w - 2, y + h, 0xE0151522);
        c.fill(x, y + 2, x + 2, y + h - 2, 0xE0151522);
        c.fill(x + w - 2, y + 2, x + w, y + h - 2, 0xE0151522);
    }

    private void panel(DrawContext c, String text, int x, int y) {
        var tr = MinecraftClient.getInstance().textRenderer;
        box(c, x, y, tr.getWidth(text) + 12, 14);
        c.drawTextWithShadow(tr, text, x + 6, y + 3, 0xFFFFFFFF);
    }

    // окно с заголовком и строками {слева, справа}
    private void window(DrawContext c, String title, java.util.List<String[]> rows, int x, int y) {
        var tr = MinecraftClient.getInstance().textRenderer;
        box(c, x, y, 110, 18 + rows.size() * 12);
        c.drawTextWithShadow(tr, title, x + 7, y + 5, 0xFF000000 | Module.color());
        int ry = y + 18;
        for (String[] r : rows) {
            c.drawTextWithShadow(tr, r[0], x + 7, ry, 0xFFDDDDEE);
            c.drawTextWithShadow(tr, r[1], x + 104 - tr.getWidth(r[1]), ry, 0xFF9999AA);
            ry += 12;
        }
    }

    private LivingEntity target;
    private long targetUntil;

    private void drawTarget(DrawContext c, MinecraftClient client) {
        if (client.targetedEntity instanceof LivingEntity e) {
            target = e;
            targetUntil = System.currentTimeMillis() + 2000;
        }
        if (!Module.TARGET.on || target == null || !target.isAlive()
                || System.currentTimeMillis() > targetUntil) return;
        int x = Module.targetX, y = Module.targetY;
        float part = Math.min(1f, target.getHealth() / target.getMaxHealth());
        box(c, x, y, 130, 36);
        if (target instanceof AbstractClientPlayerEntity pl) {
            PlayerSkinDrawer.draw(c, pl.getSkinTextures(), x + 5, y + 6, 24);
        }
        c.drawTextWithShadow(client.textRenderer, target.getName(), x + 34, y + 6, 0xFFFFFFFF);
        c.fill(x + 34, y + 22, x + 124, y + 27, 0xFF33334A);
        c.fill(x + 34, y + 22, x + 34 + (int) (90 * part), y + 27, 0xFF000000 | Module.color());
        int ix = x;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = target.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            c.drawItem(stack, ix, y + 39);
            ix += 18;
        }
    }

    private void drawHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        var p = client.player;
        if (p == null || client.options.hudHidden) return;
        drawTarget(context, client);
        int sw = context.getScaledWindowWidth();

        if (Module.HUD.on) {
            var net = client.getNetworkHandler();
            var me = net == null ? null : net.getPlayerListEntry(p.getUuid());
            String top = "Пряня  |  " + p.getName().getString() + "  |  " + (me == null ? 0 : me.getLatency())
                    + " ms  |  " + client.getCurrentFps() + " FPS";
            panel(context, top, (sw - client.textRenderer.getWidth(top) - 12) / 2, 5);
        }
        int x = Module.hudX, y = Module.hudY;
        var effects = new java.util.ArrayList<String[]>();
        for (StatusEffectInstance e : p.getStatusEffects()) {
            int sec = e.getDuration() / 20;
            effects.add(new String[]{e.getEffectType().value().getName().getString(),
                    e.isInfinite() ? "∞" : sec / 60 + ":" + String.format("%02d", sec % 60)});
        }
        if (Module.HUD.on && !effects.isEmpty()) {
            window(context, "Зелья", effects, x, y);
            y += 22 + effects.size() * 12;
        }
        if (Module.COORDS.on) {
            double bps = Math.hypot(p.getX() - p.prevX, p.getZ() - p.prevZ) * 20;
            panel(context, String.format("%d %d %d | BPS: %.1f",
                    p.getBlockX(), p.getBlockY(), p.getBlockZ(), bps), x, y);
            y += 17;
        }
        if (Module.ARMOR.on) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = p.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                context.drawItem(stack, x, y);
                context.drawStackOverlay(client.textRenderer, stack, x, y);
                y += 18;
            }
        }
        if (Module.LIST.on) {
            var rows = new java.util.ArrayList<String[]>();
            rows.add(new String[]{"Меню", "RShift"});
            for (Module m : Module.values()) {
                if (m.on && rows.size() < 10) rows.add(new String[]{m.title, "вкл"});
            }
            window(context, "Клавиши и функции", rows, sw - 115, 40);
        }
    }
}
