# PowerGrid 26.2 port status

## Base

- Started from `origin/architectury-1.21.1/dev` (commit `0938be06`), local branch `architectury-26.2/dev`.
- The 1.21.1 branch was a NeoForge-only build (`enabled_platforms=neoforge`); this port targets Fabric because that is the only platform with a Create build for 26.2.

## Toolchain / dependency versions

| Component | Version |
| --- | --- |
| Minecraft | 26.2 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.161.0+26.2 |
| Create | Create-Fly `26.2-rc-2-6.0.9-1` (`maven.modrinth:create-fly`) |
| Fabric Loom | 1.19.7 (`net.fabricmc.fabric-loom`, no-remap mode) |
| Gradle wrapper | 9.8.2 |
| JDK | 25 |
| MixinExtras | 0.5.4 |
| JEI (compile only, compat removed) | 30.15.0.115 |
| REI (compile API + dev-client runtime) | 26.2.821 |

Notes:

- Parchment does not publish mappings for 26.2, so no Parchment layer is used.
- 26.2 is unobfuscated and has no intermediary mappings, so the build uses Fabric Loom in no-remap mode with no mappings dependency. The access widener header is therefore `official`.
- Create-Fly relocates Create, Ponder, Flywheel and catnip into `com.zurrtum.create[.client]`. Registrate is not shipped by Create-Fly.

## Platforms

- **Fabric**: the only viable platform. Create 6.0.9 for 26.2 is only published as Create-Fly for Fabric.
- **NeoForge**: blocked. `maven.createmod.net` has no `create-26.2` artifact and Create-Fly is Fabric-only. There is also no 26.2 Registrate, Ponder, Flywheel or Sable/Simulated build.

## Architectury removal

- The Architectury Loom plugin, the Architectury Gradle plugin and the Architectury API dependency were removed. The build is plain Fabric Loom 1.19.7.
- `common/` and `fabric/` were merged into a single `src/main` module and the `forge` module was deleted. `native` remains a separate subproject.
- `@ExpectPlatform` methods now delegate directly to the merged Fabric implementation classes, or were implemented locally where no Fabric implementation existed.
- Architectury `DeferredRegister`/`RegistrySupplier`, `EnvExecutor`/`Env` and the extended-menu helper were replaced by small local Fabric-backed helpers in the mod (`utility/registries`, `utility/EnvExecutor`, `utility/MenuCompat`).
- Architectury events were replaced by Fabric API events (`ServerTickEvents`, `ServerLevelEvents`, `ServerLifecycleEvents`, `ServerPlayConnectionEvents`, `ServerEntityLevelChangeEvents`, `UseBlockCallback`, `CommandRegistrationCallback`).
- `architectury.common.json` and the Architectury entries in `fabric.mod.json`/Gradle metadata were removed.

## What was done

- Toolchain moved to Gradle 9.8.2, JDK 25, Loom 1.17.495, Java 25 release level and the 26.2 Fabric dependency set.
- All Create/Ponder/Flywheel/catnip imports relocated to the Create-Fly packages.
- A small Mojang-mapped Registrate compatibility layer lives under `src/main/java/com/tterrag/registrate` (entries, builders, nullness annotations, provider types). Entries register immediately against `BuiltInRegistries`.
- Bulk 26.2 API renames: `ResourceLocation` -> `Identifier`, `GuiGraphics` -> `GuiGraphicsExtractor`, `RenderType` -> `rendertype.RenderType`, `DirectionProperty` -> `EnumProperty<Direction>`, `MultiBufferSource` -> `SubmitNodeCollector`, `LightTexture` -> `LightCoordsUtil`, `ClickType` -> `ContainerInput`, `InteractionResultHolder`/`ItemInteractionResult` -> `InteractionResult`, `Level.isClientSide` -> `isClientSide()`, `level.random` -> `getRandom()`, `registryOrThrow` -> `lookupOrThrow`, advancement `critereon` -> `predicates`/`triggers`, `CompoundTag` getters -> `Optional`-returning API, block entity `read`/`write` -> `ValueInput`/`ValueOutput`, `NbtUtils` block position helpers -> local `NbtCompat`.
- Item classes were re-based on `Item` (26.2 removed `DiggerItem`, `SwordItem`, `ArmorItem` and `Tier`): `DrillItem`, `SawItem`, `ElectroBatonItem`, `PGToolMaterials` (now `ToolMaterial` constants), portable battery item/block item.
- Renderers were moved onto a local `OldStyleBlockEntityRenderer` compatibility base that runs the 1.21.1 render body during 26.2 render-state extraction and submits the recorded geometry afterwards. The wire, hanging-wire, cord and string-light-cord entity renderers are ported to the native 26.2 extract/submit pipeline instead.
- Unit tests are re-enabled and pass (76 tests). Fixes: test-side config bootstrap, conductance updates for grounded wires, a null guard for generator field strength, electron tube reported current refreshed after solve.
- `gradlew runServer` starts and ticks. The remaining dedicated-server crash was `PonderLevel` (a client-only Create class) being loaded from `GlobalElectricNetworks` before the side check; the check now happens inside the client-only path.

