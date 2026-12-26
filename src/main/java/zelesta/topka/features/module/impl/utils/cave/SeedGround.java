package zelesta.topka.features.module.impl.utils.cave;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.PalettedContainer;
import net.minecraft.world.chunk.UpgradeData;
import net.minecraft.util.math.random.ChunkRandom;
import net.minecraft.world.gen.carver.ConfiguredCarver;
import net.minecraft.world.gen.carver.CaveCarver;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.biome.source.MultiNoiseBiomeSource;
import net.minecraft.world.gen.chunk.ChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.GenerationShapeConfig;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.StructureWeightSampler;
import net.minecraft.util.math.random.CheckedRandom;
import net.minecraft.world.gen.carver.RavineCarverConfig;
import net.minecraft.world.gen.carver.RavineCarver;
import net.minecraft.world.gen.carver.CarverContext;
import net.minecraft.world.gen.carver.CaveCarverConfig;
import net.minecraft.world.gen.chunk.AquiferSampler;
import net.minecraft.world.chunk.PaletteProvider;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.carver.CarvingMask;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.registry.BuiltinRegistries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.biome.source.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.Heightmap.Type;
import net.minecraft.world.gen.chunk.AquiferSampler.FluidLevel;
import net.minecraft.world.gen.chunk.AquiferSampler.FluidLevelSampler;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;

@Environment(EnvType.CLIENT)
public final class SeedGround {
    public static final int MIN_Y = -64;
    private static final int INT_VALUE = 5;
    private static final int INT_VALUE_2 = 4;
    private static final int INT_VALUE_3 = 8;
    private static WrapperLookup wrapperLookup;
    private static SeedGround seedGround;
    public final long seed;
    private final ChunkGeneratorSettings chunkGeneratorSettings;
    private final NoiseChunkGenerator noiseChunkGenerator;
    private final MultiNoiseBiomeSource multiNoiseBiomeSource;
    private final NoiseConfig noiseConfig;
    private final FluidLevelSampler fluidLevelSampler;
    private final BiomeAccess biomeAccess;
    private final HeightLimitView heightLimitView = HeightLimitView.create(-64, 128);
    private final HeightLimitView heightLimitView2 = HeightLimitView.create(-64, 384);
    private final ChunkSection[] chunkSections = new ChunkSection[8];
    private final Long2ObjectOpenHashMap<List<ConfiguredCarver<?>>> long2ObjectOpenHashMap = new Long2ObjectOpenHashMap();
    private final Map<Biome, List<ConfiguredCarver<?>>> map = new IdentityHashMap<>();

