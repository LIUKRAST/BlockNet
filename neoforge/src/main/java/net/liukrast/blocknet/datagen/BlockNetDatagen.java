package net.liukrast.blocknet.datagen;

import net.liukrast.blocknet.BlockNetConstants;
import net.liukrast.blocknet.registry.BlockNetItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

public final class BlockNetDatagen {
    private BlockNetDatagen() {}

    public static void gatherData(GatherDataEvent.Client event) {
        event.createProvider(Models::new);
        event.createProvider(English::new);
        event.createProvider(ItemTags::new);
    }

    private static class Models extends ModelProvider {
        Models(PackOutput output) {
            super(output, BlockNetConstants.MOD_ID);
        }

        @Override
        protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
            itemModels.generateFlatItem(BlockNetItems.WRENCH.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        }
    }

    private static class English extends LanguageProvider {
        English(PackOutput output) {
            super(output, BlockNetConstants.MOD_ID, "en_us");
        }

        @Override
        protected void addTranslations() {
            add(BlockNetItems.WRENCH.get(), "Wrench");
            add("blocknet.overview", "Overview");
            add("blocknet.denied", "You can't change the settings of this block");
            add("blocknet.no_row", "No editor for %s");
            add("blocknet.previous", "Previous");
            add("blocknet.next", "Next");
            add("blocknet.custom_color", "Custom color");
        }
    }

    private static class ItemTags extends ItemTagsProvider {
        ItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, lookup, BlockNetConstants.MOD_ID);
        }

        @Override
        protected void addTags(HolderLookup.Provider provider) {
            tag(Tags.Items.TOOLS_WRENCH).add(BlockNetItems.WRENCH.get().builtInRegistryHolder().key());
        }
    }
}
