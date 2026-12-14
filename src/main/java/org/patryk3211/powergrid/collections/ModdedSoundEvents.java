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
package org.patryk3211.powergrid.collections;
import net.minecraft.sounds.SoundEvents;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.patryk3211.powergrid.PowerGrid;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * Local sound entry registry. Create's SoundEntryBuilder was removed in Create-Fly, so
 * PowerGrid keeps its own small equivalent.
 */
public class ModdedSoundEvents {
    public static final Map<Identifier, SoundEntry> ALL = new HashMap<>();

    public static final SoundEntry

    LV_SWITCH_CLICK = create("lv_switch_click").subtitle("Switch clicks")
            .playExisting(net.minecraft.sounds.SoundEvents.LEVER_CLICK)
            .category(SoundSource.BLOCKS)
            .build(),

    MV_SWITCH_CLICK = create("mv_switch_click").subtitle("Switch clicks")
            .playExisting(net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE)
            .category(SoundSource.BLOCKS)
            .build(),

    HV_SWITCH_CONNECT = create("hv_switch_connect").subtitle("Switch connected")
            .playExisting(com.zurrtum.create.AllSoundEvents.CONTRAPTION_DISASSEMBLE::getMainEvent, .5f, .75f)
            .category(SoundSource.BLOCKS)
            .build(),

    HV_SWITCH_DISCONNECT = create("hv_switch_disconnect").subtitle("Switch disconnected")
            .playExisting(com.zurrtum.create.AllSoundEvents.CONTRAPTION_ASSEMBLE::getMainEvent, .5f, .75f)
            .category(SoundSource.BLOCKS)
            .build(),

    CONTACTOR_ON = create("contactor_on").subtitle("Contactor connects")
            .category(SoundSource.BLOCKS)
            .build(),

    CONTACTOR_OFF = create("contactor_off").subtitle("Contactor disconnects")
            .category(SoundSource.BLOCKS)
            .build(),

    BREAKER_ON = create("breaker_on").subtitle("Breaker connects")
            .playExisting(CONTACTOR_ON::getMainEvent, 1, 1)
            .category(SoundSource.BLOCKS)
            .build(),

    BREAKER_OFF = create("breaker_off").subtitle("Breaker disconnects")
            .playExisting(CONTACTOR_OFF::getMainEvent, 1, 1)
            .build(),

    WIRE_CUT = create("wire_cut").subtitle("Wire cut")
            .playExisting(net.minecraft.sounds.SoundEvents.SHEEP_SHEAR, 0.75f, 1.25f)
            .category(SoundSource.BLOCKS)
            .build(),

    MAGNETIZING = create("magnetizing").subtitle("Magnetizing")
            .addVariant("magnetizing")
            .category(SoundSource.BLOCKS)
            .build(),

    ELECTROZAPPER_SHOOT = create("electrozapper_shoot").subtitle("Electro-Zapper bzzzts")
            .category(SoundSource.PLAYERS)
            .build(),

    UI_CLICK = create("ui.click").noSubtitle()
            .playExisting(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK)
            .build(),

    UI_COMPONENT_ROTATE = create("ui.component_rotate").noSubtitle()
            .playExisting(net.minecraft.sounds.SoundEvents.ITEM_FRAME_ROTATE_ITEM, 0.75f, 0.75f)
            .build(),

    UI_PLACE_TRACE = create("ui.place_trace").noSubtitle()
            .playExisting(net.minecraft.sounds.SoundEvents.METAL_PLACE, 0.75f, 1.75f)
            .build(),

    UI_DELETE_AREA = create("ui.delete_area").noSubtitle()
            .playExisting(net.minecraft.sounds.SoundEvents.ITEM_FRAME_REMOVE_ITEM, 0.5f, 1.0f)
            .build(),

    UI_PLACE_COMPONENT = create("ui.place_component").noSubtitle()
            .playExisting(net.minecraft.sounds.SoundEvents.ITEM_FRAME_ADD_ITEM, 0.5f, 1.0f)
            .build(),

    UI_FAIL = create("ui.action.fail").noSubtitle()
            .playExisting(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BASS.value(), 1.0f, 0.5f)
            .build(),

    UI_SELECT_COMPONENT = create("ui.select_component").noSubtitle()
            .playExisting(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 1.0f)
            .build(),

    RELAY_CLICK = create("relay_click").subtitle("Relay clicks")
            .playExisting(net.minecraft.sounds.SoundEvents.LEVER_CLICK)
            .category(SoundSource.BLOCKS)
            .build(),

    COMPONENT_EXPLODE = create("component_explode").subtitle("Component pops")
            .playExisting(net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_BLAST, 0.25f, 2.0f)
            .category(SoundSource.BLOCKS)
            .build(),

    FUSE_POPS = create("fuse_pops").subtitle("Fuse pops")
            .playExisting(net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_BLAST, 0.5f, 1.6f)
            .category(SoundSource.BLOCKS)
            .build(),

