package com.velorise.teyvatbosses.fabric.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.velorise.teyvatbosses.client.TeyvatBossesConfigScreen;

/**
 * Optional Mod Menu integration exposing {@link TeyvatBossesConfigScreen} on Fabric.
 */
public final class TeyvatBossesModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return TeyvatBossesConfigScreen::new;
    }
}
