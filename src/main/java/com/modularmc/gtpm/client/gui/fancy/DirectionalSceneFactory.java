package com.modularmc.gtpm.client.gui.fancy;

import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTSceneElement;
import com.modularmc.gtpm.api.gui.fancy.DirectionalFaceClickTracker;
import com.modularmc.gtpm.api.machine.MetaMachine;
import com.modularmc.gtpm.api.machine.feature.DirectionalAutoOutputMachine;

import com.lowdragmc.lowdraglib2.client.scene.ISceneBlockRenderHook;
import com.lowdragmc.lowdraglib2.client.scene.WorldSceneRenderer;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.utils.data.BlockPosFace;
import com.lowdragmc.lowdraglib2.utils.virtuallevel.TrackedDummyWorld;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiPredicate;

/**
 * Client-only construction and interaction adapter for LDLib2 directional scenes.
 */
@OnlyIn(Dist.CLIENT)
public final class DirectionalSceneFactory {

    private static final int ITEM_AUTO_OUTPUT_COLOR = 0xffff6e0f;
    private static final int ITEM_OUTPUT_COLOR = 0x8fff6e0f;
    private static final int FLUID_AUTO_OUTPUT_COLOR = 0xff00b4ff;
    private static final int FLUID_OUTPUT_COLOR = 0x8f00b4ff;

    private DirectionalSceneFactory() {}

    /**
     * Attaches a directional machine scene with optional auto-output overlays to a common-side placeholder element.
     */
    public static void attachScene(UIElement sceneContainer, MetaMachine machine,
                                   @Nullable DirectionalAutoOutputMachine output, int width, int height,
                                   BiPredicate<Direction, Integer> faceClickHandler) {
        BlockPos machinePos = machine.getBlockPos();
        DirectionalScene scene = new DirectionalScene(machinePos, faceClickHandler);
        scene.createScene(machine.getLevel())
                .setRenderSelect(false)
                .setRenderedCore(List.of(machinePos), null);

        var renderer = scene.getRenderer();
        if (renderer == null) {
            throw new IllegalStateException("LDLib2 directional scene did not create a renderer.");
        }
        // Only the machine is selectable. Neighbours provide visual context and can obscure the depth sample.
        renderer.setOnLookingAt(null);
        List<BlockPos> adjacentPositions = getAdjacentPositions(machinePos);
        TrackedDummyWorld dummyWorld = scene.getDummyWorld();
        if (dummyWorld == null) {
            throw new IllegalStateException("LDLib2 directional scene did not create a tracked world.");
        }
        dummyWorld.setBlockFilter(pos -> pos.equals(machinePos) || adjacentPositions.contains(pos));
        renderer.addRenderedBlocks(adjacentPositions, new AdditiveRenderHook());
        if (output != null) {
            scene.setAfterWorldRender(ignored -> renderOutputs(scene, machinePos, output));
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            throw new IllegalStateException("LDLib2 directional scene requires the client player.");
        }
        var playerRotation = player.getRotationVector();
        scene.setCameraYawAndPitch(playerRotation.y - 90, playerRotation.x);
        sceneContainer.addChild(UITemplate.setBounds(scene, 0, 0, width, height));
    }

    private static List<BlockPos> getAdjacentPositions(BlockPos pos) {
        return List.of(pos.above(), pos.below(), pos.north(), pos.south(), pos.east(), pos.west());
    }

    private static void renderOutputs(GTSceneElement scene, BlockPos machinePos, DirectionalAutoOutputMachine output) {
        renderItemOutput(scene, machinePos, output);
        renderFluidOutput(scene, machinePos, output);
    }

    private static void renderItemOutput(GTSceneElement scene, BlockPos machinePos,
                                         DirectionalAutoOutputMachine output) {
        Direction outputDirection = output.getItemOutputDirection();
        if (outputDirection == null) {
            return;
        }
        int color = output.isAutoOutputItems() ? ITEM_AUTO_OUTPUT_COLOR : ITEM_OUTPUT_COLOR;
        scene.drawFacingBorder(new PoseStack(), new BlockPosFace(machinePos, outputDirection), color, 1);
    }

    private static void renderFluidOutput(GTSceneElement scene, BlockPos machinePos,
                                          DirectionalAutoOutputMachine output) {
        Direction outputDirection = output.getFluidOutputDirection();
        if (outputDirection == null) {
            return;
        }
        int color = output.isAutoOutputFluids() ? FLUID_AUTO_OUTPUT_COLOR : FLUID_OUTPUT_COLOR;
        scene.drawFacingBorder(new PoseStack(), new BlockPosFace(machinePos, outputDirection), color, 2);
    }

    private static final class AdditiveRenderHook implements ISceneBlockRenderHook {

