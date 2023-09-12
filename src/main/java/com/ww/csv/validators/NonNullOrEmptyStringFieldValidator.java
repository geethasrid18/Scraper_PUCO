package com.ww.csv.validators;

class NonNullOrEmptyStringFieldValidator implements IFieldValidator {

	@Override
	public boolean validateField(String value) {
		return value != null && !value.isEmpty();
	}

}
