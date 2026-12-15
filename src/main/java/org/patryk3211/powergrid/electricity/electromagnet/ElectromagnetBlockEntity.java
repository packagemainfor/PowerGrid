/*
 * Copyright 2025 patryk3211
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.patryk3211.powergrid.electricity.electromagnet;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.content.kinetics.belt.transport.TransportedItemStack;
import com.zurrtum.create.foundation.recipe.RecipeApplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.patryk3211.powergrid.electricity.base.ElectricBlockEntity;
import org.patryk3211.powergrid.electricity.base.ThermalBehaviour;
import org.patryk3211.powergrid.electricity.electromagnet.recipe.MagnetizingRecipe;
import org.patryk3211.powergrid.electricity.sim.ElectricWire;

import java.util.List;
import java.util.Optional;

public class ElectromagnetBlockEntity extends ElectricBlockEntity implements MagnetizingBehaviour.Specifics {
    private ElectricWire wire;
    private MagnetizingBehaviour magnetizingBehaviour;

    public ElectromagnetBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public @Nullable ThermalBehaviour specifyThermalBehaviour() {
        return ThermalBehaviour.fromConfig(this);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        super.addBehaviours(behaviours);

        magnetizingBehaviour = new MagnetizingBehaviour(this);
        behaviours.add(magnetizingBehaviour);
    }

    @Override
    public void electricalTick() {
        applyPower(wire);
    }

    @Override
    public void tick() {
        super.tick();
        if (magnetizingBehaviour != null && magnetizingBehaviour.running) {
            wire.setResistance(resistance() * 0.5f);
        } else {
            wire.setResistance(resistance());
        }
    }

    @Override
    public void buildCircuit(CircuitBuilder builder) {
        builder.setTerminalCount(2);
        wire = builder.connect(resistance(), builder.terminalNode(0), builder.terminalNode(1));
    }

    @Override
    public boolean tryProcessOnBelt(TransportedItemStack input, List<ItemStack> outputList, boolean simulate) {
        var recipe = getRecipe(input.stack);
        if (recipe.isEmpty())
            return false;
        if (simulate)
            return true;

        outputList.addAll(RecipeApplier.applyRecipeOn(level.getRandom(), 1,
                new SingleRecipeInput(input.stack.copyWithCount(1)), recipe.get().value()));
        return true;
    }

    @Override
    public boolean tryProcessInWorld(ItemEntity itemEntity, boolean simulate) {
        var item = itemEntity.getItem();
        var recipe = getRecipe(item);
        if (recipe.isEmpty())
            return false;
        if (simulate)
            return true;

        for (var result : RecipeApplier.applyRecipeOn(level.getRandom(), 1,
                new SingleRecipeInput(item.copyWithCount(1)), recipe.get().value())) {
            var created = new ItemEntity(level, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), result);
            created.setDefaultPickUpDelay();
            created.setDeltaMovement(new Vec3(
                    (level.getRandom().nextFloat() - 0.5f) * 0.05f,
                    (level.getRandom().nextFloat() - 0.5f) * 0.05f,
                    (level.getRandom().nextFloat() - 0.5f) * 0.05f));
            level.addFreshEntity(created);
        }
        item.shrink(1);
        return true;
    }

    @Override
    public void onMagnetizationComplete() {
    }

    @Override
    public float getFieldStrength() {
        double I = wire.current();
        if (isVirtual())
            I = wire.potentialDifference() * wire.conductance();
        double field = Math.abs(I * 0.1);
        if (field < 0.25)
            return 0;
        return (float) field;
    }

    public Optional<RecipeHolder<MagnetizingRecipe>> getRecipe(ItemStack item) {
        if (level == null || !(level.recipeAccess() instanceof RecipeManager manager))
            return Optional.empty();
        return manager.getRecipeFor(MagnetizingRecipe.TYPE, new SingleRecipeInput(item), level);
    }

    public MagnetizingBehaviour getMagnetizingBehaviour() {
        return magnetizingBehaviour;
    }
}
