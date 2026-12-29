package gg.wkd.worldexplorer.platform.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import gg.wkd.worldexplorer.client.WorldExplorerConfigScreen;

public final class WorldExplorerModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return WorldExplorerConfigScreen::new;
    }
}
