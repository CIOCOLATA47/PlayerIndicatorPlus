package me.cioco.playerindicatorplus.render;

import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public final class PlayerIndicatorPipelines {

    private static final Identifier PIPELINE_NS =
            Identifier.fromNamespaceAndPath("playerindicatorplus", "pipelines");

    private static final DepthStencilState NO_DEPTH =
            new DepthStencilState(CompareOp.ALWAYS_PASS, false, 0.0F, 0.0F);

    private static RenderPipeline cutoutSeeThrough;
    private static RenderPipeline flatOverlay;

    private PlayerIndicatorPipelines() {
    }

    public static void register() {
        if (cutoutSeeThrough != null && flatOverlay != null) {
            return;
        }
        cutoutSeeThrough = buildCutoutSeeThrough();
        flatOverlay = buildFlatOverlay();
    }

    private static RenderPipeline buildCutoutSeeThrough() {
        RenderPipeline.Builder builder = RenderPipeline.builder();

        builder.withLocation(Identifier.fromNamespaceAndPath(
                "playerindicatorplus",
                "pipeline/cutout_see_through"
        ));

        builder.withVertexShader(Identifier.withDefaultNamespace("core/entity"));
        builder.withFragmentShader(Identifier.withDefaultNamespace("core/entity"));

        for (String flag : RenderPipelines.ENTITY_CUTOUT.getShaderDefines().flags()) {
            builder.withShaderDefine(flag);
        }

        builder.withShaderDefine("ALPHA_CUTOUT", 0.1F);

        for (BindGroupLayout layout : RenderPipelines.ENTITY_CUTOUT.getBindGroupLayouts()) {
            builder.withBindGroupLayout(layout);
        }

        var colorTargets = RenderPipelines.ENTITY_CUTOUT.getColorTargetStates();
        for (int i = 0; i < colorTargets.size(); i++) {
            ColorTargetState state = colorTargets.get(i);
            if (state != null) {
                builder.withColorTargetState(i, state);
            } else {
                builder.withUnusedColorTargetState(i);
            }
        }

        builder.withPolygonMode(RenderPipelines.ENTITY_CUTOUT.getPolygonMode());
        builder.withCull(RenderPipelines.ENTITY_CUTOUT.isCull());

        var vertexFormats = RenderPipelines.ENTITY_CUTOUT.getVertexFormatBindings();
        for (int i = 0; i < vertexFormats.size(); i++) {
            VertexFormat format = vertexFormats.get(i);
            if (format != null) {
                builder.withVertexBinding(i, format);
            }
        }

        builder.withPrimitiveTopology(RenderPipelines.ENTITY_CUTOUT.getPrimitiveTopology());
        builder.withPushConstantSize(RenderPipelines.ENTITY_CUTOUT.pushConstantSize());

        builder.withDepthStencilState(NO_DEPTH);

        return builder.build();
    }

    private static RenderPipeline buildFlatOverlay() {
        RenderPipeline.Builder builder = RenderPipeline.builder();

        builder.withLocation(Identifier.fromNamespaceAndPath(
                "playerindicatorplus",
                "pipeline/flat_overlay"
        ));

        builder.withVertexShader(Identifier.withDefaultNamespace("core/position_color"));
        builder.withFragmentShader(Identifier.withDefaultNamespace("core/position_color"));

        for (String flag : RenderPipelines.DEBUG_FILLED_BOX.getShaderDefines().flags()) {
            builder.withShaderDefine(flag);
        }

        for (BindGroupLayout layout : RenderPipelines.DEBUG_FILLED_BOX.getBindGroupLayouts()) {
            builder.withBindGroupLayout(layout);
        }

        var colorTargets = RenderPipelines.DEBUG_FILLED_BOX.getColorTargetStates();
        for (int i = 0; i < colorTargets.size(); i++) {
            ColorTargetState state = colorTargets.get(i);
            if (state != null) {
                builder.withColorTargetState(i, state);
            } else {
                builder.withUnusedColorTargetState(i);
            }
        }

        builder.withPolygonMode(RenderPipelines.DEBUG_FILLED_BOX.getPolygonMode());
        builder.withCull(false);

        var vertexFormats = RenderPipelines.DEBUG_FILLED_BOX.getVertexFormatBindings();
        for (int i = 0; i < vertexFormats.size(); i++) {
            VertexFormat format = vertexFormats.get(i);
            if (format != null) {
                builder.withVertexBinding(i, format);
            }
        }

        builder.withPrimitiveTopology(RenderPipelines.DEBUG_FILLED_BOX.getPrimitiveTopology());
        builder.withPushConstantSize(RenderPipelines.DEBUG_FILLED_BOX.pushConstantSize());

        builder.withDepthStencilState(NO_DEPTH);

        return builder.build();
    }

    public static RenderType cutoutSeeThrough(Identifier texture) {
        ensureRegistered();

        RenderSetup setup = RenderSetup
                .builder(cutoutSeeThrough)
                .withTexture("Sampler0", texture)
                .useLightmap()
                .useOverlay()
                .createRenderSetup();

        return RenderType.create("playerindicatorplus_cutout_see_through", setup);
    }

    public static RenderType flatOverlay() {
        ensureRegistered();

        RenderSetup setup = RenderSetup
                .builder(flatOverlay)
                .createRenderSetup();

        return RenderType.create("playerindicatorplus_flat_overlay", setup);
    }

    private static void ensureRegistered() {
        if (cutoutSeeThrough == null || flatOverlay == null) {
            register();
        }
    }
}