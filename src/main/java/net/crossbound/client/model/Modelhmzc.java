package net.crossbound.client.model;

import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.EntityModel;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;

// Made with Blockbench 5.2.2
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports
public class Modelhmzc<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("crossbound", "modelhmzc"), "main");
	public final ModelPart bone;

	public Modelhmzc(ModelPart root) {
		this.bone = root.getChild("bone");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition bone = partdefinition.addOrReplaceChild("bone",
				CubeListBuilder.create().texOffs(19, 47).addBox(0.0F, -10.0F, -54.0F, 1.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(40, 20).addBox(19.0F, -10.0F, -25.0F, 1.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(38, 19)
						.addBox(18.0F, -10.0F, -25.0F, 1.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(39, 46).addBox(19.0F, -10.0F, -52.0F, 1.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(37, 44)
						.addBox(18.0F, -10.0F, -51.0F, 1.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(37, 46).addBox(13.0F, -10.0F, -48.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(37, 46)
						.addBox(14.0F, -10.0F, -49.0F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(37, 46).addBox(15.0F, -10.0F, -50.0F, 2.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 39)
						.addBox(23.0F, -10.0F, -42.0F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(42, 36).addBox(18.0F, -10.0F, -38.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(42, 37)
						.addBox(18.0F, -10.0F, -39.0F, 3.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 38).mirror().addBox(18.0F, -10.0F, -42.0F, 5.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false).texOffs(24, 50)
						.addBox(1.0F, -10.0F, -53.0F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(23, 47).addBox(1.0F, -10.0F, -51.0F, 2.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(17, 42)
						.addBox(-3.0F, -10.0F, -48.0F, 7.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(32, 45).addBox(8.0F, -10.0F, -47.0F, 9.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(29, 42)
						.addBox(6.0F, -10.0F, -44.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(6, 42).mirror().addBox(7.0F, -10.0F, -46.0F, 10.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false).texOffs(26, 34)
						.addBox(17.0F, -10.0F, -51.0F, 1.0F, 10.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(36, 2).addBox(12.0F, -10.0F, -4.0F, 2.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(32, 1)
						.addBox(9.0F, -10.0F, -4.0F, 3.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(14, 0).addBox(-8.0F, -10.0F, -4.0F, 17.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(41, 13)
						.addBox(18.0F, -10.0F, -16.0F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(39, 4).addBox(15.0F, -10.0F, -6.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(10, 3)
						.addBox(-15.0F, -10.0F, -6.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(16, 7).addBox(17.0F, -10.0F, -34.0F, 1.0F, 10.0F, 26.0F, new CubeDeformation(0.0F)).texOffs(42, 48)
						.addBox(20.0F, -10.0F, -52.0F, 1.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(9, 1).addBox(-11.0F, -10.0F, -4.0F, 3.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(9, 2)
						.addBox(-13.0F, -10.0F, -4.0F, 2.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(41, 10).addBox(18.0F, -10.0F, -13.0F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(40, 20)
						.addBox(20.0F, -10.0F, -26.0F, 1.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(42, 21).addBox(21.0F, -10.0F, -27.0F, 2.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(-2, 22).mirror()
						.addBox(23.0F, -10.0F, -27.0F, 2.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false).texOffs(-2, 23).addBox(25.0F, -10.0F, -27.0F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(43, 32)
						.addBox(21.0F, -10.0F, -35.0F, 1.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(40, 30).addBox(20.0F, -10.0F, -35.0F, 1.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(38, 28)
						.addBox(19.0F, -10.0F, -34.0F, 1.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(36, 26).addBox(18.0F, -10.0F, -34.0F, 1.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(-28, 5)
						.addBox(-16.0F, -10.0F, -43.0F, 33.0F, 10.0F, 37.0F, new CubeDeformation(0.0F)).texOffs(5, 13).addBox(-18.0F, -10.0F, -16.0F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(5, 10)
						.addBox(-18.0F, -10.0F, -13.0F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(-2, 23).addBox(-25.0F, -10.0F, -27.0F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(-2, 22)
						.addBox(-24.0F, -10.0F, -27.0F, 2.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(-1, 21).addBox(-22.0F, -10.0F, -27.0F, 2.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(0, 20)
						.addBox(-20.0F, -10.0F, -26.0F, 1.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(2, 20).addBox(-19.0F, -10.0F, -25.0F, 1.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(2, 19)
						.addBox(-18.0F, -10.0F, -25.0F, 1.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(-18, 7).addBox(-17.0F, -10.0F, -34.0F, 1.0F, 10.0F, 26.0F, new CubeDeformation(0.0F)).texOffs(0, 26)
						.addBox(-18.0F, -10.0F, -34.0F, 1.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(0, 28).addBox(-19.0F, -10.0F, -34.0F, 1.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 30)
						.addBox(-20.0F, -10.0F, -35.0F, 1.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(1, 32).addBox(-21.0F, -10.0F, -35.0F, 1.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 39)
						.addBox(-23.0F, -10.0F, -42.0F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(6, 36).addBox(-18.0F, -10.0F, -38.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(4, 37)
						.addBox(-20.0F, -10.0F, -39.0F, 3.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 38).addBox(-22.0F, -10.0F, -42.0F, 5.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(2, 48)
						.addBox(-20.0F, -10.0F, -52.0F, 1.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(1, 46).addBox(-19.0F, -10.0F, -52.0F, 1.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(1, 44)
						.addBox(-18.0F, -10.0F, -51.0F, 1.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(-8, 34).addBox(-17.0F, -10.0F, -51.0F, 1.0F, 10.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(9, 46)
						.addBox(-14.0F, -10.0F, -49.0F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(11, 46).addBox(-13.0F, -10.0F, -48.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(6, 46)
						.addBox(-16.0F, -10.0F, -50.0F, 2.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(8, 45).addBox(-16.0F, -10.0F, -47.0F, 9.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(6, 42)
						.addBox(-16.0F, -10.0F, -46.0F, 10.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(18, 42).addBox(-6.0F, -10.0F, -44.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(20, 47)
						.addBox(-2.0F, -10.0F, -51.0F, 2.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(22, 50).addBox(-1.0F, -10.0F, -53.0F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(27, 3)
						.addBox(4.0F, -10.0F, -6.0F, 11.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(9, 3).addBox(-14.0F, -10.0F, -6.0F, 18.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-1.0F, 24.0F, 23.0F));
		return LayerDefinition.create(meshdefinition, 51, 53);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		bone.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
	}
}