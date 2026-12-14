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
package org.patryk3211.powergrid.kinetics.punchcard.fabric;

import com.zurrtum.create.infrastructure.items.ItemStackHandler;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SidedStorageBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.patryk3211.powergrid.kinetics.punchcard.PunchCardItem;
import org.patryk3211.powergrid.kinetics.punchcard.PunchCardReaderBlock;
import org.patryk3211.powergrid.kinetics.punchcard.PunchCardReaderBlockEntity;

import java.util.Iterator;
import java.util.List;

public class PunchCardReaderBlockEntityImpl extends PunchCardReaderBlockEntity implements SidedStorageBlockEntity {
    private final ItemStackHandler inventory = new ItemStackHandler(1);
    private final ContainerStorage storage = ContainerStorage.of(inventory, null);

    private final InventoryWrapper sideCapability = new InventoryWrapper(false);
    private final InventoryWrapper topCapability = new InventoryWrapper(true);

    public PunchCardReaderBlockEntityImpl(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
    }

    @Override
    public ItemStack currentItem() {
        return inventory.getItem(0);
    }

    @Override
    protected void read(ValueInput compound, boolean clientPacket) {
        super.read(compound, clientPacket);
        inventory.read(compound.childOrEmpty("Inv"));
    }

    @Override
    protected void write(ValueOutput compound, boolean clientPacket) {
        super.write(compound, clientPacket);
        inventory.write(compound.child("Inv"));
    }

    @Override
    public void dropItems() {
        Containers.dropContents(level, worldPosition, inventory);
    }

    @Override
    public boolean insertCard(ItemStack stack, Direction side) {
        if(!currentItem().isEmpty())
            return false;
        inventory.setItem(0, stack.copyWithCount(1));
        if(side == Direction.UP) {
            prevAngle = angle = 0;
        } else {
            prevAngle = angle = 16;
        }
        notifyUpdate();
        return true;
    }

    @Override
    public ItemStack extractCard() {
        var extracted = inventory.removeItem(0, 1);
        if(!extracted.isEmpty())
            notifyUpdate();
        return extracted;
    }

    @Override
    public @Nullable Storage<ItemVariant> getItemStorage(@Nullable Direction side) {
        if(side == null || side == Direction.UP) {
            return topCapability;
        } else if(side == getBlockState().getValue(PunchCardReaderBlock.HORIZONTAL_FACING)) {
            return sideCapability;
        }
        return null;
    }

    private class InventoryWrapper extends CombinedStorage<ItemVariant, ContainerStorage> {
        private final boolean top;

        public InventoryWrapper(boolean top) {
            super(List.of(storage));
            this.top = top;
        }

        @Override
        public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            if(resource.getItem() instanceof PunchCardItem && inventory.getItem(0).isEmpty()) {
                var inserted = storage.getSlot(0).insert(resource, maxAmount, transaction);
                if(inserted == 1) {
                    prevAngle = angle = top ? 0 : 16;
                    notifyUpdate();
                }
                return inserted;
            }
            return 0;
        }

        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            if(top && angle > 0)
                return 0;
            if(!top && angle < 16)
                return 0;
            var extracted = storage.getSlot(0).extract(resource, maxAmount, transaction);
            if(extracted > 0) {
                notifyUpdate();
            }
            return extracted;
        }

        @Override
        public @NotNull Iterator<StorageView<ItemVariant>> iterator() {
            return storage.iterator();
        }
    }
}
