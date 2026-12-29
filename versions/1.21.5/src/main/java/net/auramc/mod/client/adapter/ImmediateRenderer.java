package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.jspecify.annotations.Nullable;

import java.util.OptionalDouble;
import java.util.OptionalInt;

final class ImmediateRenderer {

    private static final String TEXTURE_SAMPLER = "Sampler0";
    private static final double FARTHEST_DEPTH = 1;

    private ImmediateRenderer() {
    }

    static void clearDepth() {
        RenderSystem.getDevice().createCommandEncoder()
                .clearDepthTexture(Minecraft.getInstance().getMainRenderTarget().getDepthTexture(), FARTHEST_DEPTH);
    }

    static void draw(MeshData mesh, @Nullable AbstractTexture texture) {
        RenderPipeline pipeline = texture == null ? RenderPipelines.GUI_OVERLAY : RenderPipelines.GUI_TEXTURED_OVERLAY;
        RenderTarget target = Minecraft.getInstance().getMainRenderTarget();
        MeshData.DrawState state = mesh.drawState();
        RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(state.mode());
        try (mesh) {
            GpuBuffer vertexBuffer = pipeline.getVertexFormat().uploadImmediateVertexBuffer(mesh.vertexBuffer());
            GpuBuffer indexBuffer = indices.getBuffer(state.indexCount());
            try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                    target.getColorTexture(), OptionalInt.empty(), target.getDepthTexture(), OptionalDouble.empty())) {
                pass.setPipeline(pipeline);
                pass.setVertexBuffer(0, vertexBuffer);
                pass.setIndexBuffer(indexBuffer, indices.type());
                if (texture != null) {
                    pass.bindSampler(TEXTURE_SAMPLER, texture.getTexture());
                }
                pass.drawIndexed(0, state.indexCount());
            }
        }
    }
}
