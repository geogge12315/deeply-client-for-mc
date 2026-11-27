package com.deepclient.render;

import com.deepclient.DeepClient;
import com.deepclient.module.modules.misc.WaypointsModule;
import com.deepclient.module.modules.render.EspModule;
import com.deepclient.module.modules.render.TracersModule;
import com.deepclient.waypoints.Waypoint;
import com.deepclient.waypoints.WaypointStore;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 世界渲染：Tracers 连线 / ESP 方框 / Waypoints 标记。
 * 顶点使用相机相对坐标（相机位置来自 ctx.worldState().cameraRenderState.pos）。
 */
public final class WorldRenderHandler {

    private WorldRenderHandler() {
    }

    public static void register() {
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(WorldRenderHandler::render);
    }

    private static void render(WorldRenderContext ctx) {
        DeepClient dc = DeepClient.INSTANCE;
        Minecraft mc = Minecraft.getInstance();
        if (dc == null || mc.player == null || mc.level == null) return;

        PoseStack matrices = ctx.matrices();
        PoseStack.Pose pose = matrices.last();
        MultiBufferSource consumers = ctx.consumers();
        Vec3 cam = ctx.worldState().cameraRenderState.pos;

        renderEsp(mc, pose, consumers, cam);
        renderTracers(mc, pose, consumers, cam);
        renderWaypoints(mc, pose, consumers, cam);
    }

    // ---------------- ESP ----------------

    private static void renderEsp(Minecraft mc, PoseStack.Pose pose, MultiBufferSource consumers, Vec3 cam) {
        EspModule esp = DeepClient.INSTANCE.moduleManager.getByClass(EspModule.class);
        if (esp == null || !esp.isEnabled()) return;

        double range = esp.range.get();
        int color = forceColor(esp.boxColor.get());
        VertexConsumer vc = consumers.getBuffer(RenderTypes.lines());

        for (Entity e : mc.level.entitiesForRendering()) {
            if (!targetMatches(esp.targets.getMode(), e, mc)) continue;
            if (e.position().distanceTo(mc.player.getEyePosition()) > range) continue;

            AABB box = e.getBoundingBox().inflate(0.12);
            drawBoxEdges(pose, vc, box, cam, color);
        }
    }

    // ---------------- Tracers ----------------

    private static void renderTracers(Minecraft mc, PoseStack.Pose pose, MultiBufferSource consumers, Vec3 cam) {
        TracersModule mod = DeepClient.INSTANCE.moduleManager.getByClass(TracersModule.class);
        if (mod == null || !mod.isEnabled()) return;

        double range = mod.range.get();
        int color = forceColor(mod.color.get());
        VertexConsumer vc = consumers.getBuffer(RenderTypes.lines());

        Vec3 start = mc.player.getEyePosition();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!targetMatches(mod.targets.getMode(), e, mc)) continue;
            if (start.distanceTo(e.getEyePosition()) > range) continue;

            Vec3 end = e.getBoundingBox().getCenter();
            line(pose, vc,
                    start.x - cam.x, start.y - cam.y, start.z - cam.z,
                    end.x - cam.x, end.y - cam.y, end.z - cam.z,
                    color);
        }
    }

    // ---------------- Waypoints ----------------

    private static void renderWaypoints(Minecraft mc, PoseStack.Pose pose, MultiBufferSource consumers, Vec3 cam) {
        WaypointsModule wp = DeepClient.INSTANCE.moduleManager.getByClass(WaypointsModule.class);
        if (wp == null || !wp.isEnabled()) return;

        double range = wp.renderRange.get();
        Vec3 start = mc.player.getEyePosition();
        VertexConsumer vc = consumers.getBuffer(RenderTypes.lines());

        for (Waypoint w : WaypointStore.all()) {
            if (!w.visible) continue;
            if (start.distanceTo(new Vec3(w.x, w.y, w.z)) > range) continue;

            int color = forceColor(w.color);

            if (w.x == 0 && w.y == 0 && w.z == 0) continue; // 防呆：全 0 坐标不画

            if (wp.showBoxes.get()) {
                AABB box = new AABB(w.x - 0.4, w.y, w.z - 0.4, w.x + 0.4, w.y + 2.0, w.z + 0.4);
                drawBoxEdges(pose, vc, box, cam, color);
            }
            if (wp.showLines.get()) {
                line(pose, vc,
                        start.x - cam.x, start.y - cam.y, start.z - cam.z,
                        w.x - cam.x, w.y + 1 - cam.y, w.z - cam.z,
                        color);
            }
        }
    }

    // ---------------- 基础绘制 ----------------

    /** 目标过滤：玩家 / 敌对 / 全部 */
    private static boolean targetMatches(String mode, Entity e, Minecraft mc) {
        if (e == mc.player || !e.isAlive()) return false;
        return switch (mode) {
            case "玩家" -> e instanceof Player;
            case "敌对" -> e instanceof Monster;
            default -> true;
        };
    }

    /** 颜色强制不透明，避免线条不可见 */
    private static int forceColor(int color) {
        return (color & 0xFFFFFF) | 0xFF000000;
    }

    /** 一条线段（两个顶点，法线沿线方向） */
    private static void line(PoseStack.Pose pose, VertexConsumer vc,
                             double x1, double y1, double z1,
                             double x2, double y2, double z2, int color) {
        double dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4) return;
        float nx = (float) (dx / len), ny = (float) (dy / len), nz = (float) (dz / len);

        vc.addVertex(pose, (float) x1, (float) y1, (float) z1)
                .setColor(color)
                .setLineWidth(1.0F)
                .setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, (float) x2, (float) y2, (float) z2)
                .setColor(color)
                .setLineWidth(1.0F)
                .setNormal(pose, nx, ny, nz);
    }

    /** 轴对齐盒子的 12 条棱 */
    private static void drawBoxEdges(PoseStack.Pose pose, VertexConsumer vc, AABB box, Vec3 cam, int color) {
        double minX = box.minX - cam.x, minY = box.minY - cam.y, minZ = box.minZ - cam.z;
        double maxX = box.maxX - cam.x, maxY = box.maxY - cam.y, maxZ = box.maxZ - cam.z;

        // 底面
        line(pose, vc, minX, minY, minZ, maxX, minY, minZ, color);
        line(pose, vc, maxX, minY, minZ, maxX, minY, maxZ, color);
        line(pose, vc, maxX, minY, maxZ, minX, minY, maxZ, color);
        line(pose, vc, minX, minY, maxZ, minX, minY, minZ, color);
        // 顶面
        line(pose, vc, minX, maxY, minZ, maxX, maxY, minZ, color);
        line(pose, vc, maxX, maxY, minZ, maxX, maxY, maxZ, color);
        line(pose, vc, maxX, maxY, maxZ, minX, maxY, maxZ, color);
        line(pose, vc, minX, maxY, maxZ, minX, maxY, minZ, color);
        // 四条棱柱
        line(pose, vc, minX, minY, minZ, minX, maxY, minZ, color);
        line(pose, vc, maxX, minY, minZ, maxX, maxY, minZ, color);
        line(pose, vc, maxX, minY, maxZ, maxX, maxY, maxZ, color);
        line(pose, vc, minX, minY, maxZ, minX, maxY, maxZ, color);
    }
}
