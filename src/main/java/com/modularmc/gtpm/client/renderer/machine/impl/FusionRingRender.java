package com.modularmc.gtpm.client.renderer.machine.impl;

import com.modularmc.gtpm.api.multiblock.util.RelativeDirection;
import com.modularmc.gtpm.client.bloom.*;
import com.modularmc.gtpm.client.renderer.GTRenderTypes;
import com.modularmc.gtpm.client.renderer.machine.DynamicRender;
import com.modularmc.gtpm.client.renderer.machine.DynamicRenderType;
import com.modularmc.gtpm.common.machine.multiblock.electric.FusionReactorMachine;

import com.modularmc.mmclutils.client.render.geometry.MeshPrimitives;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import lombok.RequiredArgsConstructor;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import static net.minecraft.util.FastColor.ARGB32.*;

public class FusionRingRender extends DynamicRender<FusionReactorMachine, FusionRingRender> {

    // spotless:off
    public static final MapCodec<FusionRingRender> CODEC = MapCodec.unit(FusionRingRender::new);
    public static final DynamicRenderType<FusionReactorMachine, FusionRingRender> TYPE = new DynamicRenderType<>(FusionRingRender.CODEC);
    // spotless:on

    public static final float FADEOUT = 60;

    private static final int RING_SEGMENTS = 20;
    private static final int TUBE_SIDES = 10;
    private static final float TUBE_RADIUS = 0.2f;
    private static final float RING_RADIUS = 6;
    private static final float[] RING_VERTICES = buildRingVertices();

    public FusionRingRender() {}

    @Override
    public DynamicRenderType<FusionReactorMachine, FusionRingRender> getType() {
        return TYPE;
    }

    @Override
    public boolean shouldRender(FusionReactorMachine machine, Vec3 cameraPos) {
        return (machine.getWorkLogic().isWorking() || machine.delta > 0) && super.shouldRender(machine, cameraPos);
    }

    @Override
    public void render(FusionReactorMachine machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        if (!machine.getWorkLogic().isWorking() && machine.delta <= 0) {
            return;
        }

        if (machine.getRegisteredBloomTicket().isValid() && !machine.isFormed()) {
            machine.getRegisteredBloomTicket().invalidate();
        }
        if (!machine.getRegisteredBloomTicket().isValid() && BloomShaderManager.isBloomActive()) {
            BloomRenderTicket ticket = BloomHandler.registerBloomRender(FusionBloomEffect.SETUP,
                    new FusionBloomEffect(machine), machine);

            machine.setRegisteredBloomTicket(ticket);
        }

        renderLightRing(machine, partialTick, poseStack, buffer.getBuffer(GTRenderTypes.lightRing()));
    }

    @OnlyIn(Dist.CLIENT)
    private void renderLightRing(FusionReactorMachine machine, float partialTicks,
                                 PoseStack stack, VertexConsumer buffer) {
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.depthFunc(GL11.GL_ALWAYS);

        float alpha = 1f;
        if (machine.getWorkLogic().isWorking()) {
            machine.lastColor = machine.getColor();
            machine.delta = FADEOUT;
        } else {
            alpha = machine.delta / FADEOUT;
            machine.lastColor = color(Mth.floor(alpha * 255), red(machine.lastColor), green(machine.lastColor),
                    blue(machine.lastColor));
            machine.delta -= Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        }

        Direction front = machine.getFrontFacing();
        Direction upwards = machine.getUpwardsFacing();
        boolean flipped = machine.isFlipped();
        Direction back = RelativeDirection.BACK.getRelative(front, upwards, flipped);
        Direction.Axis axis = RelativeDirection.UP.getRelative(front, upwards, flipped).getAxis();

        float lerpFactor = Math.abs((Math.abs(machine.getOffsetTimer() % 50) + partialTicks) - 25) / 25;
        float r = Mth.lerp(lerpFactor, red(machine.lastColor), 255) / 255f;
        float g = Mth.lerp(lerpFactor, green(machine.lastColor), 255) / 255f;
        float b = Mth.lerp(lerpFactor, blue(machine.lastColor), 255) / 255f;

        float centerX = back.getStepX() * 7 + 0.5f;
        float centerY = back.getStepY() * 7 + 0.5f;
        float centerZ = back.getStepZ() * 7 + 0.5f;
        Matrix4f pose = stack.last().pose();
        for (int i = 0; i < RING_VERTICES.length; i += 3) {
            float x = RING_VERTICES[i];
            float y = RING_VERTICES[i + 1];
            float z = RING_VERTICES[i + 2];
            switch (axis) {
                case X -> buffer.addVertex(pose, centerX + y, centerY + x, centerZ + z).setColor(r, g, b, alpha);
                case Y -> buffer.addVertex(pose, centerX + x, centerY + y, centerZ + z).setColor(r, g, b, alpha);
                case Z -> buffer.addVertex(pose, centerX + z, centerY + x, centerZ + y).setColor(r, g, b, alpha);
            }
        }

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
    }

