package com.dyeluxe.config;

public final class SkillSettings extends DropSettings {
	private final SavedValue<Boolean> hideMessage;

	SkillSettings(String skill) {
		super(skill);
		hideMessage = Settings.off(skill + "HideMessage");
	}

	public boolean hideMessage() { return hideMessage.get(); }
	public void setHideMessage(boolean on) { Settings.change(hideMessage, on); }
}
