package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

/**
 * Custom non-depth-writing {@link RenderType} definitions for translucent/emissive VFX,
 * ground decals, and AoE warning telegraphs so they never occlude entities, water, or ice
 * behind them and never Z-fight with ground geometry.
 */
public abstract class TeyvatVfxRenderTypes extends RenderType {
    private static final Function<ResourceLocation, RenderType> VFX_EMISSIVE_NO_DEPTH = Util.memoize(tex ->
            RenderType.create(
                    "teyvat_vfx_emissive_nodepth",
                    DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS,
                    256,
                    false,
                    true,
                    RenderType.CompositeState.builder()
                            .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                            .setTextureState(new TextureStateShard(tex, false, false))
                            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                            .setCullState(NO_CULL)
                            .setLightmapState(LIGHTMAP)
                            .setOverlayState(OVERLAY)
                            .setWriteMaskState(COLOR_WRITE)
                            .setDepthTestState(LEQUAL_DEPTH_TEST)
                            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                            .createCompositeState(false)
            )
    );

    private static final Function<ResourceLocation, RenderType> VFX_TRANSLUCENT_NO_DEPTH = Util.memoize(tex ->
            RenderType.create(
                    "teyvat_vfx_translucent_nodepth",
                    DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS,
                    256,
                    false,
                    true,
                    RenderType.CompositeState.builder()
                            .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                            .setTextureState(new TextureStateShard(tex, false, false))
                            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                            .setCullState(NO_CULL)
                            .setLightmapState(LIGHTMAP)
                            .setOverlayState(OVERLAY)
                            .setWriteMaskState(COLOR_WRITE)
                            .setDepthTestState(LEQUAL_DEPTH_TEST)
                            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                            .createCompositeState(false)
            )
    );

    private static final Function<ResourceLocation, RenderType> VFX_ADDITIVE_TEXTURE = Util.memoize(tex ->
            RenderType.create(
                    "teyvat_vfx_additive_texture",
                    DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS,
                    256,
                    false,
                    true,
                    RenderType.CompositeState.builder()
                            .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                            .setTextureState(new TextureStateShard(tex, false, false))
                            .setTransparencyState(ADDITIVE_TRANSPARENCY)
                            .setCullState(NO_CULL)
                            .setLightmapState(LIGHTMAP)
                            .setOverlayState(OVERLAY)
                            .setWriteMaskState(COLOR_WRITE)
                            .setDepthTestState(LEQUAL_DEPTH_TEST)
                            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                            .createCompositeState(false)
            )
    );

    private static final RenderType VFX_TELEGRAPH_COLOR = RenderType.create(
            "teyvat_vfx_telegraph_color",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            256,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                    .createCompositeState(false)
    );

    private static final RenderType VFX_ADDITIVE_COLOR = RenderType.create(
            "teyvat_vfx_additive_color",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            256,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                    .createCompositeState(false)
    );

    private TeyvatVfxRenderTypes(
            String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize,
            boolean affectsCrumbling, boolean sortOnUpload, Runnable setupState, Runnable clearState
    ) {
        super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
    }

    public static RenderType vfxEmissiveNoDepth(ResourceLocation texture) {
        return VFX_EMISSIVE_NO_DEPTH.apply(texture);
    }

    public static RenderType vfxTranslucentNoDepth(ResourceLocation texture) {
        return VFX_TRANSLUCENT_NO_DEPTH.apply(texture);
    }

    public static RenderType vfxTelegraphColor() {
        return VFX_TELEGRAPH_COLOR;
    }

    public static RenderType vfxAdditiveColor() {
        return VFX_ADDITIVE_COLOR;
    }

    public static RenderType vfxAdditiveTexture(ResourceLocation texture) {
        return VFX_ADDITIVE_TEXTURE.apply(texture);
    }

    public static RenderType vfxScrollingWater(ResourceLocation texture, float uOffset, float vOffset) {
        return RenderType.create(
                "teyvat_vfx_scrolling_water",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                256,
                false,
                true,
                RenderType.CompositeState.builder()
                        .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                        .setTextureState(new TextureStateShard(texture, false, false))
                        .setTexturingState(new OffsetTexturingStateShard(uOffset, vOffset))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setLightmapState(LIGHTMAP)
                        .setOverlayState(OVERLAY)
                        .setWriteMaskState(COLOR_WRITE)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                        .createCompositeState(false)
        );
    }
}
