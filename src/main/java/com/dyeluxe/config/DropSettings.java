package com.dyeluxe.config;

import com.dyeluxe.config.Settings.Animation;

public class DropSettings {
	private final SavedValue<Animation> animation;
	private final SavedValue<Boolean> names;
	private final SavedValue<Boolean> helmet;

	DropSettings(String place) {
		animation = Settings.noAnimation(place + "Drops");
		names = Settings.off(place + "Names");
		helmet = Settings.off(place + "Helmet");
	}

	public Animation animation() { return animation.get(); }
	public void setAnimation(Animation chosen) { Settings.change(animation, chosen); }
	public boolean animated() { return animation() != Animation.NONE; }
	public boolean usesPirateToken() { return animation() == Animation.PIRATE; }

	public boolean names() { return names.get(); }
	public void setNames(boolean on) { Settings.change(names, on); }

	public boolean helmet() { return helmet.get(); }
	public void setHelmet(boolean on) { Settings.change(helmet, on); }
}
