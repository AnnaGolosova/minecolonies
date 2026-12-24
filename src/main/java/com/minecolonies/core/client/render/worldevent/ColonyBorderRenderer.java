package com.minecolonies.core.client.render.worldevent;

import com.ldtteam.structurize.items.ModItems;
import com.minecolonies.api.IMinecoloniesAPI;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.IColonyView;
import com.minecolonies.api.colony.claim.IChunkClaimData;
import com.minecolonies.core.MineColonies;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

/**
 * Renders the colony borders in the world while the build tool is held (hold Ctrl for the chunk tickets).
 *
 * <p>26.1 port: the 1.21.1 renderer baked the border lines into a VertexBuffer, which 26.1 removed. The lines are now
 * collected once per colony or player chunk change and copied into the vanilla lines buffer every frame,
 * camera-relative.
 */
public class ColonyBorderRenderer
{
    private static final int RENDER_DIST_THRESHOLD = 3;
    private static final int CHUNK_SIZE = 16;
    private static final int PLAYER_CHUNK_STEP = CHUNK_SIZE / 4;

    private static Lines       colonies           = null;
    private static Lines       chunktickets       = null;
    private static ChunkPos    lastPlayerChunkPos = null;
    private static IColonyView lastColony         = null;

    private ColonyBorderRenderer()
    {
    }

    static void render(final WorldEventContext ctx)
    {
        if (ctx.mainHandItem.getItem() != ModItems.buildTool.get() || !ctx.hasNearestColony())
        {
            return;
        }

        final ChunkPos playerChunkPos = ChunkPos.containing(ctx.clientPlayer.blockPosition());

        if (lastColony != ctx.nearestColony || !playerChunkPos.equals(lastPlayerChunkPos))
        {
            lastColony = ctx.nearestColony;
            lastPlayerChunkPos = playerChunkPos;

            final Map<ChunkPos, Integer> coloniesMap = new HashMap<>();
            final Map<ChunkPos, Integer> chunkticketsMap = new HashMap<>();
            final int nearestColonyId = ctx.nearestColony.getID();
            final int playerRenderDist = Math.max(ctx.clientRenderDist - RENDER_DIST_THRESHOLD, 2);
            final int range = Math.max(ctx.clientRenderDist, MineColonies.getConfig().getServer().maxColonySize.get());

            for (int chunkX = -range; chunkX <= range; chunkX++)
            {
                for (int chunkZ = -range; chunkZ <= range; chunkZ++)
                {
                    final LevelChunk chunk = ctx.clientLevel.getChunk(playerChunkPos.x() + chunkX, playerChunkPos.z() + chunkZ);
                    if (chunk.isEmpty())
                    {
                        continue;
                    }
                    final ChunkPos chunkPos = chunk.getPos();

                    final IChunkClaimData cap = IColonyManager.getInstance().getClaimData(ctx.nearestColony.getDimension(), chunkPos);
                    if (cap != null)
                    {
                        coloniesMap.put(chunkPos, cap.getOwningColony());
                    }

                    chunkticketsMap.put(chunkPos, ctx.nearestColony.getTicketedChunks().contains(chunkPos.pack()) ? nearestColonyId : 0);
                }
            }

            colonies = draw(ctx, coloniesMap, nearestColonyId, playerChunkPos, playerRenderDist);
            chunktickets = draw(ctx, chunkticketsMap, nearestColonyId, playerChunkPos, playerRenderDist);
        }

        final Lines lines = Minecraft.getInstance().hasControlDown() ? chunktickets : colonies;
        if (lines == null || lines.isEmpty())
        {
            return;
        }

        final Vec3 cam = ctx.cameraPosition;
        final float ox = (float) (lastPlayerChunkPos.getMinBlockX() - cam.x());
        final float oy = (float) -cam.y();
        final float oz = (float) (lastPlayerChunkPos.getMinBlockZ() - cam.z());
        final float width = ctx.mc.gameRenderer.getGameRenderState().windowRenderState.appropriateLineWidth;
        lines.emit(ctx.bufferSource.getBuffer(RenderTypes.lines()), ctx.poseStack.last(), ox, oy, oz, width);
        ctx.bufferSource.endBatch(RenderTypes.lines());
    }

