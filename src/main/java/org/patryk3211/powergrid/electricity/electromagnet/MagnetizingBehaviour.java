package org.patryk3211.powergrid.electricity.electromagnet;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.zurrtum.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.zurrtum.create.content.kinetics.belt.transport.TransportedItemStack;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.patryk3211.powergrid.collections.ModdedSoundEvents;

import java.util.List;

/**
 * Adapted from Create's PressingBehaviour.
 */
public class MagnetizingBehaviour extends BeltProcessingBehaviour {
    public static final int CYCLE = 240;
    public static final int COLLAPSE_TIME = 220;
    public static final int ENTITY_SCAN = 10;

    public final Specifics specifics;

    public interface Specifics {
        boolean tryProcessOnBelt(TransportedItemStack input, List<ItemStack> outputList, boolean simulate);

        boolean tryProcessInWorld(ItemEntity itemEntity, boolean simulate);

        void onMagnetizationComplete();

        float getFieldStrength();
    }

    public Mode mode;
    public int prevRunningTicks;
    public int runningTicks;
    public boolean running;
    private int entityScanCooldown;
    public Vec3 target;

    public <T extends SmartBlockEntity & Specifics> MagnetizingBehaviour(T be) {
        super(be);
        this.specifics = be;
        whenItemEnters((s, i) -> BeltMagnetizingCallbacks.onItemReceived(s, i, this));
        whileItemHeld((s, i) -> BeltMagnetizingCallbacks.whenItemHeld(s, i, this));
        mode = Mode.WORLD;
    }

    public void start(Mode mode, Vec3 target) {
        this.mode = mode;
        running = true;
        prevRunningTicks = 0;
        runningTicks = 0;
        this.target = target;
        blockEntity.sendData();
    }

    public void updateTarget(Vec3 target) {
        this.target = target;
    }

    @Override
    public void read(ValueInput input, boolean clientPacket) {
        super.read(input, clientPacket);
        running = input.getBooleanOr("Running", false);
        mode = Mode.values()[input.getIntOr("Mode", 0)];
        prevRunningTicks = runningTicks = input.getIntOr("Ticks", 0);
        target = input.child("Target")
                .map(tag -> new Vec3(tag.getFloatOr("X", 0), tag.getFloatOr("Y", 0), tag.getFloatOr("Z", 0)))
                .orElse(null);
    }

    @Override
    public void write(ValueOutput output, boolean clientPacket) {
        super.write(output, clientPacket);
        output.putBoolean("Running", running);
        output.putInt("Mode", mode.ordinal());
        output.putInt("Ticks", runningTicks);
        if (target != null) {
            var tag = output.child("Target");
            tag.putFloat("X", (float) target.x);
            tag.putFloat("Y", (float) target.y);
            tag.putFloat("Z", (float) target.z);
        }
    }

    @Override
    public void tick() {
        super.tick();

        var world = getLevel();
        var pos = getPos();

        if (!running || world == null) {
            if (world != null && (!world.isClientSide() || blockEntity.isVirtual())) {
                if (specifics.getFieldStrength() == 0)
                    return;
                if (entityScanCooldown > 0)
                    entityScanCooldown--;
                if (entityScanCooldown <= 0) {
                    entityScanCooldown = ENTITY_SCAN;

                    if (BlockEntityBehaviour.get(world, pos.below(2), TransportedItemStackHandlerBehaviour.TYPE) != null)
                        return;

                    for (var itemEntity : world.getEntitiesOfClass(ItemEntity.class, new AABB(pos.below()).deflate(.125f))) {
                        if (!itemEntity.isAlive() || !itemEntity.onGround())
                            continue;
                        if (!specifics.tryProcessInWorld(itemEntity, true))
                            continue;
                        start(Mode.WORLD, itemEntity.position().add(0, 0.25f, 0));
                        return;
                    }
                }
            }
            return;
        }

        if (world.isClientSide() && runningTicks == -COLLAPSE_TIME) {
            prevRunningTicks = COLLAPSE_TIME;
            return;
        }

        if (world.isClientSide()) {
            var r = world.getRandom();

            var particleChance = specifics.getFieldStrength() / 8f;
            if (runningTicks < COLLAPSE_TIME - 10 && r.nextFloat() < particleChance) {
                var pos0 = Vec3.atCenterOf(pos).relative(Direction.DOWN, 1.1f);
                var pos1 = target != null ? target.relative(Direction.DOWN, -0.1f) : pos0.relative(Direction.DOWN, 1.0f);
                var particlePos = pos0.add(pos1.subtract(pos0).scale(r.nextFloat())).add(
                        (r.nextFloat() - 0.5f) * 0.2f,
                        (r.nextFloat() - 0.5f) * 0.2f,
                        (r.nextFloat() - 0.5f) * 0.2f
                );
                world.addParticle(new MagnetizationParticleData(pos), particlePos.x, particlePos.y, particlePos.z, 0, 0, 0);
            }
        }

        if (runningTicks == COLLAPSE_TIME && specifics.getFieldStrength() != 0) {
            if (mode == Mode.WORLD)
                applyInWorld();

            if (!world.isClientSide())
                blockEntity.sendData();
        }

        if ((!world.isClientSide() || blockEntity.isVirtual()) && runningTicks > CYCLE) {
            running = false;
            specifics.onMagnetizationComplete();
            blockEntity.sendData();
            return;
        }

        prevRunningTicks = runningTicks;
        runningTicks += getRunningTickSpeed();
        if (prevRunningTicks < COLLAPSE_TIME && runningTicks >= COLLAPSE_TIME) {
            runningTicks = COLLAPSE_TIME;
            // Pause the ticks until a packet is received
            if (world.isClientSide() && !blockEntity.isVirtual())
                runningTicks = -COLLAPSE_TIME;
        }

        if (prevRunningTicks < COLLAPSE_TIME - 5 && runningTicks >= COLLAPSE_TIME - 5) {
            ModdedSoundEvents.MAGNETIZING.playOnServer(world, pos, 0.5f, 1);
        }

        if (running && specifics.getFieldStrength() == 0) {
            running = false;
            blockEntity.sendData();
        }
    }

    protected void applyInWorld() {
        var world = getLevel();
        var pos = getPos();
        var bb = new AABB(pos.below(1));
        if (world == null || world.isClientSide())
            return;

        for (var entity : world.getEntities(null, bb)) {
            if (!(entity instanceof ItemEntity itemEntity))
                continue;
            if (!entity.isAlive() || !entity.onGround())
                continue;

            entityScanCooldown = 0;
            if (specifics.tryProcessInWorld(itemEntity, false)) {
                target = itemEntity.position();
                blockEntity.sendData();
            }
            break;
        }
    }

    public int getRunningTickSpeed() {
        float speed = specifics.getFieldStrength();
        if (speed == 0)
            return 0;
        return Mth.lerpInt(Mth.clamp(Math.abs(speed) / 32f, 0, 1), 1, 60);
    }

    public enum Mode {
        WORLD, BELT
    }
}