    private static float[] buildRingVertices() {
        var ring = sampleCircle(1, RING_SEGMENTS);
        var tube = sampleCircle(TUBE_RADIUS, TUBE_SIDES);
        var vertices = new float[RING_SEGMENTS * (TUBE_SIDES + 1) * 6];
        int vertex = 0;
        for (int edge = 0; edge < ring.size(); edge += 4) {
            // Use each tube edge's endpoint and repeat the first one to close the strip.
            for (int side = 0; side <= TUBE_SIDES; side++) {
                int tubeEnd = side % TUBE_SIDES * 4 + 2;
                float radius = RING_RADIUS + tube.getFloat(tubeEnd);
                float height = tube.getFloat(tubeEnd + 1);
                for (int point = edge; point < edge + 4; point += 2) {
                    vertices[vertex++] = ring.getFloat(point + 1) * radius;
                    vertices[vertex++] = height;
                    vertices[vertex++] = ring.getFloat(point) * radius;
                }
            }
        }
        return vertices;
    }

    private static FloatArrayList sampleCircle(float radius, int segments) {
        var points = new FloatArrayList(segments * 4);
        MeshPrimitives.circle(Direction.Axis.Z, radius, segments, (x, y, z) -> {
            points.add(x);
            points.add(y);
        });
        return points;
    }

    @Override
    public boolean shouldRenderOffScreen(FusionReactorMachine machine) {
        return machine.getWorkLogic().isWorking() || machine.delta > 0;
    }

    @Override
    public AABB getRenderBoundingBox(FusionReactorMachine machine) {
        return new AABB(machine.getBlockPos()).inflate(getViewDistance() / 2.0D);
    }

    @RequiredArgsConstructor
    private final class FusionBloomEffect implements IBloomEffect {

        private final FusionReactorMachine machine;

        private static final IRenderSetup SETUP = new IRenderSetup() {

            @Override
            @OnlyIn(Dist.CLIENT)
            public BufferBuilder createBuffer() {
                return new BufferBuilder(
                        new ByteBufferBuilder(GTRenderTypes.lightRing().bufferSize()),
                        GTRenderTypes.lightRing().mode(), GTRenderTypes.lightRing().format());
            }

            @Override
            @OnlyIn(Dist.CLIENT)
            public void preDraw(BufferBuilder buffer) {
                RenderSystem.setShader(GameRenderer::getPositionColorShader);
            }

            @Override
            @OnlyIn(Dist.CLIENT)
            public void postDraw(BufferBuilder buffer) {
                BufferUploader.drawWithShader(buffer.buildOrThrow());
            }
        };

        @Override
        public void renderBloomEffect(PoseStack poseStack, BufferBuilder buffer, EffectRenderContext context) {
            BlockPos pos = machine.getBlockPos();

            poseStack.pushPose();
            poseStack.translate(pos.getX(), pos.getY(), pos.getZ());

            FusionRingRender.this.renderLightRing(machine, context.partialTicks(), poseStack, buffer);

            poseStack.popPose();
        }

        @Override
        public boolean shouldRenderBloomEffect(EffectRenderContext context) {
            return FusionRingRender.this.shouldRenderOffScreen(machine) &&
                    context.frustum().isVisible(FusionRingRender.this.getRenderBoundingBox(machine));
        }
    }
}
