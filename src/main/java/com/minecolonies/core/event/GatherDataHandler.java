package com.minecolonies.core.event;

import com.minecolonies.api.util.constant.Constants;
import com.minecolonies.core.generation.DatagenLootTableManager;
import com.minecolonies.core.generation.ItemNbtCalculator;
import com.minecolonies.core.generation.defaults.*;
import com.minecolonies.core.generation.defaults.workers.*;
import com.minecolonies.core.util.SchemFixerUtil;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContextSource;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class GatherDataHandler
{
    /**
     * Client side data generators (assets). Runs with the "clientData" gradle task.
     *
     * @param event event sent when you run the "clientData" gradle task
     */
    public static void clientDataGeneratorSetup(final GatherDataEvent.Client event)
    {
        event.createProvider(DefaultSoundProvider::new);
        event.createProvider(DefaultItemModelProvider::new);
        event.addProvider(new DefaultEntityIconProvider(event.getGenerator()));
        event.createProvider(DefaultStoriesProvider::new);
        event.createProvider(QuestTranslationProvider::new);
    }

    /**
     * Server side data generators (data). This does not run during normal operations, only during building.
     *
     * @param event event sent when you run the "serverData" gradle task
     */
    public static void serverDataGeneratorSetup(final GatherDataEvent.Server event)
    {
        event.createDatapackRegistryObjects(new RegistrySetBuilder()
            .add(Registries.ENCHANTMENT, DefaultEnchantmentProvider::bootstrap)
            .add(Registries.DAMAGE_TYPE, DefaultDamageTypeProvider::bootstrap), Set.of(Constants.MOD_ID, "minecraft"));
        final ResourceManager serverResources = event.getResourceManager(PackType.SERVER_DATA);
        final CompletableFuture<HolderLookup.Provider> provider = event.getLookupProvider().thenApply(p -> {
            // Meadowmark 26.1: default item components are bound only when a server loads its registries; datagen
            // never does that, and the providers build ItemStacks, so bind them here once the registries are known
            // (the datagen lookup answers every tag with an empty placeholder, which item components may not hold, so the
            // built-in registries get their real tags from the server resources first)
            TagLoader.loadTagsForExistingRegistries(serverResources, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY))
                .forEach(Registry.PendingTags::apply);
            final HolderLookup.Provider withTags = new HolderLookup.Provider()
            {
                @Override
                public Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys()
                {
                    return p.listRegistryKeys();
                }

                @Override
                @SuppressWarnings("unchecked")
                public <T> Optional<? extends HolderLookup.RegistryLookup<T>> lookup(final ResourceKey<? extends Registry<? extends T>> key)
                {
                    final Optional<? extends HolderLookup.RegistryLookup<T>> builtIn = BuiltInRegistries.REGISTRY.getOptional((ResourceKey) key)
                        .map(r -> (HolderLookup.RegistryLookup<T>) r);
                    return builtIn.isPresent() ? builtIn : p.lookup(key);
                }
            };
            // datapack registry tags (banner patterns) stay empty placeholders, which the dev-only component check rejects
            final boolean inIde = SharedConstants.IS_RUNNING_IN_IDE;
            SharedConstants.IS_RUNNING_IN_IDE = false;
            try
            {
                BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(withTags).forEach(DataComponentInitializers.PendingComponents::apply);
            }
            finally
            {
                SharedConstants.IS_RUNNING_IN_IDE = inIde;
            }
            return new DatagenLootTableManager(p, serverResources);
        });
        final PackOutput output = event.getGenerator().getPackOutput();

        event.addProvider(new DefaultAdvancementsProvider(output, provider));
        final DefaultBlockTagsProvider blockTagsProvider = event.addProvider(new DefaultBlockTagsProvider(output, provider));
        event.addProvider(new DefaultItemTagsProvider(output, provider, blockTagsProvider.contentsGetter()));
        event.addProvider(new DefaultEntityTypeTagsProvider(output, provider));
        event.addProvider(new DefaultDamageTagsProvider(output, provider));
        event.addProvider(new DefaultResearchProvider(output, provider));
        event.addProvider(new DefaultRecipeProvider.Runner(output, provider));
        event.addProvider(new DefaultBiomeTagsProvider(output, provider));
        event.addProvider(new DefaultLootModifiersProvider(output, provider));
        event.addProvider(new DefaultDataMapsProvider(output, provider));
        event.addProvider(new DefaultRecruitmentItemsProvider(output));

        // workers
        event.addProvider(new DefaultAlchemistCraftingProvider(output, provider));
        event.addProvider(new DefaultBakerCraftingProvider(output, provider));
        event.addProvider(new DefaultBlacksmithCraftingProvider(output, provider));
        event.addProvider(new DefaultConcreteMixerCraftingProvider(output, provider));
        event.addProvider(new DefaultChefCraftingProvider(output, provider));
        event.addProvider(new DefaultCrusherCraftingProvider(output, provider));
        event.addProvider(new DefaultDyerCraftingProvider(output, provider));
        event.addProvider(new DefaultEnchanterCraftingProvider(output, provider));
        event.addProvider(new DefaultFarmerCraftingProvider(output, provider));
        event.addProvider(new LootTableProviders(output, provider));
        event.addProvider(new DefaultFletcherCraftingProvider(output, provider));
        event.addProvider(new DefaultGlassblowerCraftingProvider(output, provider));
        event.addProvider(new DefaultLumberjackCraftingProvider(output, provider));
        event.addProvider(new DefaultMechanicCraftingProvider(output, provider));
        event.addProvider(new DefaultNetherWorkerLootProvider(output, provider));
        event.addProvider(new DefaultPlanterCraftingProvider(output, provider));
        event.addProvider(new DefaultSawmillCraftingProvider(output, provider));
        event.addProvider(new DefaultSifterCraftingProvider(output, provider));
        event.addProvider(new DefaultStonemasonCraftingProvider(output, provider));
        event.addProvider(new DefaultStoneSmelteryCraftingProvider(output, provider));

        event.addProvider(new ItemNbtCalculator(output, provider));

        SchemFixerUtil.fixSchematics(provider);
    }

    // todo: move this back to SimpleLootTableProvider?
    private static final class LootTableProviders extends LootTableProvider
    {
        public LootTableProviders(final PackOutput packOutput, CompletableFuture<HolderLookup.Provider> provider)
        {
            super(packOutput, Set.of(), List.of(
                new SubProviderEntry(DefaultFishermanLootProvider::new, LootContextParamSets.FISHING),
                new SubProviderEntry(DefaultRecipeLootProvider::new, LootContextParamSets.ALL_PARAMS),
                new SubProviderEntry(DefaultSupplyLootProvider::new, LootContextParamSets.CHEST),
                new SubProviderEntry(DefaultCropsLootProvider::new, LootContextParamSets.BLOCK),
                new SubProviderEntry(DefaultEntityLootProvider::new, LootContextParamSets.ENTITY),
                new SubProviderEntry(DefaultBlockLootTableProvider::new, LootContextParamSets.BLOCK),
                new SubProviderEntry(DefaultLuckyOreLootProvider::new, LootContextParamSets.BLOCK)
            ), provider);
        }

        @Override
        protected void validate(
          final WritableRegistry<LootTable> writableregistry,
          final ValidationContextSource validationcontext,
          final ProblemReporter.Collector problemreporter$collector)
        {
            // todo this might be a bit aggressive, someone should adjust this.
        }

        // NOTE: I'm reasonably sure this code will not be required due to usage of the DatagenLootTableManager, but keeping for now just in case
//        @Override
//        protected void validate(WritableRegistry<LootTable> writableregistry, ValidationContext validationcontext, ProblemReporter.Collector collector)
//        {
//            {
//                final ValidationContext newTracker =
//                  new ValidationContext(validationcontext.reporter, validationcontext.params, new LootDataResolver()
//                  {
//                      public <T> T getElement(final LootDataId<T> id)
//                      {
//                          if (id.location().equals(BuiltInLootTables.FISHING_FISH) ||
//                                id.location().equals(BuiltInLootTables.FISHING_JUNK) ||
//                                id.location().equals(BuiltInLootTables.FISHING_TREASURE))
//                          {
//                              return id.type() == LootDataType.TABLE ? (T) map.getOrDefault(id.location(), LootTable.EMPTY) : null;
//                          }
//                          return validationcontext.resolver.getElement(id);
//                      }
//                  }, validationcontext.visitedElements);
//
//                super.validate(map, newTracker);
//            }
//        }
    }
}