## Stubbed / removed

- Ponder content and registration: restored. Create-Fly 26.2 ships the Ponder API, so the plugin, tags, shared text, instructions and all scenes were ported and the 79 schematic structures were restored from 1.21.1.
- Networking: the custom payload channel is now registered through the Fabric networking API (`PayloadTypeRegistry`/`ServerPlayNetworking`/`ClientPlayNetworking`) instead of the removed Catnip packet registry.
- Advancement triggers: ported to 26.2 `SimpleCriterionTrigger`; the `powergrid:*_builtin` trigger types are registered from `PowerGridTriggers` at mod init, because they must exist before datapack advancements are parsed.
- The acid fluid is a plain `WaterFluid` subclass registered directly; the acid bucket item was restored.
- Config classes now use Create's `ConfigBase`/`Builder` instead of NeoForge `ModConfigSpec`. The JSON config files are written by Create's config system; only the platform hook is empty.
- GUI helpers (`GuiCompat.blit`, `GuiGraphicsExtractor` text calls, JOML matrix stacks) are adapted; several screens are still minimal (for example `EnergyMeterScreen` only has the dial-angle helper, no widgets).
- Data generation: removed (the generated resources are committed). No 26.2 model provider exists in the repo.
- Item renderer framework: Create's `CustomRenderedItemModelRenderer` no longer exists. The PowerGrid item renderers now use a local 26.2 `ItemModel` (`OverlayItemModel`) that renders the base model plus animated partial-model overlays.
- JEI and REI compat: Create-Fly has no JEI/REI integration classes, so both integrations are implemented locally against the JEI and REI APIs (see the parity table).
- Custom particles: `MagnetizationParticle` and `SparkParticle` are ported to 26.2 `SingleQuadParticle`; `ZapParticle` has its own `ParticleGroup`/`ZapRenderState` registered through a `ParticleEngine` mixin.
- Sable/Simulated integration: local no-op stubs (`compat/sable`). The sub-level projection/pose code path is kept in the cord renderer, so it works once a real Sable implementation replaces the stub. There is no Sable build for 26.2.
- Block entity renderers: all 28 renderer registrations from 1.21.1 are restored. The renderer bodies run through `OldStyleBlockEntityRenderer`, which executes the 1.21.1 `renderSafe` body during render-state extraction and replays the recorded vertices through `SubmitNodeCollector`. The wire, hanging-wire, cord and string-light-cord entity renderers and the zap projectile renderer are ported to the native extract/submit pipeline.
- Create goggle overlay: Create 26.2 reads goggle information from a `TooltipBehaviour`, so `PowerGridTooltipBehaviour` is registered on the client for every PowerGrid block entity implementing `IHaveGoggleInformation`.
- `ModdedRenderLayers` custom render types are mapped to vanilla render types.

## Parity with 1.21.1 (closing table)

| Feature | 1.21.1 | 26.2 status |
| --- | --- | --- |
| Block entity renderers (28) | Registered per block entity | **Restored** |
| Entity renderers (wire, hanging wire, cord, string light) | Native entity renderers | **Restored** natively |
| Zap projectile renderer | Custom entity renderer | **Restored** |
| Split cord plugs / connector segments | Plug models at both ends | **Restored** |
| Sable sub-level transforms | Sable companion poses | **Code path restored** against the stub; there is no Sable build for 26.2 |
| Simulated compat (redstone sensors, SimulatedBridge) | Simulated integration | **Missing**: there is no Simulated build for 26.2 |
| Item renderers (6) | Create custom item renderers | **Restored** with `OverlayItemModel` |
| Custom particles (magnetization, spark, zap) | Custom particles | **Restored** |
| Ponder content, tags, structures | Ponder plugin + scenes | **Restored** |
| JEI categories | Create JEI integration | **Restored** for magnetizing, boost, circuit design and circuit assembly; the animated magnet/arm decorations are static icons |
| REI categories | Create REI integration | **Restored** for magnetizing, boost, circuit design and circuit assembly, implemented directly on REI's `Display`/`DisplayCategory` API (see the REI note below) |
| Config | NeoForge `ModConfigSpec` | **Restored** via Create `ConfigBase` |
| Data pack | 1.21.1-era generated data | **Migrated** to 26.2 formats |
| Custom recipe types + magnetizing behaviour | Magnetizing, boost | **Restored** |
| GUI screens | Custom screens | **Restored**: `EnergyMeterScreen`, `PunchCardScreen` and `CircuitDesignTableEditScreen` are ported to `GuiGraphicsExtractor` |
| Portable battery armor layer | `BatteryArmorLayer` | **Restored** as a `HumanoidArmorLayer` mixin that submits the worn battery item model |
| Wire preview | `WirePreview` | **Restored** on `LevelRenderEvents.COLLECT_SUBMITS` (block path, hanging wire and cord curve previews), with `PlacementOverlay` restored for the distance/requirement HUD text |
| String light cord recipe | `StringLightCordRecipe` | **Restored** (`crafting_special_string_light_cord` serializer + recipe data) |
| Component baked models | `ComponentModels` | **Restored through the block entity renderer**: component item models, copper trace quads and pad quads are emitted for each placed component with orientation. |
| Config command | `ConfigCommand` | **Restored** (`/powergrid reset_configs` and `ignore_configs` against Create `ConfigBase`) |
| Datagen providers (recipes, tags, models) | Generated resources | **Intentionally removed**; the generated resources are committed |
| Mixins for removed systems (BeltDeployer, RecipeApplier, SoundEntryBuilder, RenderBuffers, Sable, Simulated) | Platform mixins | **Not needed / missing** with the removed systems |

