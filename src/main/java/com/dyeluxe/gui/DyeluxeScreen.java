package com.dyeluxe.gui;

import com.dyeluxe.aura.Auras;
import com.dyeluxe.gui.compendium.CompendiumPage;
import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.WindowFrame;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.OpeningAnimation;
import com.dyeluxe.gui.options.AccentDyes;
import com.dyeluxe.gui.options.OptionTabs;
import com.dyeluxe.gui.page.MenuPage;
import com.dyeluxe.gui.page.PageScroll;
import com.dyeluxe.gui.popup.OpenPopup;
import com.dyeluxe.gui.tab.Sidebar;
import com.dyeluxe.gui.tab.Tab;
import com.dyeluxe.gui.tab.TabSwitch;
import com.dyeluxe.gui.widget.SearchField;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;
import java.util.Map;

public final class DyeluxeScreen extends Screen {
	private static final int SLIDE = 6;

	private static boolean openNext;

	private final WindowLayout window = new WindowLayout();
	private final Pointer pointer = new Pointer();
	private final FrameClock clock = new FrameClock();
	private final OpeningAnimation opening = new OpeningAnimation(Tab.ALL.size());
	private final TabSwitch tabs = new TabSwitch();
	private final Painter draw = new Painter(font, window);
	private final Accent accent = new Accent();
	private final AccentDyes accents = new AccentDyes(accent);
	private final WindowFrame frame = new WindowFrame(draw, opening, accent);
	private final MenuHeader header = new MenuHeader(draw, pointer, opening);
	private final Sidebar sidebar = new Sidebar(draw, pointer, opening, accent, tab -> page(tab).warns());
	private final Map<Tab, MenuPage> pages = new EnumMap<>(Tab.class);
	private final CompendiumPage compendium;
	private final OpenPopup popup;
	private final Screen openedFrom;

	public DyeluxeScreen(Screen openedFrom) {
		super(Component.literal("Dyeluxe"));
		this.openedFrom = openedFrom;
		PageScroll scroll = new PageScroll(draw, clock);
		OptionTabs options = new OptionTabs(draw, pointer, clock, opening, accent, accents, scroll);
		compendium = new CompendiumPage(draw, pointer, clock, opening, accent, tabs, scroll);
		popup = options.popup();
		pages.putAll(options.pages());
		pages.put(Tab.COMPENDIUM, compendium);
		accents.apply();
	}

	public static void openNextTick() {
		openNext = true;
	}

	public static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!openNext) return;
			openNext = false;
			client.gui.setScreen(new DyeluxeScreen(null));
		});
	}

	private MenuPage page(Tab tab) {
		return pages.get(tab);
	}

	private MenuPage page() {
		return page(tabs.current());
	}

	private boolean settled() {
		return tabs.settled() && !opening.running();
	}

	@Override
	protected void init() {
		Minecraft client = Minecraft.getInstance();
		client.textInputManager().startTextInput(this);
		window.fit(width, height, client.getWindow().getGuiScale());
	}

	@Override
	public void removed() {
		Minecraft.getInstance().textInputManager().stopTextInput(this);
		Auras.stopPreview();
		popup.letGo();
		super.removed();
	}

	@Override
	public void onClose() {
		Minecraft.getInstance().gui.setScreen(openedFrom);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		if (pointer.mouseX() < 0) movePointer(mouseX, mouseY);
		graphics.pose().pushMatrix();
		float scale = (float) (1 / window.guiScale());
		graphics.pose().scale(scale, scale);
		clock.tick();
		opening.tick(clock.now());
		tabs.tick(clock.now());
		draw.begin(graphics);
		drawMenu();
		graphics.pose().popMatrix();
	}

	private void drawMenu() {
		boolean canHover = !popup.any();
		frame.draw();
		header.drawLogo();
		sidebar.draw(tabs.current(), canHover);
		header.drawSearchAndClose(page().search(), canHover);

		if (!tabs.settled()) drawPage(page(tabs.previous()), tabs.previousShown(), 0, false);
		double shown = tabs.currentShown();
		drawPage(page(), shown, (int) Math.round(draw.pixels(SLIDE) * (1 - shown)), true);
		tabs.finish();

		popup.draw();
		page().drawOverlay(canHover && settled());
	}

	private void drawPage(MenuPage page, double shown, int down, boolean isCurrentPage) {
		if (!Painter.visible(shown)) return;
		draw.setFade(shown);
		draw.graphics().pose().pushMatrix();
		draw.graphics().pose().translate(0, down);
		page.draw(isCurrentPage);
		draw.graphics().pose().popMatrix();
		draw.setFade(1);
	}

	private void movePointer(double guiX, double guiY) {
		pointer.moveTo(guiX * window.guiScale(), guiY * window.guiScale());
	}

	@Override
	public void mouseMoved(double mouseX, double mouseY) {
		movePointer(mouseX, mouseY);
		super.mouseMoved(mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		movePointer(event.x(), event.y());
		boolean known = event.button() == 0 || event.button() == 1;
		return known && click(event.hasShiftDown()) || super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		movePointer(event.x(), event.y());
		popup.letGo();
		return super.mouseReleased(event);
	}

	private boolean click(boolean select) {
		if (popup.any()) {
			popup.click(pointer, select);
			return true;
		}
		if (header.overClose()) {
			onClose();
			return true;
		}
		SearchField search = page().search();
		if (search != null && (header.clickClear(search) || search.click(pointer, select))) return true;
		Tab tab = sidebar.underPointer();
		if (tab == null) return page().click(settled());
		if (tab != tabs.current()) switchTo(tab);
		else page().back();
		return true;
	}

	private void switchTo(Tab tab) {
		SearchField search = page().search();
		if (search != null) search.setFocused(false);
		page().leave();
		tabs.to(tab);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		boolean used = popup.any() ? popup.scroll(scrollY) : page().scroll(scrollY);
		return used || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (popup.any()) {
			popup.keyPressed(event);
			return true;
		}
		if (event.isEscape() && page().back()) return true;
		SearchField search = page().search();
		return search != null && keyInSearch(search, event) || super.keyPressed(event);
	}

	private static boolean keyInSearch(SearchField search, KeyEvent event) {
		if (!event.isEscape()) return search.keyPressed(event);
		if (!search.focused()) return false;
		search.setFocused(false);
		return true;
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (popup.charTyped(event)) return true;
		SearchField search = page().search();
		return search != null && search.charTyped(event) || super.charTyped(event);
	}
}
