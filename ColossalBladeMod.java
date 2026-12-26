package com.example.colossalblade;

import com.example.colossalblade.item.ColossalFireSwordItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ColossalBladeMod implements ModInitializer {
    public static final String MOD_ID = "colossalblade";

    public static final Item COLOSSAL_FIRE_SWORD = Registry.register(
            Registries.ITEM,
            new Identifier(MOD_ID, "colossal_fire_sword"),
            new ColossalFireSwordItem(
                    ToolMaterials.NETHERITE,
                    8,      // бонусный урон поверх материала
                    -3.0f,  // скорость атаки (тяжёлый меч)
                    new Item.Settings().fireproof()
            )
    );

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries ->
                entries.add(COLOSSAL_FIRE_SWORD)
        );
    }
}
