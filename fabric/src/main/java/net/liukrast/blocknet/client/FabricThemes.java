package net.liukrast.blocknet.client;

import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.liukrast.blocknet.BlockNetConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public final class FabricThemes implements IdentifiableResourceReloadListener {
    @Override
    public ResourceLocation getFabricId() {
        return BlockNetConstants.id("themes");
    }

    @Override
    public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager, ProfilerFiller prepareProfiler,
                                          ProfilerFiller applyProfiler, Executor prepareExecutor, Executor applyExecutor) {
        return BlockNetThemes.INSTANCE.reload(barrier, manager, prepareProfiler, applyProfiler, prepareExecutor, applyExecutor);
    }
}
