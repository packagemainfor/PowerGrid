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

import com.zurrtum.create.client.foundation.render.CreateRenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * Custom render types are mapped onto Create/vanilla render types. The 26.2 render pipeline
 * rewrite means these need to be re-created with RenderSetup/RenderPipeline.
 */
public class ModdedRenderLayers {
    public static RenderType getDebugLines() {
        return RenderTypes.lines();
    }

    public static RenderType getColor() {
        return RenderTypes.debugQuads();
    }

    public static RenderType getAdditiveCrt() {
        return CreateRenderTypes.additive();
    }

    public static RenderType getAdditiveColor() {
        return CreateRenderTypes.additive2();
    }

    public static RenderType getAdditive() {
        return CreateRenderTypes.additive();
    }

    @SuppressWarnings("EmptyMethod")
    public static void register() { /* Initialize static fields. */ }
}