        @Override
        public void apply(RenderType layer) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        }
    }

    private static final class DirectionalScene extends GTSceneElement {

        private final BlockPos machinePos;
        private final BiPredicate<Direction, Integer> faceClickHandler;
        private final DirectionalFaceClickTracker clickTracker = new DirectionalFaceClickTracker();

        private DirectionalScene(BlockPos machinePos, BiPredicate<Direction, Integer> faceClickHandler) {
            this.machinePos = machinePos;
            this.faceClickHandler = faceClickHandler;
            addEventListener(UIEvents.MOUSE_LEAVE, this::cancelFaceClickOnMouseLeave);
            addEventListener(UIEvents.DRAG_END, this::resetInteractionAfterExternalDrag);
        }

        @Override
        public void renderBlockOverLay(WorldSceneRenderer renderer) {
            // The last neighbouring block layer uses ONE + ONE. Restore alpha blending before drawing the
            // outlines and the rest of the machine UI, including any empty inventory slots.
            RenderSystem.defaultBlendFunc();
            var ui = getModularUI();
            var hit = isHover() && ui != null ? pickMachine(ui.getLastMouseX(), ui.getLastMouseY()) : null;
            lastHoverPosFace = faceOf(hit);
            lastHoverItem = null;
            if (hit != null && ui.player != null) {
                var state = renderer.world.getBlockState(machinePos);
                lastHoverItem = state.getBlock().getCloneItemStack(state, hit, renderer.world, machinePos, ui.player);
            }
            var highlighted = dragging ? lastClickPosFace : lastHoverPosFace;
            if (renderFacing && lastSelectedPosFace != null) {
                drawFacingBorder(new PoseStack(), lastSelectedPosFace, 0xff00ff00);
            }
            if (renderFacing && highlighted != null && !highlighted.equals(lastSelectedPosFace)) {
                drawFacingBorder(new PoseStack(), highlighted, 0xffffffff);
            }
            if (afterWorldRender != null) afterWorldRender.accept(this);
        }

        // LDLib updates its depth pick after the overlay pass. Trace the current pointer against the machine
        // shape directly, using the same perspective camera for hover, press and release.
        private @Nullable BlockHitResult pickMachine(float mouseX, float mouseY) {
            if (renderer == null || dummyWorld == null || getContentWidth() <= 0 || getPaddingHeight() <= 0) {
                return null;
            }
            float x = mouseX - getContentX();
            float y = mouseY - getContentY();
            float width = getContentWidth();
            float height = getPaddingHeight();
            if (x < 0 || x >= width || y < 0 || y >= height) return null;

            Vec3 eye = new Vec3(renderer.getEyePos());
            Vec3 forward = new Vec3(renderer.getLookAt()).subtract(eye).normalize();
            Vec3 right = forward.cross(new Vec3(renderer.getWorldUp())).normalize();
            Vec3 up = right.cross(forward);
            double scale = renderer.getViewHalfHeight(1) / height;
            Vec3 ray = forward.add(right.scale((2 * x - width) * scale)).add(up.scale((height - 2 * y) * scale));
            Vec3 end = eye.add(ray.scale(eye.distanceTo(Vec3.atCenterOf(machinePos)) + 1));
            var state = dummyWorld.getBlockState(machinePos);
            return dummyWorld.clipWithInteractionOverride(eye, end, machinePos, state.getShape(dummyWorld, machinePos),
                    state);
        }

        private @Nullable BlockPosFace faceOf(@Nullable BlockHitResult hit) {
            return hit == null ? null : new BlockPosFace(machinePos, hit.getDirection());
        }

        private @Nullable BlockPosFace pickFace(UIEvent event) {
            var mouse = getLocalMouse(event.x, event.y);
            return faceOf(pickMachine(mouse.x, mouse.y));
        }

        @Override
        protected void onMouseDown(UIEvent event) {
            if (event.target != this || !intractable) return;
            super.onMouseDown(event);
            lastClickPosFace = pickFace(event);
            clickTracker.press(event.button, lastClickPosFace);
            event.hasHandler = true;
        }

        @Override
        protected void onDragSourceUpdate(UIEvent event) {
            if (event.deltaX != 0 || event.deltaY != 0) clickTracker.cancel();
            super.onDragSourceUpdate(event);
            event.hasHandler = true;
        }

        @Override
        protected void onMouseUp(UIEvent event) {
            dragging = false;
            var modularUI = getModularUI();
            boolean samePressTarget = event.target == this && modularUI != null &&
                    modularUI.getLastMouseDownElement() == this;
            DirectionalFaceClickTracker.FaceClick click = clickTracker.release(event.button,
                    pickFace(event), samePressTarget);
            lastClickPosFace = null;
            if (click == null) return;

            lastSelectedPosFace = click.face();
            if (faceClickHandler.test(click.face().facing(), click.button())) {
                event.stopImmediatePropagation();
                event.hasHandler = true;
            }
        }

        private void cancelFaceClickOnMouseLeave(UIEvent event) {
            clickTracker.cancel();
            lastClickPosFace = null;
            lastHoverPosFace = null;
            lastHoverItem = null;
        }

        private void resetInteractionAfterExternalDrag(UIEvent event) {
            if (event.relatedTarget != this) {
                clickTracker.cancel();
                lastClickPosFace = null;
                dragging = false;
            }
        }
    }
}
