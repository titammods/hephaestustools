package com.titammods.hephaestus_tools.client.armor;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.neoforged.neoforge.client.ClientHooks;
import org.jspecify.annotations.Nullable;

public class SyncedArmorModel extends HumanoidModel<HumanoidRenderState> {

    private final @Nullable HumanoidModel<?> source;

    public SyncedArmorModel(ModelPart root, @Nullable HumanoidModel<?> source) {
        super(root);
        this.source = source;
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        if (source == null) {
            super.setupAnim(state);
            return;
        }
        poseSource(source, state);
        ClientHooks.copyModelProperties(source, this);
    }

    @SuppressWarnings("unchecked")
    private static <S extends HumanoidRenderState> void poseSource(HumanoidModel<S> model, HumanoidRenderState state) {
        model.setupAnim((S) state);
    }
}
