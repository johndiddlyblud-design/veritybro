package com.verityblock;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Vector3f;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

public class SphereModel extends BakedModelWrapper<BakedModel> {
    private static final ResourceLocation TEX = new ResourceLocation(Verity.ID, "block/verity");
    private static final ResourceLocation OBJ = new ResourceLocation(Verity.ID, "sphere/verity.obj");
    private List<BakedQuad> quads;
    private ItemTransforms transforms;

    public SphereModel(BakedModel original) {
        super(original);
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
        return List.of(this);
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean left) {
        getTransforms().getTransform(context).apply(left, pose);
        return this;
    }

    @Override
    public synchronized ItemTransforms getTransforms() {
        if (transforms == null) {
            ItemTransforms b = Minecraft.getInstance().getModelManager()
                    .getModel(new ModelResourceLocation("minecraft", "stone", "inventory")).getTransforms();
            ItemTransform handR = new ItemTransform(new Vector3f(0, -90, 0), new Vector3f(), new Vector3f(0.5F, 0.5F, 0.5F));
            ItemTransform handL = new ItemTransform(new Vector3f(0, 90, 0), new Vector3f(), new Vector3f(0.5F, 0.5F, 0.5F));
            ItemTransform thirdR = new ItemTransform(new Vector3f(90, 90, 0), new Vector3f(0, 2.5F, 0), new Vector3f(0.375F, 0.375F, 0.375F));
            ItemTransform thirdL = new ItemTransform(new Vector3f(90, -90, 0), new Vector3f(0, 2.5F, 0), new Vector3f(0.375F, 0.375F, 0.375F));
            ItemTransform gui = new ItemTransform(new Vector3f(0, -90, 0), new Vector3f(), new Vector3f(0.8F, 0.8F, 0.8F));
            transforms = new ItemTransforms(
                    thirdL, thirdR, handL, handR,
                    b.getTransform(ItemDisplayContext.HEAD),
                    gui,
                    b.getTransform(ItemDisplayContext.GROUND),
                    b.getTransform(ItemDisplayContext.FIXED));
        }
        return transforms;
    }
    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand) {
        return side == null ? quads() : List.of();
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType type) {
        return getQuads(state, side, rand);
    }

    private synchronized List<BakedQuad> quads() {
        if (quads == null) quads = build();
        return quads;
    }

    private static List<BakedQuad> build() {
        TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS).getSprite(TEX);
        List<float[]> v = new ArrayList<>();
        List<float[]> t = new ArrayList<>();
        List<float[]> n = new ArrayList<>();
        List<BakedQuad> out = new ArrayList<>();
        try (BufferedReader r = Minecraft.getInstance().getResourceManager().openAsReader(OBJ)) {
            String l;
            while ((l = r.readLine()) != null) {
                String[] p = l.trim().split("\\s+");
                switch (p[0]) {
                    case "v" -> v.add(new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3])});
                    case "vt" -> t.add(new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2])});
                    case "vn" -> n.add(new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3])});
                    case "f" -> out.add(quad(p, v, t, n, sprite));
                    default -> {
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out;
    }

    private static BakedQuad quad(String[] p, List<float[]> v, List<float[]> t, List<float[]> n, TextureAtlasSprite s) {
        int[] d = new int[32];
        float ax = 0, ay = 0, az = 0;
        for (int i = 0; i < 4; i++) {
            String[] k = p[Math.min(i, p.length - 2) + 1].split("/");
            float[] pos = v.get(Integer.parseInt(k[0]) - 1);
            float[] uv = t.get(Integer.parseInt(k[1]) - 1);
            float[] nm = n.get(Integer.parseInt(k[2]) - 1);
            ax += nm[0];
            ay += nm[1];
            az += nm[2];
            int o = i * 8;
            d[o] = Float.floatToRawIntBits(pos[0]);
            d[o + 1] = Float.floatToRawIntBits(pos[1]);
            d[o + 2] = Float.floatToRawIntBits(pos[2]);
            d[o + 3] = -1;
            d[o + 4] = Float.floatToRawIntBits(s.getU(uv[0] * 16.0F));
            d[o + 5] = Float.floatToRawIntBits(s.getV((1.0F - uv[1]) * 16.0F));
            d[o + 7] = ((byte) (nm[0] * 127) & 255) | ((byte) (nm[1] * 127) & 255) << 8 | ((byte) (nm[2] * 127) & 255) << 16;
        }
        return new BakedQuad(d, -1, Direction.getNearest(ax, ay, az), s, true);
    }
}
