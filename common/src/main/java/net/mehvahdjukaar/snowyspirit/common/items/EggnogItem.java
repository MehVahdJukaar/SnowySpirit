package net.mehvahdjukaar.snowyspirit.common.items;


import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;

public class EggnogItem extends Item {

    public static final FoodProperties EGG_NOG_FOOD = new FoodProperties(
            4, //nutrition
            14, //saturation
            false);

    public static final Consumable EGG_NOG_CONSUMABLE = Consumables.defaultDrink()
            .consumeSeconds(1.5f)
            .sound(SoundEvents.HONEY_DRINK)
            .onConsume(new RemoveStatusEffectsConsumeEffect(MobEffects.NAUSEA))
            .build();

    public EggnogItem(Item.Properties properties) {
        super(properties.food(EGG_NOG_FOOD, EGG_NOG_CONSUMABLE).usingConvertsTo(Items.GLASS_BOTTLE));
    }

}