    THYRATRON_FIRE = create("thyratron_fire").subtitle("Thyratron fires")
            .playExisting(net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_BLAST, 0.35f, 1.85f)
            .category(SoundSource.BLOCKS)
            .build(),

    MICROSWITCH_ON = create("uswitch_on").subtitle("Switch clicks")
            .playExisting(net.minecraft.sounds.SoundEvents.WOODEN_BUTTON_CLICK_ON, 1.0f, 2.0f)
            .category(SoundSource.BLOCKS)
            .build(),

    MICROSWITCH_OFF = create("uswitch_off").subtitle("Switch clicks")
            .playExisting(net.minecraft.sounds.SoundEvents.WOODEN_BUTTON_CLICK_OFF, 1.0f, 2.0f)
            .category(SoundSource.BLOCKS)
            .build(),

    MICROBUTTON_ON = create("ubutton_on").subtitle("Button clicks")
            .playExisting(net.minecraft.sounds.SoundEvents.WOODEN_BUTTON_CLICK_ON, 0.75f, 2.0f)
            .category(SoundSource.BLOCKS)
            .build(),

    MICROBUTTON_OFF = create("ubutton_off").subtitle("Button clicks")
            .playExisting(net.minecraft.sounds.SoundEvents.WOODEN_BUTTON_CLICK_OFF, 0.75f, 2.0f)
            .category(SoundSource.BLOCKS)
            .build(),

    TRANSFORMER_HUM = create("transformer").subtitle("Transformer hum")
            .category(SoundSource.BLOCKS)
            .build(),

    THYRATRON_HUM = create("thyratron_hum").subtitle("Thyratron hums")
            .category(SoundSource.BLOCKS)
            .build(),

    SPARK = create("spark").subtitle("Electric arc")
            .category(SoundSource.BLOCKS)
            .build(),

    GENERATOR = create("generator").subtitle("Generator spinning")
            .category(SoundSource.BLOCKS)
            .build(),

    ALARM_BELL = create("alarm_bell").subtitle("Alarm bell rings")
            .category(SoundSource.BLOCKS)
            .build(),

    ALARM_BELL_END = create("alarm_bell_end").noSubtitle()
            .category(SoundSource.BLOCKS)
            .build(),

    FUSE_INSTALL = create("fuse_install").subtitle("Fuse installed")
            .playExisting(net.minecraft.sounds.SoundEvents.ITEM_FRAME_ADD_ITEM, 0.8f, 0.7f)
            .category(SoundSource.BLOCKS)
            .build(),

    WIRE_BURNED = create("wire_burned").subtitle("Wire burned")
            .playExisting(net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH, 0.2f, 2.0f)
            .category(SoundSource.NEUTRAL)
            .build(),

    BOOSTING = create("boosting").subtitle("Boosting noises")
            .addVariant("boosting_1")
            .category(SoundSource.BLOCKS)
            .build();

    private static SoundEntryBuilder create(String name) {
        return create(PowerGrid.asResource(name));
    }

    public static SoundEntryBuilder create(Identifier id) {
        return new SoundEntryBuilder(id);
    }

    public static void prepare() {
        for (SoundEntry entry : ALL.values()) {
            entry.prepare();
        }
    }

    public static void provideLang(BiConsumer<String, String> consumer) {
        for (SoundEntry entry : ALL.values()) {
            if (entry.hasSubtitle()) {
                consumer.accept(entry.getSubtitleKey(), entry.getSubtitle());
            }
        }
    }

    public static DataProvider provider(PackOutput output) {
        return new SoundEntryProvider(output);
    }

    public record SoundRef(SoundEvent event, float volume, float pitch) {
    }

    public static class SoundEntry {
        private final Identifier id;
        private final SoundSource category;
        private final String subtitle;
        private final List<SoundRef> refs = new ArrayList<>();
        private final List<Identifier> variants = new ArrayList<>();
        private SoundEvent mainEvent;
        private boolean prepared;

        public SoundEntry(Identifier id, SoundSource category, String subtitle) {
            this.id = id;
            this.category = category;
            this.subtitle = subtitle;
            this.mainEvent = SoundEvent.createVariableRangeEvent(id);
        }

        public Identifier getId() {
            return id;
        }

        public SoundEvent getMainEvent() {
            return mainEvent;
        }

        public boolean hasSubtitle() {
            return subtitle != null;
        }

        public String getSubtitleKey() {
            return "subtitles." + id.getNamespace() + "." + id.getPath();
        }

        public String getSubtitle() {
            return subtitle == null ? "" : subtitle;
        }

        public void addVariant(Identifier variantId) {
            variants.add(variantId);
        }

        public void addRef(SoundRef ref) {
            refs.add(ref);
            if (refs.size() == 1) {
                mainEvent = ref.event();
            }
        }

        public void prepare() {
            if (prepared) {
                return;
            }
            prepared = true;
            Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
            for (Identifier variant : variants) {
                Registry.register(BuiltInRegistries.SOUND_EVENT, variant, SoundEvent.createVariableRangeEvent(variant));
            }
        }

