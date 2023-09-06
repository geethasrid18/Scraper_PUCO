package com.ww.scraping;

interface IDropdownSelector {
	/**
	 * Selects the item in the dropdown matching `value`.
	 * @param value - the text value of the dropdown item to click
	 */
	public void selectValue(String value);
}
