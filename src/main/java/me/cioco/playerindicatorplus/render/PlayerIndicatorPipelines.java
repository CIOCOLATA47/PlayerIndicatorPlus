package me.cioco.playerindicatorplus.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.DebugPrimitiveRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public final class PlayerIndicatorPipelines {

    private static final DepthStencilState NO_DEPTH =
            new DepthStencilState(CompareOp.ALWAYS_PASS, false);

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
        RenderPipeline entityCutout = RenderPipelines.entity(
                new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.CUTOUT, null)
        );

        RenderPipeline.Builder builder = RenderPipeline.builder();

        builder.withLocation(Identifier.fromNamespaceAndPath(
                "playerindicatorplus",
                "pipeline/cutout_see_through"
        ));

        builder.withVertexShader(Identifier.withDefaultNamespace("core/entity"));
        builder.withFragmentShader(Identifier.withDefaultNamespace("core/entity"));

        for (String flag : entityCutout.getShaderDefines().flags()) {
            builder.withShaderDefine(flag);
        }
        builder.withShaderDefine("ALPHA_CUTOUT", 0.1f);

        for (BindGroupLayout layout : entityCutout.getBindGroupLayouts()) {
            builder.withBindGroupLayout(layout);
        }

        var colorTargets = entityCutout.getColorTargetStates();
        for (int i = 0; i < colorTargets.size(); i++) {
            ColorTargetState state = colorTargets.get(i);
            if (state != null) {
                builder.withColorTargetState(i, state);
            } else {
                builder.withUnusedColorTargetState(i);
            }
        }

        builder.withPolygonMode(entityCutout.getPolygonMode());
        builder.withCull(entityCutout.isCull());

        var vertexFormats = entityCutout.getVertexFormatBindings();
        for (int i = 0; i < vertexFormats.size(); i++) {
            VertexFormat format = vertexFormats.get(i);
            if (format != null) {
                builder.withVertexBinding(i, format);
            }
        }

        builder.withPrimitiveTopology(entityCutout.getPrimitiveTopology());
        builder.withPushConstantSize(entityCutout.pushConstantSize());

        builder.withDepthStencilState(NO_DEPTH);

        return builder.build();
    }

    private static RenderPipeline buildFlatOverlay() {
        RenderPipeline debugFill = RenderPipelines.debugPrimitive(
                new RenderPipelines.DebugPrimitiveParameters(
                        DebugPrimitiveRenderPipelineVariant.QUADS,
                        null
                )
        );

        RenderPipeline.Builder builder = RenderPipeline.builder();

        builder.withLocation(Identifier.fromNamespaceAndPath(
                "playerindicatorplus",
                "pipeline/flat_overlay"
        ));

        builder.withVertexShader(Identifier.withDefaultNamespace("core/position_color"));
        builder.withFragmentShader(Identifier.withDefaultNamespace("core/position_color"));

        for (String flag : debugFill.getShaderDefines().flags()) {
            builder.withShaderDefine(flag);
        }

        for (BindGroupLayout layout : debugFill.getBindGroupLayouts()) {
            builder.withBindGroupLayout(layout);
        }

        var colorTargets = debugFill.getColorTargetStates();
        for (int i = 0; i < colorTargets.size(); i++) {
            ColorTargetState state = colorTargets.get(i);
            if (state != null) {
                builder.withColorTargetState(i, state);
            } else {
                builder.withUnusedColorTargetState(i);
            }
        }

        builder.withPolygonMode(debugFill.getPolygonMode());
        builder.withCull(false);

        var vertexFormats = debugFill.getVertexFormatBindings();
        for (int i = 0; i < vertexFormats.size(); i++) {
            VertexFormat format = vertexFormats.get(i);
            if (format != null) {
                builder.withVertexBinding(i, format);
            }
        }

        builder.withPrimitiveTopology(debugFill.getPrimitiveTopology());
        builder.withPushConstantSize(debugFill.pushConstantSize());

        builder.withDepthStencilState(NO_DEPTH);

        return builder.build();
    }

    public static RenderType cutoutSeeThrough(Identifier texture) {
        ensureRegistered();

        RenderSetup setup = RenderSetup.nonOitBuilder(cutoutSeeThrough)
                .withTexture("Sampler0", texture)
                .useLightmap()
                .useOverlay()
                .createRenderSetup();

        return RenderType.create("playerindicatorplus_cutout_see_through", setup);
    }

    public static RenderType flatOverlay() {
        ensureRegistered();

        RenderSetup setup = RenderSetup.nonOitBuilder(flatOverlay)
                .createRenderSetup();

        return RenderType.create("playerindicatorplus_flat_overlay", setup);
    }

    private static void ensureRegistered() {
        if (cutoutSeeThrough == null || flatOverlay == null) {
            register();
        }
    }
}