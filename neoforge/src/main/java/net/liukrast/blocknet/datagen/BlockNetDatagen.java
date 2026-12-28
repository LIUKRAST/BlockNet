package net.liukrast.blocknet.datagen;

import net.liukrast.blocknet.BlockNetConstants;
import net.liukrast.blocknet.registry.BlockNetItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

public final class BlockNetDatagen {
    private BlockNetDatagen() {}

    public static void gatherData(GatherDataEvent event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        var helper = event.getExistingFileHelper();
        generator.addProvider(event.includeClient(), new ItemModels(output, helper));
        generator.addProvider(event.includeClient(), new English(output));
        generator.addProvider(event.includeServer(), new ItemTags(output, event.getLookupProvider(), helper));
        generator.addProvider(event.includeServer(), new Recipes(output, event.getLookupProvider()));
    }

    private static class ItemModels extends ItemModelProvider {
        ItemModels(PackOutput output, ExistingFileHelper helper) {
            super(output, BlockNetConstants.MOD_ID, helper);
        }

        @Override
        protected void registerModels() {
            handheldItem(BlockNetItems.WRENCH.get());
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
        ItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper helper) {
            super(output, lookup, CompletableFuture.completedFuture(TagsProvider.TagLookup.empty()), BlockNetConstants.MOD_ID, helper);
        }

        @Override
        protected void addTags(HolderLookup.Provider provider) {
            tag(Tags.Items.TOOLS_WRENCH).add(BlockNetItems.WRENCH.get());
        }
    }

    private static class Recipes extends RecipeProvider {
        Recipes(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, lookup);
        }

        @Override
        protected void buildRecipes(RecipeOutput output) {
            ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, BlockNetItems.WRENCH.get())
                    .define('I', Tags.Items.INGOTS_IRON)
                    .define('S', Tags.Items.RODS_WOODEN)
                    .pattern("I I")
                    .pattern(" I ")
                    .pattern(" S ")
                    .unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON))
                    .save(output);
        }
    }
}
