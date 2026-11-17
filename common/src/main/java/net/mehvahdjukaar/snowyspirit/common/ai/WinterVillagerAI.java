package net.mehvahdjukaar.snowyspirit.common.ai;

import net.mehvahdjukaar.snowyspirit.integration.CompatHandler;
import com.mojang.datafixers.util.Pair;
import net.mehvahdjukaar.moonlight.api.events.IVillagerBrainEvent;
import net.mehvahdjukaar.moonlight.api.events.MoonlightEventsHelper;
import net.mehvahdjukaar.snowyspirit.configs.CommonConfigs;
import net.mehvahdjukaar.snowyspirit.integration.supp.PlacePresentTask;
import net.mehvahdjukaar.snowyspirit.reg.ModMemoryModules;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.entity.schedule.Activity;

public class WinterVillagerAI {

    public static boolean PRESENTS_ENABLED = CompatHandler.SUPPLEMENTARIES && PlacePresentTask.isPresentOn();

    public static void setup() {

        MoonlightEventsHelper.addListener(WinterVillagerAI::onVillagerBrainInitialize, IVillagerBrainEvent.class);
    }

    public static void onVillagerBrainInitialize(IVillagerBrainEvent event) {
        event.registerMemory(ModMemoryModules.PLACED_PRESENT.get());
        event.registerMemory(ModMemoryModules.WREATH_POS.get());

        Villager villager = event.getVillager();
        if (villager.isBaby()) {
            var t = villager.getVillagerData().type();
            if (t.is(VillagerType.SNOW) || t.is(VillagerType.TAIGA)) {
                event.addTaskToActivity(Activity.PLAY, Pair.of(4, new ThrowSnowballsTask(10)));
            }
        } else {
            //event.addOrReplaceActivity(Activity.IDLE, getHalloweenIdlePackage(event.getVillager().getVillagerData().getProfession(), 0.5F));
            if (PRESENTS_ENABLED) {
                event.addTaskToActivity(Activity.MEET, Pair.of(3, new PlacePresentTask(0.5f)));
            }
            if (CommonConfigs.WREATH.get()) {
                addPlaceWreath(event);
            }
            addRemoveWreath(event);
        }
    }

    public static void addRemoveWreath(IVillagerBrainEvent event) {
        event.addTaskToActivity(Activity.IDLE, Pair.of(4, new RemoveWreathTask(0.5f)));
    }

    public static void addPlaceWreath(IVillagerBrainEvent event) {
        event.addTaskToActivity(Activity.IDLE, Pair.of(3, new PlaceWreathTask(0.5f)));
    }
}