package com.blockninja.strand_vs

import com.blockninja.strand_vs.block.be.BezierBlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject

object ForgeBlockEntities {
    @JvmStatic
    private val BLOCK_ENTITIES: DeferredRegister<BlockEntityType<*>> =
        DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, StrandVSMod.MOD_ID);

    @JvmStatic
    val BEZIER_BLOCK_ENTITY_TYPE: RegistryObject<BlockEntityType<BezierBlockEntity>> =
        BLOCK_ENTITIES.register("bezier_block_entity") {
            BlockEntityType.Builder.of(
                { pos, state -> BezierBlockEntity(pos, state) },
                ForgeBlocks.BEZIER_BLOCK.get()
            ).build(null).also { BezierBlockEntity.TYPE = it }
        };

    fun register(context: FMLJavaModLoadingContext) {
        BLOCK_ENTITIES.register(context.modEventBus)
    }
}
