package com.github.tionard.ultimateglass.client.render;

import org.joml.Vector3f;
import org.joml.Vector3fc;

import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import com.github.tionard.ultimateglass.pane.PaneGeometry;
import com.github.tionard.ultimateglass.pane.UltimatePane;

/** Crops the standard fluid mesh to the interior side of every pane face in an edge-pane state. */
public final class EdgePaneFluidClipping {
    private static final float PANE_THICKNESS = 2.0F / 16.0F;
    private static final float INNER_FACE_OFFSET = 0.001F;

    private EdgePaneFluidClipping() {
    }

    public static FluidRenderer.Output wrap(
            FluidRenderer.Output output,
            BlockState state
    ) {
        // The renderer supplies the section offset separately from the block-local vertices.
        ClipBounds bounds = localBounds(state);
        return (layer, x, y, z, quad, color, light, overlay) ->
                output.put(layer, x, y, z, bounds.clip(quad), color, light, overlay);
    }

    public static ClipBounds localBounds(BlockState state) {
        return ClipBounds.forState(state);
    }

    public record ClipBounds(
            float minX,
            float maxX,
            float minY,
            float maxY,
            float minZ,
            float maxZ
    ) {
        private static ClipBounds forState(BlockState state) {
            float minX = 0, minY = 0, minZ = 0;
            float maxX = 1, maxY = 1, maxZ = 1;

            PaneGeometry geometry = ((UltimatePane) state.getBlock()).geometry(state);

            if (geometry.hasEdgePlane(Direction.WEST)) {
                minX += PANE_THICKNESS + INNER_FACE_OFFSET;
            }
            if (geometry.hasEdgePlane(Direction.EAST)) {
                maxX -= PANE_THICKNESS + INNER_FACE_OFFSET;
            }
            if (geometry.hasEdgePlane(Direction.DOWN)) {
                minY += PANE_THICKNESS + INNER_FACE_OFFSET;
            }
            if (geometry.hasEdgePlane(Direction.UP)) {
                maxY -= PANE_THICKNESS + INNER_FACE_OFFSET;
            }
            if (geometry.hasEdgePlane(Direction.NORTH)) {
                minZ += PANE_THICKNESS + INNER_FACE_OFFSET;
            }
            if (geometry.hasEdgePlane(Direction.SOUTH)) {
                maxZ -= PANE_THICKNESS + INNER_FACE_OFFSET;
            }

            return new ClipBounds(minX, maxX, minY, maxY, minZ, maxZ);
        }

        public float clampX(float value) {
            return Math.clamp(value, minX, maxX);
        }

        public float clampY(float value) {
            return Math.clamp(value, minY, maxY);
        }

        public float clampZ(float value) {
            return Math.clamp(value, minZ, maxZ);
        }

        private BakedQuad clip(BakedQuad quad) {
            return new BakedQuad(
                    clip(quad.position0()), clip(quad.position1()),
                    clip(quad.position2()), clip(quad.position3()),
                    quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
                    quad.direction(), quad.materialInfo()
            );
        }

        private Vector3fc clip(Vector3fc position) {
            return new Vector3f(clampX(position.x()), clampY(position.y()), clampZ(position.z()));
        }
    }
}
