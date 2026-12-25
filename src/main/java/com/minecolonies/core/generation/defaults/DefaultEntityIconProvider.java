package com.minecolonies.core.generation.defaults;

import com.minecolonies.api.util.Log;
import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.util.Util;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.resource.ResourcePackLoader;
import net.neoforged.neoforgespi.language.IModFileInfo;
import org.jetbrains.annotations.NotNull;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static com.minecolonies.api.util.constant.Constants.MOD_ID;

/**
 * Datagen for entity_icon
 */
public class DefaultEntityIconProvider implements DataProvider
{
    // Meadowmark 26.1: these constants were dropped from PlayerFaceRenderer; the head sits at 8,8 (8x8) in a skin.
    private static final int SKIN_HEAD_U      = 8;
    private static final int SKIN_HEAD_V      = 8;
    private static final int SKIN_HEAD_WIDTH  = 8;
    private static final int SKIN_HEAD_HEIGHT = 8;

    private final DataGenerator generator;

    public DefaultEntityIconProvider(@NotNull final DataGenerator generator)
    {
        this.generator = generator;
    }

    @NotNull
    @Override
    public String getName()
    {
        return "Default Citizen Icons";
    }

    private static boolean IsEntitySkin(@NotNull final Identifier id)
    {
        return id.getPath().endsWith(".png") &&
                (id.getPath().startsWith("textures/entity/citizen/") || id.getPath().startsWith("textures/entity/raiders/"));
    }

    @NotNull
    @Override
    public CompletableFuture<?> run(@NotNull final CachedOutput cache)
    {
        final PackOutput.PathProvider outputProvider = generator.getPackOutput().createPathProvider(PackOutput.Target.RESOURCE_PACK, "textures/entity_icon");

        final IModFileInfo modFileInfo = ModList.get().getModFileById(MOD_ID);
        try (final PackResources pack = ResourcePackLoader.createPackForMod(modFileInfo).openPrimary(new PackLocationInfo("mod/" + MOD_ID, Component.empty(), PackSource.BUILT_IN, Optional.empty())))
        {
            final List<CompletableFuture<?>> icons = new ArrayList<>();

            pack.listResources(PackType.CLIENT_RESOURCES, MOD_ID, "textures/entity", (id, stream) ->
            {
                if (IsEntitySkin(id))
                {
                    final Identifier iconId = new Identifier(id.getNamespace(),
                            id.getPath().replace("textures/entity/", "").replace(".png", ""));
                    icons.add(generateIcon(outputProvider, iconId, stream, cache));
                }
            });

            return CompletableFuture.allOf(icons.toArray(CompletableFuture[]::new));
        }
    }

    private CompletableFuture<?> generateIcon(@NotNull final PackOutput.PathProvider outputProvider,
                                              @NotNull final Identifier id,
                                              @NotNull final IoSupplier<InputStream> inputSupplier,
                                              @NotNull final CachedOutput cache)
    {
        return CompletableFuture.runAsync(() ->
        {
            try
            {
                try (final NativeImage skin = NativeImage.read(inputSupplier.get()))
                {
                    try (final NativeImage icon = createIconForSkin(skin))
                    {
                        saveIcon(outputProvider, id, icon, cache);
                    }
                }
            }
            catch (final IOException e)
            {
                Log.getLogger().error("Failed to save file to {}", id, e);
            }

        }, Util.backgroundExecutor());
    }

    private static NativeImage createIconForSkin(@NotNull final NativeImage skin)
    {
        final NativeImage icon = new NativeImage(16, 16, false);

        skin.resizeSubRectTo(SKIN_HEAD_U, SKIN_HEAD_V, SKIN_HEAD_WIDTH, SKIN_HEAD_HEIGHT, icon);

        for (int i = 0; i < 16; ++i)
        {
            blendPixel(icon, 0, i, 0x80000000);
            blendPixel(icon, 15, i, 0x80000000);

            if (i > 0 && i < 15)
            {
                blendPixel(icon, i, 0, 0x80000000);
                blendPixel(icon, i, 15, 0x80000000);
            }
        }

        return icon;
    }

    /**
     * The 1.21.1 NativeImage.blendPixel (removed in 26.1), on ARGB colours.
     */
    private static void blendPixel(@NotNull final NativeImage image, final int x, final int y, final int argb)
    {
        final int dst = image.getPixel(x, y);
        final float srcA = (argb >>> 24 & 0xFF) / 255.0F;
        final float srcR = (argb >> 16 & 0xFF) / 255.0F;
        final float srcG = (argb >> 8 & 0xFF) / 255.0F;
        final float srcB = (argb & 0xFF) / 255.0F;
        final float dstA = (dst >>> 24 & 0xFF) / 255.0F;
        final float dstR = (dst >> 16 & 0xFF) / 255.0F;
        final float dstG = (dst >> 8 & 0xFF) / 255.0F;
        final float dstB = (dst & 0xFF) / 255.0F;
        final float inv = 1.0F - srcA;
        final int a = (int) (Math.min(1.0F, srcA * srcA + dstA * inv) * 255.0F);
        final int r = (int) (Math.min(1.0F, srcR * srcA + dstR * inv) * 255.0F);
        final int g = (int) (Math.min(1.0F, srcG * srcA + dstG * inv) * 255.0F);
        final int b = (int) (Math.min(1.0F, srcB * srcA + dstB * inv) * 255.0F);
        image.setPixel(x, y, a << 24 | r << 16 | g << 8 | b);
    }

    private static void saveIcon(@NotNull final PackOutput.PathProvider outputProvider,
                                 @NotNull final Identifier id,
                                 @NotNull final NativeImage icon,
                                 @NotNull final CachedOutput cache) throws IOException
    {
        // Meadowmark 26.1: NativeImage.asByteArray is gone; copy the pixels (ARGB) into an image directly
        final BufferedImage image = new BufferedImage(icon.getWidth(), icon.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < icon.getHeight(); ++y)
        {
            for (int x = 0; x < icon.getWidth(); ++x)
            {
                image.setRGB(x, y, icon.getPixel(x, y));
            }
        }

        // convert to 24-bit, to reduce file size a bit
        final BufferedImage optimized = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
        optimized.getGraphics().drawImage(image, 0, 0, null);

        final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        final HashingOutputStream hashStream = new HashingOutputStream(Hashing.sha1(), outputStream);
        ImageIO.write(optimized, "PNG", hashStream);

        cache.writeIfNeeded(outputProvider.file(id, "png"), outputStream.toByteArray(), hashStream.hash());
    }
}
