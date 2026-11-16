package net.mehvahdjukaar.snowyspirit.common.ai;

import com.google.common.collect.ImmutableMap;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.snowyspirit.SnowySpirit;
import net.mehvahdjukaar.snowyspirit.common.wreath.WreathData;
import net.mehvahdjukaar.snowyspirit.common.wreath.WreathHandler;
import net.mehvahdjukaar.snowyspirit.reg.ModMemoryModules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

public class RemoveWreathTask extends Behavior<Villager> {
    private final float speedModifier;
    private int ticksSinceReached = 0;
    private int cooldown = 5 * 20;
    protected int lastBreakProgress = -1;

    public RemoveWreathTask(float speed) {
        super(ImmutableMap.of(
                        MemoryModuleType.INTERACTION_TARGET, MemoryStatus.VALUE_ABSENT,
                        ModMemoryModules.WREATH_POS.get(), MemoryStatus.VALUE_PRESENT,
                        MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
                270, 350);
        this.speedModifier = speed * 1.1f;

    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel pLevel, Villager pOwner) {
        if (SnowySpirit.isChristmasSeason(pLevel)) return false;
        if (cooldown-- > 0) return false;
        if (!PlatHelper.isMobGriefingOn(pLevel, pOwner)) {
            cooldown = 20 * 60;
            return false;
        }
        GlobalPos globalpos = pOwner.getBrain().getMemory(ModMemoryModules.WREATH_POS.get()).get();
        return globalpos.dimension() == pLevel.dimension() && !pOwner.isBaby();
    }

    @Override
    protected void start(ServerLevel pLevel, Villager pEntity, long pGameTime) {
        this.cooldown = 20 * (5 + pLevel.getRandom().nextInt(20)) + pLevel.getRandom().nextInt(20);
        this.ticksSinceReached = 0;
        this.lastBreakProgress = -1;
        GlobalPos globalpos = pEntity.getBrain().getMemory(ModMemoryModules.WREATH_POS.get()).get();

        pEntity.getBrain().eraseMemory(MemoryModuleType.INTERACTION_TARGET);
        pEntity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(globalpos.pos(), this.speedModifier, 1));
        PlaceWreathTask.displayAsHeldItem(pEntity, new ItemStack(Items.SHEARS));
    }

    @Override
    protected void stop(ServerLevel pLevel, Villager pEntity, long pGameTime) {
        super.stop(pLevel, pEntity, pGameTime);
        PlaceWreathTask.clearHeldItem(pEntity);
    }

    @Override
    protected boolean canStillUse(ServerLevel pLevel, Villager pEntity, long pGameTime) {
        return pEntity.getBrain().hasMemoryValue(ModMemoryModules.WREATH_POS.get());
    }

    @Override
    protected void tick(ServerLevel level, Villager pOwner, long pGameTime) {
        BlockPos pos = pOwner.getBrain().getMemory(ModMemoryModules.WREATH_POS.get()).get().pos();

        //hax
        pOwner.getBrain().eraseMemory(MemoryModuleType.INTERACTION_TARGET);
        pOwner.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(pos, this.speedModifier, 2));

        pOwner.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(pos));
        if (pos.closerToCenterThan(pOwner.position(), 2.3)) {
            this.ticksSinceReached++;

            BlockState state = level.getBlockState(pos);
            if (WreathHandler.canHoldWreath(state)) {
                var c = WreathData.getAt(level, pos);

                pos = WreathHandler.getWreathPos(state, pos);
                if (c != null && c.hasWreathAt(pos)) {
                    //breaking animation. same as fodder lol. might have the same issues
                    int k = (int) ((float) this.ticksSinceReached / (float) 10 * 10.0F);
                    if (k != this.lastBreakProgress) {
                        level.destroyBlockProgress(pOwner.getId(), pos, k);
                        this.lastBreakProgress = k;
                    }

                    if (ticksSinceReached > 10) {

                        pOwner.getBrain().eraseMemory(ModMemoryModules.WREATH_POS.get());
                        if (c.removeWreath(pos, level, true)) {
                            c.markDirtyAndSync(pos, level);
                        }
                    }
                    return;
                }
            }
            pOwner.getBrain().eraseMemory(ModMemoryModules.WREATH_POS.get());

        }
    }
}