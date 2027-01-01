package com.dyeluxe.config;

import com.dyeluxe.config.Settings.Animation;

public final class SkillSettings {
	private final SavedValue<Animation> animation;
	private final SavedValue<Boolean> names;
	private final SavedValue<Boolean> helmet;
	private final SavedValue<Boolean> hideMessage;

	SkillSettings(String skill) {
		animation = Settings.noAnimation(skill + "Drops");
		names = Settings.off(skill + "Names");
		helmet = Settings.off(skill + "Helmet");
		hideMessage = Settings.off(skill + "HideMessage");
	}

	public Animation animation() { return animation.get(); }
	public void setAnimation(Animation chosen) { Settings.change(animation, chosen); }
	public boolean animated() { return animation() != Animation.NONE; }
	public boolean usesPirateToken() { return animation() == Animation.PIRATE; }

	public boolean names() { return names.get(); }
	public void setNames(boolean on) { Settings.change(names, on); }

	public boolean helmet() { return helmet.get(); }
	public void setHelmet(boolean on) { Settings.change(helmet, on); }

	public boolean hideMessage() { return hideMessage.get(); }
	public void setHideMessage(boolean on) { Settings.change(hideMessage, on); }
}