REI note: REI 26.2 (`RoughlyEnoughItems-api-fabric`/`RoughlyEnoughItems-fabric` 26.2.821) is now a real dependency instead of a blocked one: the API is compile-only, the full mod is a dev-client runtime dependency, and `me.shedaniel.cloth:basic-math` (the `me.shedaniel.math` classes) and `dev.architectury:architectury-fabric` are compile-only additions. Create-Fly 26.2 no longer ships Create's REI integration classes (`CreateRecipeCategory`, `CreateDisplay`, `AnimatedKinetics`, `ItemIcon`, `WidgetUtil`), so the categories are written from scratch in `compat/rei`: `MagnetizingCategory`, `BoostCategory`, `CircuitDesignCategory` and `CircuitAssemblyCategory` implement REI's `DisplayCategory`, with `PowerGridREICommon` registering the recipe-backed displays through REI's server display registry (REI syncs them to the client) and `PowerGridREI` registering the categories, workstations and the informational circuit displays. The animated magnet/mechanical-arm decorations are static item icons, like the JEI categories.
## Remaining 1.21.1 files (closing audit)

Every file of the 1.21.1 `src/main/java` tree that has no same-named counterpart is accounted for:

| Group | Files | Status |
| --- | --- | --- |
| Datagen providers | `data/*TagProvider`, `data/recipes/*`, `data/FluidConstants`, `utility/DataProviderUtility` | Intentionally removed - the generated resources are committed and no 26.2 model provider exists |
| Item renderers | `equipment/*ItemRenderer`, `equipment/BoostingChipRenderer`, `equipment/portablebattery/BatteryArmorLayer` | Restored in equivalent form: `OverlayItemModel` for the item models and a `HumanoidArmorLayer` mixin for the worn battery |
| Component baked models | `circuits/components/ComponentModels` | Restored in equivalent form inside `CircuitBoardRenderer` |
| JEI/REI decoration animations | `compat/jei/AnimatedMagnet`, `AnimatedMechanicalArm`, `compat/rei/AnimatedMagnet`, `AnimatedMechanicalArm` | Create's `AnimatedKinetics`/`ItemIcon` do not exist in Create-Fly 26.2; the JEI and REI categories use static icons |
| Magnetizing recipe type info | `electricity/electromagnet/recipe/TypeInfo` | Replaced by `MagnetizingRecipe.TYPE` |
| Sable compat | `compat/sable/SableProxyImpl`, `compat/sable/fan/ElectricFanPropellerBlockEntity`, `mixin/sable/SubLevelAssemblerMixin` | Blocked: no Sable build for 26.2; local stubs live in `compat/sable` |
| Simulated compat | `compat/simulated/*`, `mixin/simulated/GimbalSensorScrollMixin` | Blocked: no Simulated build for 26.2 |
| Create internals mixins | `mixin/BeltDeployerMixin`, `mixin/RecipeApplierMixin` | Replaced by `utility/RecipeNbtTransfer` |
| Render/sound mixins | `mixin/client/RenderBuffersMixin`, `mixin/SoundEntryBuilderMixin` | Not needed: render types come from Create's 26.2 pipelines and sounds use Fabric registration |

This table is final: no 1.21.1 source file is unaccounted for.
## Build result

`gradlew build` passes on the Fabric-only branch, with the unit test task and access widener validation enabled.

Runtime checks:

