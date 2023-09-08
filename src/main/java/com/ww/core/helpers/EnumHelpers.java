package com.ww.core.helpers;

import java.util.ArrayList;
import java.util.List;

public class EnumHelpers {
	private EnumHelpers() {}
	
	public static <T extends Enum<T>> List<String> getValuesAsStringList(Class<T> enumToParse) {
		var values = enumToParse.getEnumConstants();
		var outList = new ArrayList<String>();
		for (T val : values) {
			outList.add(val.toString());
		}
		return outList;
	}
}
