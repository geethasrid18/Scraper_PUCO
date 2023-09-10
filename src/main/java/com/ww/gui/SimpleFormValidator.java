package com.ww.gui;

import com.ww.core.enums.City;
import com.ww.core.enums.RateType;
import com.ww.core.enums.UtilityType;

public abstract class SimpleFormValidator implements IFormValidator {
	private final UtilityType utilityType;
	private final RateType rateType;
	private final City city;
	private final String reportDate;
	
	public SimpleFormValidator(UtilityType utilityType, RateType rateType, City city, String reportDate) {
		this.utilityType = utilityType;
		this.rateType = rateType;
		this.city = city;
		this.reportDate = reportDate;
	}
	
	private boolean validateUtilityType() {
		return utilityType != null;
	}
	
	private boolean validateRateType() {
		return rateType != null;
	}
	
	private boolean validateCity() {
		return city != null;
	}
	
	private boolean validateReportDate() {
		return reportDate != null;
	}

	@Override
	public boolean validateForm() {
		return validateUtilityType() && validateRateType() && validateCity() && validateReportDate();
	}

}