- Dev server boots with the migrated data pack (`Done (0.7s)!`), no datapack parse errors.
- Dev client loads a world with all 28 block entity renderers and the ported entity renderers registered, with no renderer exceptions.
- Ponder registers its scenes and tags on the client without errors (`Registering Ponder Scenes took 234.7 ms`).
- Screenshots from the smoke tests: `run/screenshots/parity-client-1.png`, `parity-client-2.png` and `parity-client-3.png` (the run directory is not committed).

Known shortcuts that keep the build green:

- FE/energy interop is stubbed (`DeviceConnectorBlockImpl`, `BridgeElectricBehaviourImpl`).
- Sable/Simulated integration is a local no-op stub.
- The native solver binary is built by the `native` subproject, but this machine has no MinGW CMake toolchain, so dev runs fall back to the Java solver (logged at startup). Dev run configs put the native build output on `java.library.path` for machines that can build it.

Main remaining categories:

- Remaining Create API changes: behaviours (`ValueInput`/`ValueOutput`, `BlockEntityBehaviour<?>`, `ServerScrollValueBehaviour` split), recipe API (`ProcessingRecipeParams`, `StandardProcessingRecipe`, `IAssemblyRecipe`), item/tool helpers.
- Entity/block entity logic still using removed helpers (`serverLevel`, `kill`, `hurt` final, `LerpedFloat` NBT helpers, `CompoundTag` optional getters, `ValueInput`/`ValueOutput` list/child handling).


## Resources

- Item definitions `assets/powergrid/items/*.json` (118) and blockstates (77) are committed under `src/main/generated`; `processResources` pulls that directory in.
- `sounds.json` lives in `src/main/generated/assets/powergrid/sounds.json`. It is no longer generated by datagen, so it is maintained by hand; the `spark`, `boosting` and `thyratron_fire` entries were re-added.
- Missing texture references fixed in the servo/electric motor/constant speed motor/gauge item models and the generator clutch, ceiling tile solar panel models (`#missing` and absent `particle` keys).
- Dev client load after the fixes: no resource warnings (previously 9 missing model textures and 4 missing sound events).
- Data pack contents (recipes, loot tables, tags, advancements) were migrated to the 26.2 directory layout (singular `recipe`/`advancement`/`loot_table`, singular tag folders) and JSON schemas (item stack `id`, Create recipe fields, fluid ingredients, loot `copy_custom_data`).

## Needs manual checking

- In-game rendering: the renderer registration and the render pipeline were smoke-tested in a dev client; a curated machine setup (machines placed, wires connected, items in hand, GUI open) is still worth a manual pass.
- Create-Fly API coverage for the remaining content classes.
- Registrate compatibility layer behaviour at runtime (registration order, creative tabs, custom registries).
- Fluid registration and the portable battery armor behaviour.

## Top error files (round baseline, 902 errors)

| Errors | File |
| ---: | --- |
| 19 | circuits/editor/CircuitDesignTableEditScreen.java |
| 18 | kinetics/plotter/PlotterBlockEntity.java |
| 18 | utility/PlacementOverlay.java |
| 10 | circuits/components/ComponentModels.java |
| 10 | electricity/light/bulb/LightBulbState.java |
| 8 | collections/ModIcons.java |
| 8 | circuits/components/ThyratronComponent.java |
| 8 | circuits/circuitboard/CircuitBoardBlock.java |
| 8 | circuits/components/ElectronTubeComponent.java |
| 8 | equipment/zapper/ZapProjectileEntity.java |
| 8 | electricity/wire/powercord/CordItem.java |
| 8 | kinetics/generator/winding/WindingBlock.java |
| 6 | electricity/wire/powercord/CordEntity.java |
| 6 | electricity/wire/BaseWireEntity.java |
| 6 | electricity/wire/HangingWireEntity.java |

## Pattern histogram (round baseline, 916 errors)

| Count | Pattern |
| ---: | --- |
| 22 | incompatible types: PoseStack -> Pose (.renderInto(ms, ...)) |
| 22 | cannot find symbol: variable TRACE_PADDING |
| 10 | cannot find symbol: method read |
| 7 | cannot find symbol: method playFeedbackSound |
| 6 | method cannot be applied: PlacementOffset.placeInWorld |
| 6 | random has protected access in Level |
| 6 | cannot find symbol: variable net |
| 6 | cannot find symbol: method fromDelta |
| 6 | abstract: does not override |
| 6 | cannot find symbol: InteractionResult.SUCCESS_* |

After the pattern rounds (`.renderInto(ms.last(), ...)`, restored `TRACE_PADDING`, `playFeedbackSound` on the compat behaviour, `DirectionCompat.fromDelta`, `this.net.minecraft` repair, `max` field, `Level.random` -> `getRandom()`, `InteractionResult.SUCCESS_NO_ITEM_USED` -> `SUCCESS`, prefixed `Vec3.atCenterOf` repairs): **772 errors**. The remaining patterns are all 10 or fewer occurrences and mostly one-offs.
