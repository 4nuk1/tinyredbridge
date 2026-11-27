package com.example.tinybridge.client;

import com.dannyandson.tinyredstone.blocks.Side;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Matrix4f;

/**
 * Рисует кубик клетки. Выбранная сторона красная, остальные серые.
 * Кубик занимает (0..1)^3 в локальных координатах клетки.
 */
public final class BridgeRender {
    private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("block/white_concrete");
    private static final int GRAY = 0x808080;
    private static final int RED = 0xE02020;

    private BridgeRender() {}

    public static void render(PoseStack ps, MultiBufferSource buf, int light, int overlay, float alpha, Side out, boolean powered) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(WHITE);
        VertexConsumer vc = buf.getBuffer(RenderType.translucent());
        Matrix4f m = ps.last().pose();
        int a = Math.max(0, Math.min(255, (int) (alpha * 255)));
        float u0 = sprite.getU0(), u1 = sprite.getU1(), v0 = sprite.getV0(), v1 = sprite.getV1();

        // -Z = север, +Z = юг, +X = восток, -X = запад, +Y = вверх
        face(vc, m, ps, 0, 0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 0, 0, 0, -1, col(powered, out == Side.FRONT), a, light, overlay, u0, u1, v0, v1); // north
        face(vc, m, ps, 1, 0, 1, 0, 0, 1, 0, 1, 1, 1, 1, 1, 0, 0, 1, col(powered, out == Side.BACK), a, light, overlay, u0, u1, v0, v1); // south
        face(vc, m, ps, 1, 0, 0, 1, 0, 1, 1, 1, 1, 1, 1, 0, 1, 0, 0, col(powered, out == Side.RIGHT), a, light, overlay, u0, u1, v0, v1);  // east
        face(vc, m, ps, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 1, 1, -1, 0, 0, col(powered, out == Side.LEFT), a, light, overlay, u0, u1, v0, v1); // west
        face(vc, m, ps, 0, 1, 0, 1, 1, 0, 1, 1, 1, 0, 1, 1, 0, 1, 0, col(powered, out == Side.TOP), a, light, overlay, u0, u1, v0, v1);    // up
        face(vc, m, ps, 0, 0, 1, 1, 0, 1, 1, 0, 0, 0, 0, 0, 0, -1, 0, col(powered, out == Side.BOTTOM), a, light, overlay, u0, u1, v0, v1);                        // down
    }

    private static final int DARK_RED = 0x601010;

    /** Выбранная грань: ярко-красная, если выход активен, тёмно-красная, если погашен входным сигналом. */
    private static int col(boolean powered, boolean selected) { return selected ? (powered ? DARK_RED : RED) : GRAY; }

    /** Грань по четырём вершинам (порядок обхода против часовой, если смотреть снаружи). */
    private static void face(VertexConsumer vc, Matrix4f m, PoseStack ps,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3,
                             float nx, float ny, float nz, int rgb, int a, int light, int overlay,
                             float u0, float u1, float v0, float v1) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        var pose = ps.last();
        // грань рисуется с обоими порядками обхода, чтобы не зависеть от face culling
        float[][] vs = { {x0, y0, z0, u0, v1}, {x1, y1, z1, u1, v1}, {x2, y2, z2, u1, v0}, {x3, y3, z3, u0, v0} };
        for (int i = 0; i < 4; i++) vertex(vc, m, pose, vs[i], r, g, b, a, light, overlay, nx, ny, nz);
        for (int i = 3; i >= 0; i--) vertex(vc, m, pose, vs[i], r, g, b, a, light, overlay, -nx, -ny, -nz);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, PoseStack.Pose pose, float[] v, int r, int g, int b, int a,
                               int light, int overlay, float nx, float ny, float nz) {
        vc.addVertex(m, v[0], v[1], v[2]).setColor(r, g, b, a).setUv(v[3], v[4])
                .setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
