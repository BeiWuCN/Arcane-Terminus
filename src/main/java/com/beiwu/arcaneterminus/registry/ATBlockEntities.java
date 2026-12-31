package com.beiwu.arcaneterminus.registry;

import com.beiwu.arcaneterminus.block.EssentiaJarBlockEntity;
import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.CosmicNeutroniumEssentiaSmelteryBlockEntity;
import com.beiwu.arcaneterminus.block.DevourerChestBlockEntity;
import com.beiwu.arcaneterminus.block.HalahalaUrnBlockEntity;
import com.beiwu.arcaneterminus.block.InfinitusCollectorBlockEntity;
import com.beiwu.arcaneterminus.block.IridescentWhiteHoleBlockEntity;
import com.beiwu.arcaneterminus.block.NineRealmsBatch;
import com.beiwu.arcaneterminus.block.NodeAnchorBlockEntity;
import com.beiwu.arcaneterminus.block.OriginJarBlockEntity;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.BlockEntityThaumatorium;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.BlockEntityThaumatoriumTop;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ATBlockEntities {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ArcaneTerminus.MODID);
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<NineRealmsBatch>> FURNACE_BATCH =
            ATTACHMENTS.register("nine_realms_batch", () -> AttachmentType.serializable(NineRealmsBatch::new).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> GOLEM_HEAT_UNTIL =
            ATTACHMENTS.register("golem_heat_until", () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).build());

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ArcaneTerminus.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HalahalaUrnBlockEntity>>
            HALAHALA_URN = BLOCK_ENTITIES.register("halahala_urn",
            () -> BlockEntityType.Builder.of(HalahalaUrnBlockEntity::new, ATBlocks.HALAHALA_URN.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IridescentWhiteHoleBlockEntity>>
            IRIDESCENT_WHITE_HOLE = BLOCK_ENTITIES.register("iridescent_white_hole",
            () -> BlockEntityType.Builder.of(IridescentWhiteHoleBlockEntity::new,
                    ATBlocks.IRIDESCENT_WHITE_HOLE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CosmicNeutroniumEssentiaSmelteryBlockEntity>>
            COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY = BLOCK_ENTITIES.register("cosmic_neutronium_essentia_smeltery",
            () -> BlockEntityType.Builder.of(
                    CosmicNeutroniumEssentiaSmelteryBlockEntity::new,
                    ATBlocks.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NodeAnchorBlockEntity>>
            NODE_ANCHOR = BLOCK_ENTITIES.register("node_anchor",
            () -> BlockEntityType.Builder.of(
                    NodeAnchorBlockEntity::new,
                    ATBlocks.NODE_ANCHOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EssentiaJarBlockEntity>> ESSENTIA_JAR =
            BLOCK_ENTITIES.register("essentia_jar", () -> BlockEntityType.Builder.of(EssentiaJarBlockEntity::new,
                    ATBlocks.CRYSTAL_MATRIX_JAR.get(), ATBlocks.NEUTRONIUM_JAR.get(), ATBlocks.INFINITY_JAR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OriginJarBlockEntity>>
            ORIGIN_JAR = BLOCK_ENTITIES.register("origin_jar",
            () -> BlockEntityType.Builder.of(
                    OriginJarBlockEntity::new,
                    ATBlocks.ORIGIN_JAR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InfinitusCollectorBlockEntity>>
            INFINITUS_COLLECTOR = BLOCK_ENTITIES.register("infinitus_collector",
            () -> BlockEntityType.Builder.of(
                    InfinitusCollectorBlockEntity::new,

                            ATBlocks.INFINITUS_COLLECTOR.get(),
                            ATBlocks.INFINITUS_COLLECTOR_COMPACT.get(),
                            ATBlocks.INFINITUS_COLLECTOR_DENSE.get(),
                            ATBlocks.INFINITUS_COLLECTOR_ENDLESS.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DevourerChestBlockEntity>>
            DEVOURER_CHEST = BLOCK_ENTITIES.register("devourer_chest",
            () -> BlockEntityType.Builder.of(DevourerChestBlockEntity::new, ATBlocks.DEVOURER_CHEST.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockEntityThaumatorium>>
            MYRIAD_THAUMATORIUM = BLOCK_ENTITIES.register("myriad_thaumatorium",
            () -> BlockEntityType.Builder.of(BlockEntityThaumatorium::new, ATBlocks.MYRIAD_THAUMATORIUM.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockEntityThaumatoriumTop>>
            MYRIAD_THAUMATORIUM_TOP = BLOCK_ENTITIES.register("myriad_thaumatorium_top",
            () -> BlockEntityType.Builder.of(BlockEntityThaumatoriumTop::new, ATBlocks.MYRIAD_THAUMATORIUM_TOP.get()).build(null));

    private ATBlockEntities() {
    }
}
