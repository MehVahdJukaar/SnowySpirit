package net.mehvahdjukaar.snowyspirit.reg;

import net.mehvahdjukaar.snowyspirit.integration.CompatHandler;
import com.google.common.collect.ImmutableMap;
import net.mehvahdjukaar.moonlight.api.block.ModStairBlock;
import net.mehvahdjukaar.moonlight.api.misc.IAttachmentType;
import net.mehvahdjukaar.moonlight.api.misc.Registrator;
import net.mehvahdjukaar.moonlight.api.misc.WorldSavedDataType;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.set.BlockSetAPI;
import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.mehvahdjukaar.snowyspirit.SnowySpirit;
import net.mehvahdjukaar.snowyspirit.common.block.*;
import net.mehvahdjukaar.snowyspirit.common.entity.ContainerHolderEntity;
import net.mehvahdjukaar.snowyspirit.common.entity.GingyEntity;
import net.mehvahdjukaar.snowyspirit.common.entity.MongoEntity;
import net.mehvahdjukaar.snowyspirit.common.entity.SledEntity;
import net.mehvahdjukaar.snowyspirit.common.items.CandyCaneItem;
import net.mehvahdjukaar.snowyspirit.common.items.GlowLightsItem;
import net.mehvahdjukaar.snowyspirit.common.items.SledItem;
import net.mehvahdjukaar.snowyspirit.common.wreath.ChunksWithWreaths;
import net.mehvahdjukaar.snowyspirit.common.wreath.WreathData;
import net.mehvahdjukaar.snowyspirit.integration.supp.SuppCompat;
import net.minecraft.util.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

@SuppressWarnings("ConstantConditions")
public class ModRegistry {

    public static void init() {
        BlockSetAPI.addDynamicRegistration(SnowySpirit.MOD_ID, ModRegistry::registerSledItems, BuiltInRegistries.ITEM);
        RegHelper.addAttributeRegistration(ModRegistry::registerAttributes);
    }

    private static void registerAttributes(RegHelper.AttributeEvent event) {
        event.register(GINGERBREAD_GOLEM.get(), GingyEntity.createAttributes());
        event.register(GINGERBREAD_GIANT.get(), MongoEntity.createGiantAttributes());
    }

