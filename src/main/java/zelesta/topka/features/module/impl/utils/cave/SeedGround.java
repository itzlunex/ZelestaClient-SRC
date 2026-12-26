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
    private final HeightLimitView heightLimitView2 = HeightLimitView.create(-64, 128);
    private final HeightLimitView heightLimitView3 = HeightLimitView.create(-64, 384);
    private final ChunkSection[] chunkSections = new ChunkSection[8];
    private final Long2ObjectOpenHashMap<List<ConfiguredCarver<?>>> long2ObjectOpenHashMap = new Long2ObjectOpenHashMap();
    private final Map<Biome, List<ConfiguredCarver<?>>> map = new IdentityHashMap<>();

    public CaveLabels ground(int cx, int cz) {
        CaveLabels caveLabels = new CaveLabels(cx, cz, -64, false);
        SeedGround.Inner_st inner = new SeedGround.Inner_st(this, new ChunkPos(cx, cz));
        this.generateTerrain(caveLabels, inner);
        this.applyCarvers(caveLabels, inner);

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                int k = inner.estimateSurfaceHeight((cx << 4) + (j << 2), (cz << 4) + (i << 2)) - 5 - -64;
                byte clamped = (byte)Math.clamp((long)k, 0, 127);

                for (int l = 0; l < 16; l++) {
                    caveLabels.cover[(i << 2) + (l >> 2) << 4 | (j << 2) + (l & 3)] = clamped;
                }
            }
        }

        return caveLabels;
    }

    public SeedGround(long seed) {
        WrapperLookup registries = registries();
        this.seed = seed;
        ChunkGeneratorSettings chunkGeneratorSettings = (ChunkGeneratorSettings)registries.getOrThrow(RegistryKeys.CHUNK_GENERATOR_SETTINGS).getOrThrow(ChunkGeneratorSettings.OVERWORLD).value();
        this.chunkGeneratorSettings = new ChunkGeneratorSettings(
            chunkGeneratorSettings.generationShapeConfig(),
            chunkGeneratorSettings.defaultBlock(),
            chunkGeneratorSettings.defaultFluid(),
            chunkGeneratorSettings.noiseRouter(),
            chunkGeneratorSettings.surfaceRule(),
            chunkGeneratorSettings.spawnTarget(),
            chunkGeneratorSettings.seaLevel(),
            chunkGeneratorSettings.mobGenerationDisabled(),
            chunkGeneratorSettings.aquifers(),
            false,
            chunkGeneratorSettings.usesLegacyRandom()
        );
        this.multiNoiseBiomeSource = MultiNoiseBiomeSource.create(registries.getOrThrow(RegistryKeys.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST).getOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD));
        this.noiseChunkGenerator = new NoiseChunkGenerator(this.multiNoiseBiomeSource, RegistryEntry.of(this.chunkGeneratorSettings));
        this.noiseConfig = NoiseConfig.create(this.chunkGeneratorSettings, registries.getOrThrow(RegistryKeys.NOISE_PARAMETERS), seed);
        this.biomeAccess = new BiomeAccess(
            (var1x, var2, var3x) -> this.multiNoiseBiomeSource.getBiome(var1x, var2, var3x, this.noiseConfig.getMultiNoiseSampler()), BiomeAccess.hashSeed(seed)
        );
        FluidLevel fluidLevel = new FluidLevel(-54, Blocks.LAVA.getDefaultState());
        FluidLevel fluidLevel2 = new FluidLevel(this.chunkGeneratorSettings.seaLevel(), this.chunkGeneratorSettings.defaultFluid());
        this.fluidLevelSampler = (var3x, var4x, var5x) -> var4x < Math.min(-54, this.chunkGeneratorSettings.seaLevel()) ? fluidLevel : fluidLevel2;
        PalettedContainer palettedContainer = new PalettedContainer(Blocks.AIR.getDefaultState(), PaletteProvider.forBlockStates(Block.STATE_IDS));
        ChunkSection chunkSection = new ChunkSection(palettedContainer, null);
        Arrays.fill(this.chunkSections, chunkSection);
    }

    public static synchronized SeedGround of(long seed) {
        if (seedGround == null || seedGround.seed != seed) {
            seedGround = new SeedGround(seed);
        }

        return seedGround;
    }

    public static synchronized void release() {
        seedGround = null;
    }

    private static GenerationShapeConfig generationShape(ChunkGeneratorSettings chunkGeneratorSettings, HeightLimitView heightLimitView) {
        return chunkGeneratorSettings.generationShapeConfig().trimHeight(heightLimitView);
    }

    private static void setBlock(CaveLabels caveLabels, int var1, int var2, int var3, BlockState block) {
        if (block.isAir()) {
            CaveLabels.set(caveLabels.air, var1, var2, var3);
        } else if (block.isOf(Blocks.WATER)) {
            CaveLabels.set(caveLabels.water, var1, var2, var3);
        } else if (block.isOf(Blocks.LAVA)) {
            CaveLabels.set(caveLabels.lava, var1, var2, var3);
        }
    }

    private List<ConfiguredCarver<?>> carversFor(ChunkPos chunkPos) {
        long i = chunkPos.toLong();
        List ifAbsent;
        synchronized (this.long2ObjectOpenHashMap) {
            ifAbsent = (List)this.long2ObjectOpenHashMap.get(i);
        }

        if (ifAbsent != null) {
            return ifAbsent;
        } else {
            Biome biome = (Biome)this.multiNoiseBiomeSource
                .getBiome(BiomeCoords.fromBlock(chunkPos.getStartX()), 0, BiomeCoords.fromBlock(chunkPos.getStartZ()), this.noiseConfig.getMultiNoiseSampler())
                .value();
            synchronized (this.long2ObjectOpenHashMap) {
                if (this.long2ObjectOpenHashMap.size() > 60000) {
                    this.long2ObjectOpenHashMap.clear();
                }

                ifAbsent = this.map.computeIfAbsent(biome, biome2 -> {
                    ArrayList list = new ArrayList();

                    for (RegistryEntry registryEntry : biome2.getGenerationSettings().getCarversForStep()) {
                        list.add(withoutDebug((ConfiguredCarver<?>)registryEntry.value()));
                    }

                    return list;
                });
                this.long2ObjectOpenHashMap.put(i, ifAbsent);
                return ifAbsent;
            }
        }
    }

    private static ConfiguredCarver<?> withoutDebug(ConfiguredCarver<?> configuredCarver) {
        if (configuredCarver.config() instanceof CaveCarverConfig caveCarverConfig) {
            return new ConfiguredCarver(new SeedGround.Inner_te(CaveCarverConfig.CAVE_CODEC), caveCarverConfig);
        } else {
            return configuredCarver.config() instanceof RavineCarverConfig ravineCarverConfig
                ? new ConfiguredCarver(new SeedGround.Inner_td(RavineCarverConfig.RAVINE_CODEC), ravineCarverConfig)
                : configuredCarver;
        }
    }

    private static boolean isStoneOrWater(BlockState state) {
        return state.isOf(Blocks.STONE) || state.isOf(Blocks.WATER);
    }

    private static synchronized WrapperLookup registries() {
        if (wrapperLookup == null) {
            wrapperLookup = BuiltinRegistries.createWrapperLookup();
        }

        return wrapperLookup;
    }

    private void generateTerrain(CaveLabels caveLabels, SeedGround.Inner_st inner) {
        int startX = inner.pos.getStartX();
        int startZ = inner.pos.getStartZ();
        inner.sampleStartDensity();

        for (int k = 0; k < 4; k++) {
            inner.sampleEndDensity(k);

            for (int l = 0; l < 4; l++) {
                for (int i1 = 15; i1 >= 0; i1--) {
                    inner.onSampledCellCorners(i1, l);

                    for (int j1 = 7; j1 >= 0; j1--) {
                        int k1 = i1 * 8 + j1;
                        inner.interpolateY(-64 + k1, (double)j1 / 8.0);

                        for (int l1 = 0; l1 < 4; l1++) {
                            int i2 = k * 4 + l1;
                            inner.interpolateX(startX + i2, (double)l1 / 4.0);

                            for (int j2 = 0; j2 < 4; j2++) {
                                int k2 = l * 4 + j2;
                                inner.interpolateZ(startZ + k2, (double)j2 / 4.0);
                                BlockState block = inner.block();
                                if (block != null) {
                                    setBlock(caveLabels, i2, k1, k2, block);
                                }
                            }
                        }
                    }
                }
            }

            inner.swapBuffers();
        }

        inner.stopInterpolation();
    }

    private void applyCarvers(CaveLabels caveLabels, SeedGround.Inner_st inner) {
        ChunkRandom chunkRandom = new ChunkRandom(new CheckedRandom(0L));
        SeedGround.Inner_si inner2 = new SeedGround.Inner_si(this, inner.pos, caveLabels);
        CarverContext carverContext = new CarverContext(
            this.noiseChunkGenerator, null, this.heightLimitView3, inner, this.noiseConfig, this.chunkGeneratorSettings.surfaceRule()
        );
        CarvingMask carvingMask = new CarvingMask(128, -64);
        AquiferSampler aquiferSampler = inner.getAquiferSampler();

        for (int i = -8; i <= 8; i++) {
            for (int j = -8; j <= 8; j++) {
                ChunkPos chunkPos = new ChunkPos(inner.pos.x + i, inner.pos.z + j);
                List list = this.carversFor(chunkPos);

                for (int k = 0; k < list.size(); k++) {
                    chunkRandom.setCarverSeed(this.seed + (long)k, chunkPos.x, chunkPos.z);
                    ConfiguredCarver configuredCarver = (ConfiguredCarver)list.get(k);
                    if (configuredCarver.shouldCarve(chunkRandom)) {
                        configuredCarver.carve(
                            carverContext, inner2, object -> this.biomeAccess.getBiome((BlockPos)object), chunkRandom, aquiferSampler, chunkPos, carvingMask
                        );
                    }
                }
            }
        }
    }

    public int surface(int var1, int var2) {
        return this.noiseChunkGenerator.getHeight(var1, var2, Type.OCEAN_FLOOR_WG, this.heightLimitView3, this.noiseConfig);
    }

    @Environment(EnvType.CLIENT)
    private final class Inner_si extends ProtoChunk {
        private final CaveLabels caveLabels;

        public Inner_si(SeedGround seedGround, ChunkPos pos, CaveLabels caveLabels) {
            super(pos, UpgradeData.NO_UPGRADE_DATA, seedGround.chunkSections, null, null, seedGround.heightLimitView2, null, null);
            this.caveLabels = caveLabels;
        }

        public void markBlockForPostProcessing(BlockPos pos) {
        }

        public BlockState setBlockState(BlockPos pos, BlockState block, int var3) {
            int i = pos.getX() & 15;
            int j = pos.getY() - -64;
            int k = pos.getZ() & 15;
            if (j >= 0 && j < 128) {
                CaveLabels.clear(this.caveLabels.air, i, j, k);
                CaveLabels.clear(this.caveLabels.water, i, j, k);
                CaveLabels.clear(this.caveLabels.lava, i, j, k);
                SeedGround.setBlock(this.caveLabels, i, j, k, block);
            }

            return null;
        }

        public BlockState getBlockState(BlockPos pos) {
            int i = pos.getX() & 15;
            int j = pos.getY() - -64;
            int k = pos.getZ() & 15;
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

        public Inner_st(SeedGround seedGround, ChunkPos pos) {
            super(
                4,
                seedGround.noiseConfig,
                pos.getStartX(),
                pos.getStartZ(),
                SeedGround.generationShape(seedGround.chunkGeneratorSettings, seedGround.heightLimitView2),
                StructureWeightSampler.field_61464,
                seedGround.chunkGeneratorSettings,
                seedGround.fluidLevelSampler,
                Blender.getNoBlending()
            );
            this.pos = pos;
        }

        public BlockState block() {
            return this.sampleBlockState();
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_td extends RavineCarver {
        public Inner_td(Codec<RavineCarverConfig> ravineCodec) {
            super(ravineCodec);
        }

        public boolean canAlwaysCarveBlock(RavineCarverConfig ravineCarverConfig, BlockState state) {
            return SeedGround.isStoneOrWater(state);
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_te extends CaveCarver {
        public Inner_te(Codec<CaveCarverConfig> caveCodec) {
            super(caveCodec);
        }

        public boolean canAlwaysCarveBlock(CaveCarverConfig caveCarverConfig, BlockState state) {
            return SeedGround.isStoneOrWater(state);
        }
    }
}
