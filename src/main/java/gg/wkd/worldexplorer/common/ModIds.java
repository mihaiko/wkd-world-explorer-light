package gg.wkd.worldexplorer.common;

import gg.wkd.worldexplorer.core.ModConstants;

//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}

/**
 * Server-safe resource identifier helper (never imports net.minecraft.client.*).
 */
public final class ModIds {
    private ModIds() {
    }

    //? if >=1.21.11 {
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, path);
    }
    //?} else if >=1.21 {
    /*public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ModConstants.MOD_ID, path);
    }
    *///?} else {
    /*public static ResourceLocation id(String path) {
        return new ResourceLocation(ModConstants.MOD_ID, path);
    }
    *///?}
}
