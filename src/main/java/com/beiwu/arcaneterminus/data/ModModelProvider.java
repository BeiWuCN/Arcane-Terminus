package com.beiwu.arcaneterminus.data;
import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.client.WorkshopItemStyle;
import com.beiwu.arcaneterminus.block.EssentiaJarBlock;
import com.beiwu.arcaneterminus.block.FurnaceWallBlock;
import com.beiwu.arcaneterminus.block.NineRealmsFurnaceBlock;
import com.beiwu.arcaneterminus.block.NodeAnchorBlock;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATItems;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
public final class ModModelProvider extends BlockStateProvider {
 public ModModelProvider(PackOutput output,ExistingFileHelper files){super(output,ArcaneTerminus.MODID,files);}
 @Override protected void registerStatesAndModels(){
  for(var entry:ATBlocks.BLOCKS.getEntries()){
   Block block=entry.get();String name=entry.getId().getPath();
   if(block==ATBlocks.LIMIT_FRAME.get()||block==ATBlocks.LIMIT_ALCHEMICAL_CONSTRUCT.get()){simpleBlockWithItem(block,cubeAll(block));continue;}
   if (block instanceof EssentiaJarBlock) {
    simpleBlock(block, models().getExistingFile(modLoc("block/" + name)));
    itemModels().withExistingParent(name, ResourceLocation.fromNamespaceAndPath("thaumaturge", "item/special_block_item_base"))
      .texture("particle", ResourceLocation.fromNamespaceAndPath("thaumaturge", "block/jar_side"));
    continue;
   }
   if (block instanceof FurnaceWallBlock) {
    simpleBlock(block, models().getBuilder(name).texture("particle", modLoc("block/limit_frame")));
    continue;
   }
   if (block == ATBlocks.ERUDITE_MATRIX.get()) {
    var model = models().getExistingFile(modLoc("block/" + name));
    getVariantBuilder(block).forAllStates(state -> {
     Direction face = state.getValue(BlockStateProperties.FACING);
     return ConfiguredModel.builder().modelFile(model)
       .rotationX(face == Direction.DOWN ? 0 : face == Direction.UP ? 180 : 90)
       .rotationY(face.getAxis().isVertical() ? 0 : ((int) face.toYRot() + 360) % 360).build();
    });
    simpleBlockItem(block, model);
    continue;
   }
   if (block == ATBlocks.DEVOURER_CHEST.get()) {
    simpleBlockWithItem(block, models().getBuilder(name).parent(models().getExistingFile(mcLoc("block/block")))
      .texture("particle", modLoc("block/" + name)));
    continue;
   }
   if (block == ATBlocks.NINE_REALMS_FURNACE.get()) {
    var stellar = models().getExistingFile(modLoc("block/" + name));
    var collapsed = models().getExistingFile(modLoc("block/" + name + "_collapsed"));
    horizontalBlock(block, state -> state.getValue(NineRealmsFurnaceBlock.COLLAPSED) ? collapsed : stellar);
    continue;
   }
   if (block == ATBlocks.MYRIAD_THAUMATORIUM.get() || block == ATBlocks.MYRIAD_THAUMATORIUM_TOP.get()) {
    var model = models().getExistingFile(modLoc("block/" + name));
    horizontalBlock(block, model);
    continue;
   }
   if(block==ATBlocks.NODE_ANCHOR.get()){
    getVariantBuilder(block).forAllStates(state->ConfiguredModel.builder().modelFile(models().getExistingFile(modLoc("block/"+name+(state.getValue(NodeAnchorBlock.CHARGED)?"_charged":"")))).rotationX(state.getValue(NodeAnchorBlock.FACING)==Direction.DOWN?180:0).build());
    itemModels().getBuilder(name)
      .parent(new net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile(mcLoc("builtin/entity")))
      .texture("particle",modLoc("block/node_anchor"))
      .transforms()
      .transform(net.minecraft.world.item.ItemDisplayContext.GUI).rotation(30,225,0).scale(.625F).end()
      .transform(net.minecraft.world.item.ItemDisplayContext.GROUND).translation(0,3,0).scale(.25F).end()
      .transform(net.minecraft.world.item.ItemDisplayContext.FIXED).scale(.5F).end()
      .transform(net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(75,45,0).translation(0,2.5F,0).scale(.375F).end()
      .transform(net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(75,45,0).translation(0,2.5F,0).scale(.375F).end()
      .transform(net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0,45,0).scale(.4F).end()
      .transform(net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(0,225,0).scale(.4F).end()
      .end();continue;
   }
   if(block==ATBlocks.PRIMORDIAL_INFUSION_PILLAR.get()){
      getVariantBuilder(block).forAllStates(state->ConfiguredModel.builder().modelFile(models().getExistingFile(modLoc("block/"+name))).rotationY(((int)state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot()+180)%360).build());
      simpleBlockItem(block,models().getExistingFile(modLoc("block/"+name)));
      continue;
     }
     if(block==ATBlocks.LIMIT_MATRIX.get()){
    simpleBlock(block,models().getExistingFile(modLoc("block/"+name)));
    // The nine-cube animated item model is authored separately.
    continue;
   }
   boolean lit=block.defaultBlockState().hasProperty(BlockStateProperties.LIT);
   if(lit){getVariantBuilder(block).forAllStates(state->ConfiguredModel.builder().modelFile(models().getExistingFile(modLoc("block/"+name+(state.getValue(BlockStateProperties.LIT)?"_on":"_off")))).rotationY(((int)state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot()+180)%360).build());}
   else simpleBlock(block,models().getExistingFile(modLoc("block/"+name)));
   simpleBlockItem(block,models().getExistingFile(modLoc("block/"+name+(lit?"_off":""))));
   // The 1.21.1 halo loader forces flat-item transforms and a cutout halo on
   // BlockItems. Keep their vanilla 3D model and inherited display transforms.
  }
  for(var entry:ATItems.ITEMS.getEntries()){
   if(entry.get() instanceof net.minecraft.world.item.BlockItem)continue;
   var builder=itemModels().basicItem(entry.get());
   if(entry.get()==ATItems.OMNISEAL.get()){
    builder.texture("layer0","thaumaturge:item/seal_blank").texture("layer1",modLoc("item/omniseal"));
    continue;
   }
   if(entry.get()==ATItems.CAUSALITY_COLLAPSER_PEARL.get()){
    continue;
   }
   var style = WorkshopItemStyle.material(entry.getId(), entry.get().getDefaultInstance().getRarity());
   boolean pulse = entry.get() == ATItems.INFINITUS_CRYSTAL.get() || entry.get() == ATItems.INFINITY_WAND_CAP.get()
           || entry.get() == ATItems.INFINITY_PLATE.get();
   if (style != null || pulse) halo(builder, style, pulse);
  }
 }

 private void halo(net.neoforged.neoforge.client.model.generators.ItemModelBuilder builder, WorkshopItemStyle style, boolean pulse){
  boolean noise = style == WorkshopItemStyle.NEUTRON;
  builder.texture("halo",noise?"avaritia:misc/halo_noise":"avaritia:misc/halo");
  builder.customLoader((model,files)->new net.neoforged.neoforge.client.model.generators.CustomLoaderBuilder<net.neoforged.neoforge.client.model.generators.ItemModelBuilder>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("avaritia","halo"),model,files,false){
   @Override public com.google.gson.JsonObject toJson(com.google.gson.JsonObject json){
    json.addProperty("loader","avaritia:halo");
    var halo=new com.google.gson.JsonObject();
    halo.addProperty("texture","#halo");halo.addProperty("color",pulse ? 0xFF000000 : style.haloColor());halo.addProperty("size",pulse ? 8 : 4);halo.addProperty("pulse",pulse);
    json.add("halo",halo);return json;
   }
  });
 }
}
