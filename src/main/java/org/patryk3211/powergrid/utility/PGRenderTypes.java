package org.patryk3211.powergrid.utility;

import com.zurrtum.create.client.catnip.render.PonderRenderTypes;
import com.zurrtum.create.client.foundation.render.CreateRenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Render layer helpers used by block entity models.
 */
public class PGRenderTypes {
    public static RenderType cutout() {
        return PonderRenderTypes.getEntityBlockCutout();
    }

    public static RenderType cutoutMipped() {
        return PonderRenderTypes.getEntityBlockCutout();
    }

    public static RenderType translucent() {
        return PonderRenderTypes.getEntityBlockTranslucent();
    }

    public static RenderType solid() {
        return PonderRenderTypes.getEntityBlockSolid();
    }

    public static RenderType additive() {
        return CreateRenderTypes.additive();
    }
}
