package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.widget.SwitchSize;

record RowLook(int height, int icon, int gap, int sidePadding, SwitchSize switchSize) {
	static final RowLook SMALL = new RowLook(20, 16, 6, 6, SwitchSize.SMALL);
	static final RowLook BIG = new RowLook(28, 24, 8, 5, SwitchSize.NORMAL);
}
