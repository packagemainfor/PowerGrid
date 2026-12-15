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
- Renderers were moved onto local `OldStyleEntityRenderer`/`OldStyleBlockEntityRenderer` compatibility bases (render-state extraction with a no-op submit). The wire, hanging-wire, cord and string-light-cord entity renderers are ported to the native 26.2 extract/submit pipeline instead.
- Unit tests are re-enabled and pass (76 tests). Fixes: test-side config bootstrap, conductance updates for grounded wires, a null guard for generator field strength, electron tube reported current refreshed after solve.
- `gradlew runServer` starts and ticks. The remaining dedicated-server crash was `PonderLevel` (a client-only Create class) being loaded from `GlobalElectricNetworks` before the side check; the check now happens inside the client-only path.

## Stubbed / removed

- Ponder content and registration: removed entirely (documentation-only).
- Networking: the custom payload channel is now registered through the Fabric networking API (`PayloadTypeRegistry`/`ServerPlayNetworking`/`ClientPlayNetworking`) instead of the removed Catnip packet registry.
- Advancement triggers: ported to 26.2 `SimpleCriterionTrigger`.
- The acid fluid is a plain `WaterFluid` subclass registered directly.
- Config classes now use Create's `ConfigBase`/`Builder` instead of NeoForge `ModConfigSpec`.
- GUI helpers (`GuiCompat.blit`, `GuiGraphicsExtractor` text calls, JOML matrix stacks) are adapted; screens are still being fixed.
- The custom packet channel is registered on Fabric (`PayloadTypeRegistry`, `ServerPlayNetworking`, `ClientPlayNetworking`).
- Data generation: removed (the generated resources are committed). No 26.2 model provider exists in the repo.
- Item renderer framework: removed (`CustomRenderedItemModelRenderer` no longer exists in Create-Fly).
- JEI and REI compat: removed (Create-Fly has no JEI/REI integration classes).
- Custom particles: reduced to particle types; the custom particle rendering classes are gone.
- Sable/Simulated integration: local no-op stubs (`compat/sable`).
- Most entity/block-entity renderer classes are still removed; the wire, hanging-wire, cord and string-light-cord renderers are ported (visual rendering for other blocks is still stubbed).
- Create goggle overlay: Create 26.2 reads goggle information from a `TooltipBehaviour`, so `PowerGridTooltipBehaviour` is registered on the client for every PowerGrid block entity implementing `IHaveGoggleInformation`.
- `ModdedRenderLayers` custom render types are mapped to vanilla render types.

## Build result

`gradlew build` passes on the Fabric-only branch, with the unit test task and access widener validation enabled.

Known shortcuts that keep the build green:

- FE/energy interop is stubbed (`DeviceConnectorBlockImpl`, `BridgeElectricBehaviourImpl`).
- Config registration is a no-op, so Create's config defaults are used.
- Sable/Simulated integration is a local no-op stub.
- Some client rendering paths were deleted rather than ported (see above).
- The native solver binary is built by the `native` subproject, but this machine has no MinGW CMake toolchain, so dev runs fall back to the Java solver (logged at startup). Dev run configs put the native build output on `java.library.path` for machines that can build it.

Main remaining categories:

- GUI screens/widgets: `GuiGraphicsExtractor` blit/text/size API changes.
- Remaining Create API changes: behaviours (`ValueInput`/`ValueOutput`, `BlockEntityBehaviour<?>`, `ServerScrollValueBehaviour` split), recipe API (`ProcessingRecipeParams`, `StandardProcessingRecipe`, `IAssemblyRecipe`), item/tool helpers.
- Entity/block entity logic still using removed helpers (`serverLevel`, `kill`, `hurt` final, `LerpedFloat` NBT helpers, `CompoundTag` optional getters, `ValueInput`/`ValueOutput` list/child handling).
- Ponder scenes and advancement criteria.

## Resources

- Item definitions `assets/powergrid/items/*.json` (118) and blockstates (77) are committed under `src/main/generated`; `processResources` pulls that directory in.
- `sounds.json` lives in `src/main/generated/assets/powergrid/sounds.json`. It is no longer generated by datagen, so it is maintained by hand; the `spark`, `boosting` and `thyratron_fire` entries were re-added.
- Missing texture references fixed in the servo/electric motor/constant speed motor/gauge item models and the generator clutch, ceiling tile solar panel models (`#missing` and absent `particle` keys).
- Dev client load after the fixes: no resource warnings (previously 9 missing model textures and 4 missing sound events).
- Data pack contents (recipes, loot tables, tags, advancements) are still the 1.21.1-era generated files and are not migrated yet.

## Needs manual checking

- In-game rendering: wire/cord rendering and the Create goggle overlay are verified in a dev client; most block entity and item rendering is still stubbed.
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
