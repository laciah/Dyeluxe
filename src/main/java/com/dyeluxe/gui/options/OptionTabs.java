package com.dyeluxe.gui.options;

import com.dyeluxe.config.Settings;
import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.OpeningAnimation;
import com.dyeluxe.gui.page.MenuPage;
import com.dyeluxe.gui.page.PageScroll;
import com.dyeluxe.gui.picker.DropPicker;
import com.dyeluxe.gui.popup.ConfirmBox;
import com.dyeluxe.gui.popup.OpenPopup;
import com.dyeluxe.gui.popup.SliderPopup;
import com.dyeluxe.gui.tab.Tab;
import com.dyeluxe.gui.widget.HoverHint;
import com.dyeluxe.gui.widget.SearchField;
import com.dyeluxe.gui.widget.SliderValue;
import com.dyeluxe.online.ServerConnection;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Map;

public final class OptionTabs {
	private static final Component SEARCH_HINT = Component.literal("Search options...");
	private static final String DISCONNECT_QUESTION = "Turn off the Dyeluxe server?\nYou will not see any badges next to names.";

	private final Painter draw;
	private final Accent accent;
	private final OpeningAnimation opening;
	private final PageScroll scroll;
	private final OpenPopup popup = new OpenPopup();
	private final OptionRows rows;
	private final HoverHint hint;
	private final Map<Tab, MenuPage> pages;

	public OptionTabs(Painter draw, Pointer pointer, FrameClock clock, OpeningAnimation opening,
			Accent accent, AccentDyes accents, PageScroll scroll) {
		this.draw = draw;
		this.accent = accent;
		this.opening = opening;
		this.scroll = scroll;
		rows = new OptionRows(draw, pointer, clock, accent, popup);
		hint = new HoverHint(draw, pointer, clock);
		DropPicker dropPicker = new DropPicker(draw, pointer, clock, accent, popup);
		SliderPopup volume = new SliderPopup(draw, pointer, clock, accent, popup,
				new SliderValue(Settings::animationVolume, Settings::setAnimationVolume));
		ConfirmBox disconnect = new ConfirmBox(draw, pointer, clock, popup,
				DISCONNECT_QUESTION, "Turn off", "Keep it on", () -> ServerConnection.set(false));
		OptionCatalogue catalogue = new OptionCatalogue(
				new AnimationDropdown(AnimationChoice.DYES, draw, pointer, accent, popup),
				new AnimationDropdown(AnimationChoice.SLAYERS, draw, pointer, accent, popup),
				new AnimationDropdown(AnimationChoice.DUNGEONS, draw, pointer, accent, popup),
				new AccentDropdown(draw, pointer, accent, popup, accents),
				dropPicker::open, volume::open, disconnect::ask);
		pages = Map.of(
				Tab.EFFECTS, page(Tab.EFFECTS, catalogue.effects(), new OtherModsWarning("Skyblocker, DyeAddons",
						Settings::understoodEffects, Settings::understandEffects, draw, pointer, clock)),
				Tab.SLAYERS, page(Tab.SLAYERS, catalogue.slayers(), new OtherModsWarning("Skyblocker",
						Settings::understoodSlayers, Settings::understandSlayers, draw, pointer, clock)),
				Tab.DUNGEONS, page(Tab.DUNGEONS, catalogue.dungeons(), new OtherModsWarning("Skyblocker, SkyOcean",
						Settings::understoodDungeons, Settings::understandDungeons, draw, pointer, clock)),
				Tab.EXTRAS, page(Tab.EXTRAS, catalogue.extras(), null),
				Tab.SETTINGS, page(Tab.SETTINGS, catalogue.settings(), null));
	}

	private MenuPage page(Tab tab, List<OptionGroup> groups, OtherModsWarning warning) {
		SearchField search = new SearchField(draw, accent, SEARCH_HINT, typed -> scroll.slideToTop(tab));
		return new OptionsPage(tab, groups, warning, search, rows, hint, draw, opening, scroll);
	}

	public Map<Tab, MenuPage> pages() {
		return pages;
	}

	public OpenPopup popup() {
		return popup;
	}
}
