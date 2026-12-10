package com.titammods.hephaestus_tools.api.item;

import net.minecraft.network.chat.Component;

public record StatRow(Component shortLabel, Component label, Component help, float value,
                      boolean whole, boolean fraction, boolean dimWhenBroken, boolean durabilityIcon) {}
