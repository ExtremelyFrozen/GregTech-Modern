package com.modularmc.gtpm.client.gui;

import com.modularmc.gtpm.api.gui.element.GTSceneElement;
import com.modularmc.gtpm.api.gui.fancy.DirectionalFaceClickTracker;
import com.modularmc.gtpm.api.multiblock.MultiblockPreviewLevel;
import com.modularmc.gtpm.client.renderer.preview.PreviewRenderer;

import com.lowdragmc.lowdraglib2.client.scene.ISceneBlockRenderHook;
import com.lowdragmc.lowdraglib2.client.scene.WorldSceneRenderer;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.gui.ui.rendering.GUIContext;
import com.lowdragmc.lowdraglib2.utils.data.BlockPosFace;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import it.unimi.dsi.fastutil.longs.LongList;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/** Preview-only scene: LDLib camera controls with packed positions and cached geometry. */
@OnlyIn(Dist.CLIENT)
@NullMarked
public final class PreviewScene extends GTSceneElement {

    private final DirectionalFaceClickTracker clickTracker = new DirectionalFaceClickTracker();

    public PreviewScene(int x, int y, int width, int height) {
        super(x, y, width, height);
        setTickWorld(false);
        addEventListener(UIEvents.MOUSE_LEAVE, event -> {
            clickTracker.cancel();
            lastHoverPosFace = null;
        });
        addEventListener(UIEvents.DRAG_END, event -> {
            dragging = false;
            if (event.relatedTarget != this) clickTracker.cancel();
        });
    }

    public void setLevel(MultiblockPreviewLevel world) {
        releaseRendererResource();
        level = dummyWorld = world;
        renderer = new PreviewRenderer(world, this::renderBlockOverLay);
        renderer.useOrtho(useOrtho);
        renderer.setClipBlock(clipBlock);
        renderer.setClipFluid(clipFluid);
        lastClickPosFace = lastHoverPosFace = lastSelectedPosFace = null;
        lastHoverItem = null;
    }

    /** The supplied positions remain unchanged while the renderer compiles them across frames. */
    public void setBlocks(LongList positions, @Nullable ISceneBlockRenderHook hook, boolean resetCamera) {
        ((MultiblockPreviewLevel) level).setRenderBlocks(positions);
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (int i = 0; i < positions.size(); i++) {
            long pos = positions.getLong(i);
            minX = Math.min(minX, BlockPos.getX(pos));
            minY = Math.min(minY, BlockPos.getY(pos));
            minZ = Math.min(minZ, BlockPos.getZ(pos));
            maxX = Math.max(maxX, BlockPos.getX(pos));
            maxY = Math.max(maxY, BlockPos.getY(pos));
            maxZ = Math.max(maxZ, BlockPos.getZ(pos));
        }
        var bounds = positions.isEmpty() ? new AABB(0, 0, 0, 0, 0, 0) :
                new AABB(minX, minY, minZ, maxX + 1, maxY + 1, maxZ + 1);
        ((PreviewRenderer) renderer).setBlocks(positions, bounds, hook);
        clickTracker.cancel();
        lastHoverPosFace = null;
        if (resetCamera) {
            center = bounds.getCenter().toVector3f();
            zoom = (float) (3.5 * Math.sqrt(Math.max(1, Math.max(bounds.getXsize(),
                    Math.max(bounds.getYsize(), bounds.getZsize())))));
            renderer.setCameraOrtho(range * zoom, range * zoom, range * zoom);
            renderer.setCameraLookAt(center, camZoom(), Math.toRadians(rotationYaw), Math.toRadians(rotationPitch));
        }
    }

    @Override
    public void renderBlockOverLay(WorldSceneRenderer renderer) {
        if (afterWorldRender != null) afterWorldRender.accept(this);
    }

    @Override
    public void drawBackgroundAdditional(GUIContext context) {
        super.drawBackgroundAdditional(context);
        // LDLib finishes the trace after drawing the world and its overlays.
        lastHoverPosFace = isHover() && !dragging && renderer != null ? faceOf(renderer.getLastTraceResult()) : null;
    }

    @Override
    protected void onMouseDown(UIEvent event) {
        if (event.target != this || !intractable) return;
        clickTracker.press(event.button, pickFace(event));
        super.onMouseDown(event);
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
        lastClickPosFace = null;
        var ui = getModularUI();
        if (ui == null || event.target != this || !intractable) return;
        var click = clickTracker.release(event.button, pickFace(event), ui.getLastMouseDownElement() == this);
        if (click != null && onSelected != null) {
            lastSelectedPosFace = click.face();
            onSelected.accept(click.face().pos(), click.face().facing());
        }
        event.hasHandler = true;
    }

    private @Nullable BlockPosFace pickFace(UIEvent event) {
        if (!(renderer instanceof PreviewRenderer preview) || getContentWidth() <= 0 || getPaddingHeight() <= 0) {
            return null;
        }
        var mouse = getLocalMouse(event.x, event.y);
        return faceOf(preview.pick((mouse.x - getContentX()) / getContentWidth(),
                (mouse.y - getContentY()) / getPaddingHeight()));
    }

    private static @Nullable BlockPosFace faceOf(@Nullable BlockHitResult hit) {
        return hit != null && hit.getType() == HitResult.Type.BLOCK ?
                new BlockPosFace(hit.getBlockPos(), hit.getDirection()) : null;
    }
}
