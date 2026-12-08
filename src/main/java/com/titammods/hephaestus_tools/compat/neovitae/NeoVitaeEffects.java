package com.titammods.hephaestus_tools.compat.neovitae;

import com.titammods.hephaestus_tools.compat.neovitae.effect.AnimaRepairEffect;
import com.titammods.hephaestus_tools.compat.neovitae.effect.AnimaSiphonEffect;
import com.titammods.hephaestus_tools.compat.neovitae.effect.BloodPactEffect;
import com.titammods.hephaestus_tools.effect.EffectRegistries;

class NeoVitaeEffects {
    private NeoVitaeEffects() {}

    static void register() {
        EffectRegistries.EFFECTS.register("anima_repair", () -> AnimaRepairEffect.CODEC);
        EffectRegistries.EFFECTS.register("anima_siphon", () -> AnimaSiphonEffect.CODEC);
        EffectRegistries.EFFECTS.register("blood_pact", () -> BloodPactEffect.CODEC);
    }
}