    private static void registerSledItems(Registrator<Item> event) {
        for (WoodType wood : WoodTypeRegistry.INSTANCE) {
            if (wood.canBurn() || CompatHandler.BOATLOAD) {
                String name = wood.getVariantId(SLED_NAME);
                Identifier id = SnowySpirit.res(name);
                SledItem item = new SledItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), wood);
                event.register(id, item);
                SLED_ITEMS.put(wood, item);
                wood.addChild(SLED_NAME, item);
            }
        }
    }

    public static final IAttachmentType<WreathData, ChunkAccess> WREATH_CHUNK_DATA = RegHelper.registerDataAttachment(
            SnowySpirit.res("wreath_data"),
            () -> RegHelper.AttachmentBuilder.create(WreathData::new)
                    .syncWith(WreathData.STREAM_CODEC)
                    .persistent(WreathData.CODEC)
                    .copyOnDeath(), ChunkAccess.class);

    public static final WorldSavedDataType<ChunksWithWreaths> WREATH_WORLD_DATA =
            PlatHelper.getPlatform().isForge() ? null :
                    RegHelper.registerWorldSavedData(
                            SnowySpirit.res("wreath_chunks"),
                            (s) -> new ChunksWithWreaths(), () -> ChunksWithWreaths.CODEC,
                            () -> ChunksWithWreaths.STREAM_CODEC, true);


    public static final BlockSetType GINGER_TYPE = BlockSetType.register(new BlockSetType(SnowySpirit.res("ginger").toString()));


    public static final String GINGERBREAD_GOLEM_NAME = "gingerbread_golem";

    public static final Supplier<EntityType<GingyEntity>> GINGERBREAD_GOLEM = regEntity(GINGERBREAD_GOLEM_NAME,
            () -> EntityType.Builder.of(GingyEntity::new, MobCategory.MISC)
                    .immuneTo(Blocks.POWDER_SNOW)
                    .sized(6 / 16F, 1)
                    .ridingOffset(-5 / 16f)
                    .clientTrackingRange(8));

    public static final Supplier<EntityType<MongoEntity>> GINGERBREAD_GIANT = regEntity("gingerbread_giant",
            () -> EntityType.Builder.of(MongoEntity::new, MobCategory.MISC)
                    .immuneTo(Blocks.POWDER_SNOW)
                    .sized(6 / 16f * 10f, 11.0F)
                    .passengerAttachments(11.0f)
                    .clientTrackingRange(10));

    public static final Supplier<SpawnEggItem> GINGERBREAD_GOLEM_EGG = regItem("gingerbread_golem_spawn_egg",
            p -> PlatHelper.newSpawnEgg(GINGERBREAD_GOLEM, 0xb96d15, 0xe6ebe3, p));

    public static final String SLED_NAME = "sled";
    public static final Supplier<EntityType<SledEntity>> SLED = regEntity(SLED_NAME,
            () -> EntityType.Builder.<SledEntity>of(SledEntity::new, MobCategory.MISC)
                    .sized(1.375F, 0.5625F)
                    .passengerAttachments(0.45f)
                    .clientTrackingRange(10));

    public static final Supplier<EntityType<ContainerHolderEntity>> CONTAINER_ENTITY = regEntity("container_entity",
            () -> EntityType.Builder.of(ContainerHolderEntity::new, MobCategory.MISC)
                    .sized(0.75f, 0.75f)
                    .ridingOffset(1 / 16f)
                    .clientTrackingRange(8));


    public static final Map<WoodType, SledItem> SLED_ITEMS = new LinkedHashMap<>();

    public static final Supplier<Block> CANDY_CANE_BLOCK = regWithItem("candy_cane_block", RotatedPillarBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE)
                    .mapColor(MapColor.COLOR_PINK)
                    .requiresCorrectToolForDrops().strength(1.5F).sound(SoundType.CALCITE));

    public static final String CANDY_CANE_NAME = "candy_cane";
    public static final Supplier<Item> CANDY_CANE = regItem(CANDY_CANE_NAME, CandyCaneItem::new, new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.4f).build()));

    public static final Supplier<Item> GINGERBREAD_COOKIE = regItem("gingerbread_cookie", Item::new, new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.4f).build(),
                    Consumables.defaultFood().consumeSeconds(0.8f).build()));

    public static final String EGGNOG_NAME = "eggnog";
    public static final Supplier<Item> EGGNOG = regItem(EGGNOG_NAME, Item::new, new Item.Properties()
            .food(new FoodProperties(4, 14, true), Consumables.defaultDrink()
                    .consumeSeconds(1.5f)
                    .sound(SoundEvents.HONEY_DRINK)
                    .onConsume(new RemoveStatusEffectsConsumeEffect(MobEffects.NAUSEA))
                    .build())
            .usingConvertsTo(Items.GLASS_BOTTLE));

    public static final String WINTER_DISC_NAME = "music_disc_a_carol";
    public static final Supplier<Item> WINTER_DISC = regItem(WINTER_DISC_NAME, Item::new, new Item.Properties()
            .rarity(Rarity.RARE)
            .jukeboxPlayable(ModSounds.WINTER_DISC_JUKEBOX)
            .stacksTo(1));

    public static final Supplier<Block> GINGERBREAD_BLOCK = regWithItem("gingerbread", Block::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .sound(ModSounds.GINGERBREAD).strength(1F));

    //slab
    public static final Supplier<Block> GINGERBREAD_STAIRS = regWithItem("gingerbread_stairs",
            p -> new ModStairBlock(GINGERBREAD_BLOCK, p), () -> BlockBehaviour.Properties.ofFullCopy(GINGERBREAD_BLOCK.get()));

    //slab
    public static final Supplier<Block> GINGERBREAD_SLAB = regWithItem("gingerbread_slab", SlabBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(GINGERBREAD_BLOCK.get()));

    public static final Supplier<Block> GINGERBREAD_FROSTED_BLOCK = regWithItem("gingerbread_frosted", RotatedPillarBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(GINGERBREAD_BLOCK.get()));

    public static final Supplier<Block> GINGERBREAD_DOOR = regWithItem("gingerbread_door",
            p -> new DoorBlock(GINGER_TYPE, p), () -> BlockBehaviour.Properties.ofFullCopy(GINGERBREAD_BLOCK.get()));

    public static final Supplier<Block> GINGERBREAD_TRAPDOOR = regWithItem("gingerbread_trapdoor",
            p -> new TrapDoorBlock(GINGER_TYPE, p), () -> BlockBehaviour.Properties.ofFullCopy(GINGERBREAD_BLOCK.get()));


    public static final Supplier<Block> GINGER_WILD = regWithItem("wild_ginger", WildGingerBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS));

    public static final String GINGER_NAME = "ginger";
    public static final Supplier<Block> GINGER_CROP = regBlock(GINGER_NAME, GingerBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)
                    .noCollision()
                    .randomTicks()
                    .instabreak()
    );
    public static final Supplier<Item> GINGER_FLOWER = regItem("ginger_flower",
            p -> new BlockItem(GINGER_CROP.get(), p), new Item.Properties().useItemDescriptionPrefix());
    public static final Supplier<Item> GINGER = regItem("ginger", Item::new);

    //pot
    public static final Supplier<Block> GINGER_POT = regBlock("potted_ginger", p -> PlatHelper.newFlowerPot(
            () -> (FlowerPotBlock) Blocks.FLOWER_POT, GINGER_CROP, p), () -> BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT));

    public static final Supplier<SimpleParticleType> GLOW_LIGHT_PARTICLE = RegHelper.registerParticle(
            SnowySpirit.res("glow_light"));


    public static final String GUMDROP_NAME = "gumdrop";
    public static final Map<DyeColor, Supplier<Block>> GUMDROPS_BUTTONS =
            BlocksColorAPI.SORTED_COLORS.stream().collect(ImmutableMap.toImmutableMap(Function.identity(),
                    c -> regWithItem(GUMDROP_NAME + "_" + c.getName(), p -> new GumdropButton(p, c),
                            () -> BlockBehaviour.Properties.of()
                                    .instabreak()
                                    .noOcclusion()
                                    .sound(SoundType.SLIME_BLOCK)
                                    .noCollision())));

    public static final String GLOW_LIGHTS_NAME = "glow_lights";
    public static final Map<DyeColor, Supplier<Block>> GLOW_LIGHTS_BLOCKS = Util.make(() -> {
        var m = new LinkedHashMap<DyeColor, Supplier<Block>>();
        for (DyeColor c : BlocksColorAPI.SORTED_COLORS) {
            m.put(c, regGlowLights(GLOW_LIGHTS_NAME + "_" + c.getName(), c));
        }
        m.put(null, regGlowLights(GLOW_LIGHTS_NAME + "_prismatic", null));
        return m;
    });

    private static Supplier<Block> regGlowLights(String name, DyeColor color) {
        return regBlock(name, p -> new GlowLightsBlock(color, p), () -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)
                .sound(ModSounds.GLOW_LIGHTS)
                .lightLevel(s -> 6));
    }

    public static final Map<DyeColor, Supplier<Block>> GLOW_LIGHTS_WALL_BLOCKS = Util.make(() -> {
        var m = new LinkedHashMap<DyeColor, Supplier<Block>>();
        for (DyeColor c : BlocksColorAPI.SORTED_COLORS) {
            m.put(c, regWallGlowLights("wall_" + GLOW_LIGHTS_NAME + "_" + c.getName(), c));
        }
        m.put(null, regWallGlowLights("wall_" + GLOW_LIGHTS_NAME + "_prismatic", null));
        return m;
    });

    private static Supplier<Block> regWallGlowLights(String name, DyeColor color) {
        return regBlock(name, p -> new GlowLightsWallBlock(color, p), () -> BlockBehaviour.Properties.of()
                .mapColor(MapColor.NONE)
                .noCollision()
                .noOcclusion()
                .instabreak()
                .ignitedByLava()
                .pushReaction(PushReaction.DESTROY)
                .sound(ModSounds.GLOW_LIGHTS)
                .lightLevel(s -> 6));
    }

    public static final Map<DyeColor, Supplier<Block>> ROPED_GLOW_LIGHTS =
            CompatHandler.SUPPLEMENTARIES ? SuppCompat.registerRopedGlowLights() : Map.of();

    public static final Map<DyeColor, Supplier<Item>> GLOW_LIGHTS_ITEMS = Util.make(() -> {
        var m = new LinkedHashMap<DyeColor, Supplier<Item>>();
        for (DyeColor c : BlocksColorAPI.SORTED_COLORS) {
            m.put(c, RegHelper.registerBlockItem(SnowySpirit.res("glow_lights_" + c.getName()), p -> new GlowLightsItem(
                    GLOW_LIGHTS_BLOCKS.get(c).get(), GLOW_LIGHTS_WALL_BLOCKS.get(c).get(), p),
                    new Item.Properties()));
        }
        m.put(null, RegHelper.registerBlockItem(SnowySpirit.res("glow_lights_prismatic"), p -> new GlowLightsItem(
                GLOW_LIGHTS_BLOCKS.get(null).get(), GLOW_LIGHTS_WALL_BLOCKS.get(null).get(), p),
                new Item.Properties()));
        return m;
    });

    public static final Supplier<BlockEntityType<GlowLightsBlockTile>> GLOW_LIGHTS_BLOCK_TILE = regTile(
            "glow_lights", () -> PlatHelper.newBlockEntityType(GlowLightsBlockTile::new,
                    ModRegistry.GLOW_LIGHTS_BLOCKS.values().stream().map(Supplier::get).toArray(Block[]::new)));


    public static final String WREATH_NAME = "wreath";
    public static final Supplier<Block> WREATH = regWithItem(WREATH_NAME, WreathBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .ignitedByLava()
                    .noOcclusion()
                    .mapColor(MapColor.COLOR_GREEN)
                    .sound(SoundType.VINE).strength(0.1f).noCollision());


    public static final String SNOW_GLOBE_NAME = "snow_globe";
    public static final Supplier<Block> SNOW_GLOBE = regWithItem(SNOW_GLOBE_NAME, SnowGlobeBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .sound(SoundType.GLASS)
                    .mapColor(MapColor.NONE)
                    .strength(0.5f));

    public static final Supplier<DataComponentType<CompoundTag>> CONTAINER_BLOCK_ENTITY_TAG = regDataComponentType("container_block_entity", b -> b.persistent(CompoundTag.CODEC));

    public static <T> Supplier<DataComponentType<T>> regDataComponentType(String name, UnaryOperator<DataComponentType.Builder<T>> builderOperator) {
        return RegHelper.registerDataComponent(SnowySpirit.res(name), () -> builderOperator.apply(DataComponentType.builder()).build());
    }

    public static <T extends Item> Supplier<T> regItem(String name, Function<Item.Properties, T> factory) {
        return RegHelper.registerItem(SnowySpirit.res(name), factory);
    }

    public static <T extends Item> Supplier<T> regItem(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
        return RegHelper.registerItem(SnowySpirit.res(name), factory, properties);
    }

    public static <T extends BlockEntityType<E>, E extends BlockEntity> Supplier<T> regTile(String name, Supplier<T> sup) {
        return RegHelper.registerBlockEntityType(SnowySpirit.res(name), sup);
    }

    public static <T extends Block> Supplier<T> regBlock(String name, Function<BlockBehaviour.Properties, T> factory,
                                                         Supplier<BlockBehaviour.Properties> properties) {
        return RegHelper.registerBlock(SnowySpirit.res(name), factory, properties);
    }

    public static <T extends Block> Supplier<T> regWithItem(String name, Function<BlockBehaviour.Properties, T> factory,
                                                            Supplier<BlockBehaviour.Properties> properties) {
        Supplier<T> block = regBlock(name, factory, properties);
        RegHelper.registerBlockItem(SnowySpirit.res(name), block, new Item.Properties());
        return block;
    }

    public static <T extends Entity> Supplier<EntityType<T>> regEntity(String name, Supplier<EntityType.Builder<T>> builder) {
        return RegHelper.registerEntityType(SnowySpirit.res(name), builder.get());
    }


}
