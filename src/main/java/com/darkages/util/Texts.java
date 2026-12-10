package com.darkages.util;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Small helpers for building chat text. */
public final class Texts {

    private Texts() {
    }

    /** Joins the parts with ", ". An empty list gives an empty text. */
    public static MutableComponent joinWithCommas(List<? extends Component> parts) {
        MutableComponent result = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                result.append(", ");
            }
            result.append(parts.get(i));
        }
        return result;
    }
}