        public void register() {
            prepare();
        }

        public void playOnServer(Level level, Vec3i pos) {
            playOnServer(level, pos, 1, 1);
        }

        public void playOnServer(Level level, Vec3i pos, float volume, float pitch) {
            playAt(level, pos, volume, pitch, true);
        }

        public void playAt(Level level, Vec3i pos, float volume, float pitch, boolean fade) {
            playAt(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, volume, pitch, fade);
        }

        public void playAt(Level level, double x, double y, double z, float volume, float pitch, boolean fade) {
            level.playSound(null, x, y, z, mainEvent, category, volume, pitch);
        }

        public void playAt(Level level, Vec3 pos, float volume, float pitch, boolean fade) {
            playAt(level, pos.x, pos.y, pos.z, volume, pitch, fade);
        }

        public void play(Level level, Player player, Vec3i pos) {
            play(level, player, pos, 1, 1);
        }

        public void play(Level level, Player player, Vec3i pos, float volume, float pitch) {
            level.playSound(player, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, mainEvent, category, volume, pitch);
        }

        public void play(Level level, Player player, Vec3 pos, float volume, float pitch) {
            level.playSound(player, pos.x, pos.y, pos.z, mainEvent, category, volume, pitch);
        }

        public void playFrom(Entity entity) {
            playFrom(entity, 1, 1);
        }

        public void playFrom(Entity entity, float volume, float pitch) {
            entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), mainEvent, category, volume, pitch);
        }

        public void write(JsonObject json) {
            JsonObject entry = new JsonObject();
            if (hasSubtitle()) {
                entry.addProperty("subtitle", getSubtitleKey());
            }
            JsonArray sounds = new JsonArray();
            if (refs.isEmpty()) {
                JsonObject sound = new JsonObject();
                sound.addProperty("name", id.toString());
                sounds.add(sound);
                for (Identifier variant : variants) {
                    JsonObject v = new JsonObject();
                    v.addProperty("name", variant.toString());
                    sounds.add(v);
                }
            } else {
                for (SoundRef ref : refs) {
                    JsonObject sound = new JsonObject();
                    sound.addProperty("name", ref.event().location().toString());
                    if (ref.volume() != 1) {
                        sound.addProperty("volume", ref.volume());
                    }
                    if (ref.pitch() != 1) {
                        sound.addProperty("pitch", ref.pitch());
                    }
                    sounds.add(sound);
                }
            }
            entry.add("sounds", sounds);
            json.add(id.toString(), entry);
        }
    }

    public static class SoundEntryBuilder {
        private final Identifier id;
        private String subtitle;
        private SoundSource category = SoundSource.MASTER;
        private final List<Identifier> variants = new ArrayList<>();
        private final List<SoundRef> refs = new ArrayList<>();

        public SoundEntryBuilder(Identifier id) {
            this.id = id;
        }

        public SoundEntryBuilder subtitle(String subtitle) {
            this.subtitle = subtitle;
            return this;
        }

        public SoundEntryBuilder noSubtitle() {
            this.subtitle = null;
            return this;
        }

        public SoundEntryBuilder category(SoundSource category) {
            this.category = category;
            return this;
        }

        public SoundEntryBuilder addVariant(String name) {
            return addVariant(PowerGrid.asResource(name));
        }

        public SoundEntryBuilder addVariant(Identifier variantId) {
            variants.add(variantId);
            return this;
        }

        public SoundEntryBuilder playExisting(SoundEvent event) {
            return playExisting(event, 1, 1);
        }

        public SoundEntryBuilder playExisting(Holder<SoundEvent> event) {
            return playExisting(event.value(), 1, 1);
        }

        public SoundEntryBuilder playExisting(Supplier<SoundEvent> event, float volume, float pitch) {
            return playExisting(event.get(), volume, pitch);
        }

        public SoundEntryBuilder playExisting(SoundEvent event, float volume, float pitch) {
            refs.add(new SoundRef(event, volume, pitch));
            return this;
        }

        public SoundEntry build() {
            SoundEntry entry = new SoundEntry(id, category, subtitle);
            variants.forEach(entry::addVariant);
            refs.forEach(entry::addRef);
            entry.prepare();
            ALL.put(id, entry);
            return entry;
        }
    }

    private static class SoundEntryProvider implements DataProvider {
        private final PackOutput output;

        public SoundEntryProvider(PackOutput output) {
            this.output = output;
        }

        @NotNull
        @Override
        public CompletableFuture<?> run(@NotNull CachedOutput cache) {
            return generate(output.getOutputFolder(), cache);
        }

        @NotNull
        @Override
        public String getName() {
            return "Power Grid's Custom Sounds";
        }

        public CompletableFuture<?> generate(Path path, CachedOutput cache) {
            path = path.resolve("assets/powergrid");
            JsonObject json = new JsonObject();
            ALL.entrySet()
                    .stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> entry.getValue().write(json));
            return DataProvider.saveStable(cache, json, path.resolve("sounds.json"));
        }
    }
}