    public CaveLabels ground(int var1, int var2) {
        CaveLabels cavelabels = new CaveLabels(var1, var2, -64, false);
        SeedGround.Inner_st seedground$inner_st = new SeedGround.Inner_st(this, new ChunkPos(var1, var2));
        this.priv_lnj(cavelabels, seedground$inner_st);
        this.priv_nnj(cavelabels, seedground$inner_st);

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                int k = seedground$inner_st.estimateSurfaceHeight((var1 << 4) + (j << 2), (var2 << 4) + (i << 2)) - 5 - -64;
                byte b0 = (byte)Math.clamp((long)k, 0, 127);

                for (int l = 0; l < 16; l++) {
                    cavelabels.cover[(i << 2) + (l >> 2) << 4 | (j << 2) + (l & 3)] = b0;
                }
            }
        }

        return cavelabels;
    }

    public SeedGround(long var1) {
        WrapperLookup wrapperlookup = priv_pnj();
        this.seed = var1;
        ChunkGeneratorSettings chunkgeneratorsettings = (ChunkGeneratorSettings)wrapperlookup.getOrThrow(RegistryKeys.CHUNK_GENERATOR_SETTINGS).getOrThrow(ChunkGeneratorSettings.OVERWORLD).value();
        this.chunkGeneratorSettings = new ChunkGeneratorSettings(
            chunkgeneratorsettings.generationShapeConfig(),
            chunkgeneratorsettings.defaultBlock(),
            chunkgeneratorsettings.defaultFluid(),
            chunkgeneratorsettings.noiseRouter(),
            chunkgeneratorsettings.surfaceRule(),
            chunkgeneratorsettings.spawnTarget(),
            chunkgeneratorsettings.seaLevel(),
            chunkgeneratorsettings.mobGenerationDisabled(),
            chunkgeneratorsettings.aquifers(),
            false,
            chunkgeneratorsettings.usesLegacyRandom()
        );
        this.multiNoiseBiomeSource = MultiNoiseBiomeSource.create(wrapperlookup.getOrThrow(RegistryKeys.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST).getOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD));
        this.noiseChunkGenerator = new NoiseChunkGenerator(this.multiNoiseBiomeSource, RegistryEntry.of(this.chunkGeneratorSettings));
        this.noiseConfig = NoiseConfig.create(this.chunkGeneratorSettings, wrapperlookup.getOrThrow(RegistryKeys.NOISE_PARAMETERS), var1);
        this.biomeAccess = new BiomeAccess(
            (var1x, var2, var3x) -> this.multiNoiseBiomeSource.getBiome(var1x, var2, var3x, this.noiseConfig.getMultiNoiseSampler()), BiomeAccess.hashSeed(var1)
        );
        FluidLevel fluidlevel = new FluidLevel(-54, Blocks.LAVA.getDefaultState());
        FluidLevel fluidlevel1 = new FluidLevel(this.chunkGeneratorSettings.seaLevel(), this.chunkGeneratorSettings.defaultFluid());
        this.fluidLevelSampler = (var3x, var4x, var5x) -> var4x < Math.min(-54, this.chunkGeneratorSettings.seaLevel()) ? fluidlevel : fluidlevel1;
        PalettedContainer palettedcontainer = new PalettedContainer(Blocks.AIR.getDefaultState(), PaletteProvider.forBlockStates(Block.STATE_IDS));
        ChunkSection chunksection = new ChunkSection(palettedcontainer, null);
        Arrays.fill(this.chunkSections, chunksection);
    }

    public static synchronized SeedGround of(long var0) {
        if (seedGround == null || seedGround.seed != var0) {
            seedGround = new SeedGround(var0);
        }

        return seedGround;
    }

    public static synchronized void release() {
        seedGround = null;
    }

    private static GenerationShapeConfig priv_wnj(ChunkGeneratorSettings var0, HeightLimitView var1) {
        return var0.generationShapeConfig().trimHeight(var1);
    }

    private static void priv_mnj(CaveLabels var0, int var1, int var2, int var3, BlockState var4) {
        if (var4.isAir()) {
            CaveLabels.set(var0.air, var1, var2, var3);
        } else if (var4.isOf(Blocks.WATER)) {
            CaveLabels.set(var0.water, var1, var2, var3);
        } else if (var4.isOf(Blocks.LAVA)) {
            CaveLabels.set(var0.lava, var1, var2, var3);
        }
    }

    private List<ConfiguredCarver<?>> priv_ynj(ChunkPos var1) {
        long i = var1.toLong();
        List list;
        synchronized (this.long2ObjectOpenHashMap) {
            list = (List)this.long2ObjectOpenHashMap.get(i);
        }

        if (list != null) {
            return list;
        } else {
            Biome biome = (Biome)this.multiNoiseBiomeSource
                .getBiome(BiomeCoords.fromBlock(var1.getStartX()), 0, BiomeCoords.fromBlock(var1.getStartZ()), this.noiseConfig.getMultiNoiseSampler())
                .value();
            synchronized (this.long2ObjectOpenHashMap) {
                if (this.long2ObjectOpenHashMap.size() > 60000) {
                    this.long2ObjectOpenHashMap.clear();
                }

                list = this.map.computeIfAbsent(biome, var0 -> {
                    ArrayList arraylist = new ArrayList();

                    for (RegistryEntry registryentry : var0.getGenerationSettings().getCarversForStep()) {
                        arraylist.add(priv_aanj((ConfiguredCarver<?>)registryentry.value()));
                    }

                    return arraylist;
                });
                this.long2ObjectOpenHashMap.put(i, list);
                return list;
            }
        }
    }

    private static ConfiguredCarver<?> priv_aanj(ConfiguredCarver<?> var0) {
        if (var0.config() instanceof CaveCarverConfig cavecarverconfig) {
            return new ConfiguredCarver(new SeedGround.Inner_te(CaveCarverConfig.CAVE_CODEC), cavecarverconfig);
        } else {
            return var0.config() instanceof RavineCarverConfig ravinecarverconfig
                ? new ConfiguredCarver(new SeedGround.Inner_td(RavineCarverConfig.RAVINE_CODEC), ravinecarverconfig)
                : var0;
        }
    }

    private static boolean priv_bbnj(BlockState var0) {
        return var0.isOf(Blocks.STONE) || var0.isOf(Blocks.WATER);
    }

    private static synchronized WrapperLookup priv_pnj() {
        if (wrapperLookup == null) {
            wrapperLookup = BuiltinRegistries.createWrapperLookup();
        }

        return wrapperLookup;
    }

    private void priv_lnj(CaveLabels var1, SeedGround.Inner_st var2) {
        int i = var2.pos.getStartX();
        int j = var2.pos.getStartZ();
        var2.sampleStartDensity();

        for (int k = 0; k < 4; k++) {
            var2.sampleEndDensity(k);

            for (int l = 0; l < 4; l++) {
                for (int i1 = 15; i1 >= 0; i1--) {
                    var2.onSampledCellCorners(i1, l);

                    for (int j1 = 7; j1 >= 0; j1--) {
                        int k1 = i1 * 8 + j1;
                        var2.interpolateY(-64 + k1, (double)j1 / 8.0);

                        for (int l1 = 0; l1 < 4; l1++) {
                            int i2 = k * 4 + l1;
                            var2.interpolateX(i + i2, (double)l1 / 4.0);

                            for (int j2 = 0; j2 < 4; j2++) {
                                int k2 = l * 4 + j2;
                                var2.interpolateZ(j + k2, (double)j2 / 4.0);
                                BlockState blockstate = var2.block();
                                if (blockstate != null) {
                                    priv_mnj(var1, i2, k1, k2, blockstate);
                                }
                            }
                        }
                    }
                }
            }

            var2.swapBuffers();
        }

        var2.stopInterpolation();
    }

    private void priv_nnj(CaveLabels var1, SeedGround.Inner_st var2) {
        ChunkRandom chunkrandom = new ChunkRandom(new CheckedRandom(0L));
        SeedGround.Inner_si seedground$inner_si = new SeedGround.Inner_si(this, var2.pos, var1);
        CarverContext carvercontext = new CarverContext(
            this.noiseChunkGenerator, null, this.heightLimitView2, var2, this.noiseConfig, this.chunkGeneratorSettings.surfaceRule()
        );
        CarvingMask carvingmask = new CarvingMask(128, -64);
        AquiferSampler aquifersampler = var2.getAquiferSampler();

        for (int i = -8; i <= 8; i++) {
            for (int j = -8; j <= 8; j++) {
                ChunkPos chunkpos = new ChunkPos(var2.pos.x + i, var2.pos.z + j);
                List list = this.priv_ynj(chunkpos);

                for (int k = 0; k < list.size(); k++) {
                    chunkrandom.setCarverSeed(this.seed + (long)k, chunkpos.x, chunkpos.z);
                    ConfiguredCarver configuredcarver = (ConfiguredCarver)list.get(k);
                    if (configuredcarver.shouldCarve(chunkrandom)) {
                        configuredcarver.carve(
                            carvercontext, seedground$inner_si, var1x -> this.biomeAccess.getBiome((BlockPos)var1x), chunkrandom, aquifersampler, chunkpos, carvingmask
                        );
                    }
                }
            }
        }
    }

    public int surface(int var1, int var2) {
        return this.noiseChunkGenerator.getHeight(var1, var2, Type.OCEAN_FLOOR_WG, this.heightLimitView2, this.noiseConfig);
    }

    @Environment(EnvType.CLIENT)
    private final class Inner_si extends ProtoChunk {
        private final CaveLabels caveLabels;

        public Inner_si(SeedGround var1, ChunkPos var2, CaveLabels var3) {
            super(var2, UpgradeData.NO_UPGRADE_DATA, var1.chunkSections, null, null, var1.heightLimitView, null, null);
            this.caveLabels = var3;
        }

        public void markBlockForPostProcessing(BlockPos var1) {
        }

        public BlockState setBlockState(BlockPos var1, BlockState var2, int var3) {
            int i = var1.getX() & 15;
            int j = var1.getY() - -64;
            int k = var1.getZ() & 15;
            if (j >= 0 && j < 128) {
                CaveLabels.clear(this.caveLabels.air, i, j, k);
                CaveLabels.clear(this.caveLabels.water, i, j, k);
                CaveLabels.clear(this.caveLabels.lava, i, j, k);
                SeedGround.priv_mnj(this.caveLabels, i, j, k, var2);
            }

            return null;
        }

        public BlockState getBlockState(BlockPos var1) {
            int i = var1.getX() & 15;
            int j = var1.getY() - -64;
            int k = var1.getZ() & 15;
            if (j >= 0 && j < 128) {
                int l = CaveLabels.index(i, j, k);
                long i1 = 1L << j;
                if ((this.caveLabels.air[l] & i1) != 0L) {
                    return Blocks.AIR.getDefaultState();
                } else {
                    return (this.caveLabels.water[l] & i1) != 0L
                        ? Blocks.WATER.getDefaultState()
                        : ((this.caveLabels.lava[l] & i1) != 0L ? Blocks.LAVA : Blocks.STONE).getDefaultState();
                }
            } else {
                return Blocks.VOID_AIR.getDefaultState();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private final class Inner_st extends ChunkNoiseSampler {
        public final ChunkPos pos;

        public Inner_st(SeedGround var1, ChunkPos var2) {
            super(
                4,
                var1.noiseConfig,
                var2.getStartX(),
                var2.getStartZ(),
                SeedGround.priv_wnj(var1.chunkGeneratorSettings, var1.heightLimitView),
                StructureWeightSampler.field_61464,
                var1.chunkGeneratorSettings,
                var1.fluidLevelSampler,
                Blender.getNoBlending()
            );
            this.pos = var2;
        }

        public BlockState block() {
            return this.sampleBlockState();
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_td extends RavineCarver {
        public Inner_td(Codec<RavineCarverConfig> var1) {
            super(var1);
        }

        public boolean canAlwaysCarveBlock(RavineCarverConfig var1, BlockState var2) {
            return SeedGround.priv_bbnj(var2);
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_te extends CaveCarver {
        public Inner_te(Codec<CaveCarverConfig> var1) {
            super(var1);
        }

        public boolean canAlwaysCarveBlock(CaveCarverConfig var1, BlockState var2) {
            return SeedGround.priv_bbnj(var2);
        }
    }
}
