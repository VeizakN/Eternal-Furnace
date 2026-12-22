package com.eternalfurnace.client;

import com.eternalfurnace.EternalFurnaceMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Client-only entrypoint: enables the Config button in the mod list. Never loaded on a server. */
@Mod(value = EternalFurnaceMod.MOD_ID, dist = Dist.CLIENT)
public final class EternalFurnaceClient {
    public EternalFurnaceClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
