package com.beiwu.arcaneterminus.client.model;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class LimitFrameConnectedModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Long> CONNECTIONS = new ModelProperty<>();
    private static final Material TILES = new Material(InventoryMenu.BLOCK_ATLAS,
            ArcaneTerminus.identifier("block/limit_frame_connected"));
    private static final Direction[] FACES = Direction.values();
    private static final int SHEET_SIZE = 256;
    private static final int CELL_SIZE = 32;
    private static final int TILE_SIZE = 16;
    private static final int TILE_PADDING = (CELL_SIZE - TILE_SIZE) / 2;
    private static final int UV_OFFSET = DefaultVertexFormat.BLOCK.getOffset(VertexFormatElement.UV0) / Integer.BYTES;

    // Clockwise UV directions are top, right, bottom, left, followed by the four corners.
    private static final Direction[][] FACE_EDGES = {
            {Direction.SOUTH, Direction.EAST, Direction.NORTH, Direction.WEST}, // Down
            {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}, // Up
            {Direction.UP, Direction.WEST, Direction.DOWN, Direction.EAST}, // North
            {Direction.UP, Direction.EAST, Direction.DOWN, Direction.WEST}, // South
            {Direction.UP, Direction.SOUTH, Direction.DOWN, Direction.NORTH}, // West
            {Direction.UP, Direction.NORTH, Direction.DOWN, Direction.SOUTH} // East
    };

    private final Map<Direction, Map<Integer, List<BakedQuad>>> connectedQuads = new EnumMap<>(Direction.class);

    public static void install(ModelEvent.ModifyBakingResult event) {
        install(event, ATBlocks.LIMIT_FRAME.get().defaultBlockState(), TILES);
        install(event, ATBlocks.PRIMORDIAL_STONE.get().defaultBlockState(), new Material(
                InventoryMenu.BLOCK_ATLAS, ArcaneTerminus.identifier("block/primordial_stone_connected")));
    }

    private static void install(ModelEvent.ModifyBakingResult event, BlockState frame, Material material) {
        TextureAtlasSprite tiles = event.getTextureGetter().apply(material);
        if (!tiles.contents().name().equals(MissingTextureAtlasSprite.getLocation())
                && tiles.contents().width() == SHEET_SIZE && tiles.contents().height() == SHEET_SIZE) {
            event.getModels().computeIfPresent(BlockModelShaper.stateToModelLocation(frame),
                    (location, original) -> new LimitFrameConnectedModel(original, frame, tiles));
        }
    }

    private LimitFrameConnectedModel(BakedModel original, BlockState frame, TextureAtlasSprite tiles) {
        super(original);
        RandomSource random = RandomSource.create(0L);
        for (Direction face : FACES) {
            Map<Integer, List<BakedQuad>> variants = new HashMap<>();
            List<BakedQuad> quads = original.getQuads(frame, face, random, ModelData.EMPTY, null);
            int tile = 0;
            // The sheet stores valid masks in ascending order, left to right, then top to bottom.
            for (int mask = 0; mask < 256; mask++) {
                int edges = mask & 15;
                int possibleCorners = edges & ((edges >> 1) | (edges << 3));
                if (((mask >> 4) & ~possibleCorners) != 0) {
                    continue;
                }
                if (mask != 0) {
                    variants.put(mask, retexture(quads, tiles, tile));
                }
                tile++;
            }
            connectedQuads.put(face, variants);
        }
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        int neighbors = 0;
        BlockPos.MutableBlockPos neighbor = new BlockPos.MutableBlockPos();
        for (Direction direction : FACES) {
            if (level.getBlockState(neighbor.setWithOffset(pos, direction)).is(state.getBlock())) {
                neighbors |= 1 << direction.ordinal();
            }
        }
        ModelData base = super.getModelData(level, pos, state, data);
        if (neighbors == 0) {
            return base;
        }

        long packed = 0;
        for (Direction face : FACES) {
            Direction[] edges = FACE_EDGES[face.ordinal()];
            int mask = 0;
            for (int i = 0; i < edges.length; i++) {
                if ((neighbors & (1 << edges[i].ordinal())) != 0) {
                    mask |= 1 << i;
                }
            }
            for (int i = 0; i < edges.length; i++) {
                int next = (i + 1) % edges.length;
                int adjacentEdges = (1 << i) | (1 << next);
                if ((mask & adjacentEdges) == adjacentEdges && level.getBlockState(
                        neighbor.setWithOffset(pos, edges[i]).move(edges[next])).is(state.getBlock())) {
                    mask |= 1 << (i + 4);
                }
            }
            packed |= (long) mask << (8 * face.ordinal());
        }
        return base.derive().with(CONNECTIONS, packed).build();
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction face, RandomSource random,
                                   ModelData data, RenderType renderType) {
        Long packed = data.get(CONNECTIONS);
        if (face != null && packed != null) {
            int mask = (int) (packed >> (8 * face.ordinal())) & 255;
            List<BakedQuad> quads = connectedQuads.get(face).get(mask);
            if (quads != null) {
                return quads;
            }
        }
        return super.getQuads(state, face, random, data, renderType);
    }

    private static List<BakedQuad> retexture(List<BakedQuad> quads, TextureAtlasSprite tiles, int tile) {
        int columns = SHEET_SIZE / CELL_SIZE;
        int tileX = (tile % columns) * CELL_SIZE + TILE_PADDING;
        int tileY = (tile / columns) * CELL_SIZE + TILE_PADDING;
        int stride = DefaultVertexFormat.BLOCK.getVertexSize() / Integer.BYTES;
        List<BakedQuad> result = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            int[] vertices = quad.getVertices().clone();
            TextureAtlasSprite source = quad.getSprite();
            for (int offset = UV_OFFSET; offset < vertices.length; offset += stride) {
                float u = source.getUOffset(Float.intBitsToFloat(vertices[offset]));
                float v = source.getVOffset(Float.intBitsToFloat(vertices[offset + 1]));
                vertices[offset] = Float.floatToRawIntBits(tiles.getU((tileX + u * TILE_SIZE) / SHEET_SIZE));
                vertices[offset + 1] = Float.floatToRawIntBits(tiles.getV((tileY + v * TILE_SIZE) / SHEET_SIZE));
            }
            result.add(new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), tiles,
                    quad.isShade(), quad.hasAmbientOcclusion()));
        }
        return List.copyOf(result);
    }
}