    private static Lines draw(final WorldEventContext ctx,
        final Map<ChunkPos, Integer> mapToDraw,
        final int playerColonyId,
        final ChunkPos playerChunkPos,
        final int playerRenderDist)
    {
        final Map<Integer, Integer> colonyColours = new HashMap<>();
        final boolean useColonyColour = IMinecoloniesAPI.getInstance().getConfig().getClient().colonyteamborders.get();

        final Lines buf = new Lines();
        mapToDraw.forEach((chunkPos, colonyId) -> {
            if (colonyId == 0 || chunkPos.x() <= playerChunkPos.x() - playerRenderDist || chunkPos.x() >= playerChunkPos.x() + playerRenderDist
                || chunkPos.z() <= playerChunkPos.z() - playerRenderDist || chunkPos.z() >= playerChunkPos.z() + playerRenderDist)
            {
                return;
            }

            final boolean isPlayerChunkX = colonyId == playerColonyId && chunkPos.x() == playerChunkPos.x();
            final boolean isPlayerChunkZ = colonyId == playerColonyId && chunkPos.z() == playerChunkPos.z();
            final float minX = chunkPos.getMinBlockX() - playerChunkPos.getMinBlockX();
            final float maxX = chunkPos.getMaxBlockX() - playerChunkPos.getMinBlockX() + 1.0f;
            final float minZ = chunkPos.getMinBlockZ() - playerChunkPos.getMinBlockZ();
            final float maxZ = chunkPos.getMaxBlockZ() - playerChunkPos.getMinBlockZ() + 1.0f;
            final int minY = ctx.clientLevel.getMinY();
            final int maxY = ctx.clientLevel.getMaxY();
            final int testedColonyId = colonyId;

            if (useColonyColour)
            {
                buf.color = colonyColours.computeIfAbsent(colonyId, id ->
                {
                    final IColonyView colony = IMinecoloniesAPI.getInstance().getColonyManager().getColonyView(id, ctx.clientLevel.dimension());
                    final ChatFormatting team = colony != null ? colony.getTeamColonyColor()
                            : id == playerColonyId ? ChatFormatting.WHITE : ChatFormatting.RED;
                    return team.getColor() | 0xff000000;
                });
            }
            else if (colonyId == playerColonyId)
            {
                buf.color = 0xffffffff;
            }
            else
            {
                buf.color = 0xffff4646;
            }

            final boolean north = mapToDraw.getOrDefault(new ChunkPos(chunkPos.x(), chunkPos.z() - 1), -1) != testedColonyId;
            final boolean south = mapToDraw.getOrDefault(new ChunkPos(chunkPos.x(), chunkPos.z() + 1), -1) != testedColonyId;
            final boolean east = mapToDraw.getOrDefault(new ChunkPos(chunkPos.x() + 1, chunkPos.z()), -1) != testedColonyId;
            final boolean west = mapToDraw.getOrDefault(new ChunkPos(chunkPos.x() - 1, chunkPos.z()), -1) != testedColonyId;

            // vert lines
            if (north || west)
            {
                buf.add(minX, minY, minZ);
                buf.add(minX, maxY, minZ);
            }
            if (north || east)
            {
                buf.add(maxX, minY, minZ);
                buf.add(maxX, maxY, minZ);
            }
            if (south || west)
            {
                buf.add(minX, minY, maxZ);
                buf.add(minX, maxY, maxZ);
            }
            if (south || east)
            {
                buf.add(maxX, minY, maxZ);
                buf.add(maxX, maxY, maxZ);
            }

            // horizontal lines
            if (north)
            {
                if (isPlayerChunkX)
                {
                    for (int shift = PLAYER_CHUNK_STEP; shift < CHUNK_SIZE; shift += PLAYER_CHUNK_STEP)
                    {
                        buf.add(minX + shift, minY, minZ);
                        buf.add(minX + shift, maxY, minZ);
                    }
                    for (int y = minY + PLAYER_CHUNK_STEP; y < maxY; y += PLAYER_CHUNK_STEP)
                    {
                        buf.add(minX, y, minZ);
                        buf.add(maxX, y, minZ);
                    }
                }
                else
                {
                    for (int y = minY + CHUNK_SIZE; y < maxY; y += CHUNK_SIZE)
                    {
                        buf.add(minX, y, minZ);
                        buf.add(maxX, y, minZ);
                    }
                }
            }
            if (south)
            {
                if (isPlayerChunkX)
                {
                    for (int shift = PLAYER_CHUNK_STEP; shift < CHUNK_SIZE; shift += PLAYER_CHUNK_STEP)
                    {
                        buf.add(minX + shift, minY, maxZ);
                        buf.add(minX + shift, maxY, maxZ);
                    }
                    for (int y = minY + PLAYER_CHUNK_STEP; y < maxY; y += PLAYER_CHUNK_STEP)
                    {
                        buf.add(minX, y, maxZ);
                        buf.add(maxX, y, maxZ);
                    }
                }
                else
                {
                    for (int y = minY + CHUNK_SIZE; y < maxY; y += CHUNK_SIZE)
                    {
                        buf.add(minX, y, maxZ);
                        buf.add(maxX, y, maxZ);
                    }
                }
            }
            if (west)
            {
                if (isPlayerChunkZ)
                {
                    for (int shift = PLAYER_CHUNK_STEP; shift < CHUNK_SIZE; shift += PLAYER_CHUNK_STEP)
                    {
                        buf.add(minX, minY, minZ + shift);
                        buf.add(minX, maxY, minZ + shift);
                    }
                    for (int y = minY + PLAYER_CHUNK_STEP; y < maxY; y += PLAYER_CHUNK_STEP)
                    {
                        buf.add(minX, y, minZ);
                        buf.add(minX, y, maxZ);
                    }
                }
                else
                {
                    for (int y = minY + CHUNK_SIZE; y < maxY; y += CHUNK_SIZE)
                    {
                        buf.add(minX, y, minZ);
                        buf.add(minX, y, maxZ);
                    }
                }
            }
            if (east)
            {
                if (isPlayerChunkZ)
                {
                    for (int shift = PLAYER_CHUNK_STEP; shift < CHUNK_SIZE; shift += PLAYER_CHUNK_STEP)
                    {
                        buf.add(maxX, minY, minZ + shift);
                        buf.add(maxX, maxY, minZ + shift);
                    }
                    for (int y = minY + PLAYER_CHUNK_STEP; y < maxY; y += PLAYER_CHUNK_STEP)
                    {
                        buf.add(maxX, y, minZ);
                        buf.add(maxX, y, maxZ);
                    }
                }
                else
                {
                    for (int y = minY + CHUNK_SIZE; y < maxY; y += CHUNK_SIZE)
                    {
                        buf.add(maxX, y, minZ);
                        buf.add(maxX, y, maxZ);
                    }
                }
            }
        });
        return buf;
    }

