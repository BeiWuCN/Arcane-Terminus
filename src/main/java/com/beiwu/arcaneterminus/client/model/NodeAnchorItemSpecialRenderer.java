package com.beiwu.arcaneterminus.client.model;
import com.beiwu.arcaneterminus.client.render.blockentity.NodeAnchorMeshes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
public final class NodeAnchorItemSpecialRenderer extends BlockEntityWithoutLevelRenderer {
 public NodeAnchorItemSpecialRenderer(){super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),Minecraft.getInstance().getEntityModels());}
 @Override public void renderByItem(ItemStack stack,ItemDisplayContext display,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
  pose.pushPose();pose.translate(.5,0,.5);pose.mulPose(Axis.XN.rotationDegrees(90));
  NodeAnchorMeshes.submitMesh(0,0,pose,buffers,light);pose.popPose();
 }
}
