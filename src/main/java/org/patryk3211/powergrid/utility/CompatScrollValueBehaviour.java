package org.patryk3211.powergrid.utility;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * Bridges the client ScrollValueBehaviour (rendering) with the server behaviour that holds the
 * value logic in Create 26.2.
 */
public abstract class CompatScrollValueBehaviour
        extends ScrollValueBehaviour<SmartBlockEntity, ServerScrollValueBehaviour> {
    protected int value;
    protected int max;

    public CompatScrollValueBehaviour(Component label, SmartBlockEntity be, ValueBoxTransform slot) {
        super(label, be, slot);
        if (behaviour == null) {
            // Create 26.2 splits the value logic into a server behaviour that block entities must add.
            be.attachBehaviourLate(new ServerScrollValueBehaviour(be));
            behaviour = be.getBehaviour(ServerScrollValueBehaviour.TYPE);
        }
    }

    public void setValue(int value) {
        this.value = value;
        behaviour.setValue(value);
    }

    public int getValue() {
        if (behaviour != null) {
            value = behaviour.getValue();
        }
        return value;
    }

    public void playFeedbackSound(Object source) {
    }

    public int getMax() {
        return behaviour.getMax();
    }

    public CompatScrollValueBehaviour between(int min, int max) {
        behaviour.between(min, max);
        return this;
    }

    public CompatScrollValueBehaviour withCallback(Consumer<Integer> callback) {
        behaviour.withCallback(callback);
        return this;
    }
}