    /**
     * Cleanup on logout.
     */
    public static void cleanup()
    {
        colonies = null;
        chunktickets = null;
        lastColony = null;
        lastPlayerChunkPos = null;
    }

    /**
     * Line segments (pairs of vertices) relative to the player chunk corner at y = 0.
     */
    private static final class Lines
    {
        private final FloatArrayList points = new FloatArrayList();
        private final IntArrayList colors = new IntArrayList();
        private int color = 0xffffffff;

        void add(final float x, final float y, final float z)
        {
            points.add(x);
            points.add(y);
            points.add(z);
            colors.add(color);
        }

        boolean isEmpty()
        {
            return colors.size() < 2;
        }

        void emit(final VertexConsumer consumer, final PoseStack.Pose pose, final float ox, final float oy, final float oz, final float width)
        {
            final float[] p = points.elements();
            final int[] c = colors.elements();
            for (int v = 0; v + 1 < colors.size(); v += 2)
            {
                final int a = v * 3;
                final int b = a + 3;
                float nx = p[b] - p[a];
                float ny = p[b + 1] - p[a + 1];
                float nz = p[b + 2] - p[a + 2];
                final float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                if (len > 0)
                {
                    nx /= len;
                    ny /= len;
                    nz /= len;
                }
                consumer.addVertex(pose, p[a] + ox, p[a + 1] + oy, p[a + 2] + oz).setColor(c[v]).setNormal(pose, nx, ny, nz).setLineWidth(width);
                consumer.addVertex(pose, p[b] + ox, p[b + 1] + oy, p[b + 2] + oz).setColor(c[v + 1]).setNormal(pose, nx, ny, nz).setLineWidth(width);
            }
        }
    }
}
