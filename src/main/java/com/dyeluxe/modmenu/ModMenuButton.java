package com.dyeluxe.modmenu;

import com.dyeluxe.gui.DyeluxeScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public final class ModMenuButton implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return DyeluxeScreen::new;
	}
}
