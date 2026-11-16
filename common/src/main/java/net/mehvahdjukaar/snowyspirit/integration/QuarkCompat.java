package net.mehvahdjukaar.snowyspirit.integration;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
//import org.violetmoon.quark.base.Quark;
//import org.violetmoon.quark.content.building.module.VariantChestsModule;

public class QuarkCompat {

    public static Item getSpruceChest() {
        //TODO: quark 26.1
        return Items.CHEST;
        //if (!Quark.ZETA.modules.isEnabled(VariantChestsModule.class)) return Items.CHEST;
        //return BuiltInRegistries.ITEM.get(Identifier.parse("quark:spruce_chest"));
    }
}
