package com.ww.gui;

import com.ww.core.enums.City;
import com.ww.core.enums.GasUsageUnits;
import com.ww.core.enums.RateType;
import com.ww.core.enums.UtilityType;

public class SimpleFormValidatorGas extends SimpleFormValidator {
	private final double monthlyUsage;
	private final GasUsageUnits gasUsageUnits;

	public SimpleFormValidatorGas(UtilityType utilityType, RateType rateType, City city, String reportDate,
			double monthlyUsage, GasUsageUnits gasUsageUnits) {
		super(utilityType, rateType, city, reportDate);
		this.monthlyUsage = monthlyUsage;
		this.gasUsageUnits = gasUsageUnits;
	}
	
	private boolean validateMonthlyUsage() {
		return monthlyUsage > 0;
	}
	
	private boolean validateGasUsageUnits() {
		return gasUsageUnits != null;
	}
	
	@Override
	public boolean validateForm() {
		boolean baseValidate = super.validateForm();
		return baseValidate && validateMonthlyUsage() && validateGasUsageUnits();
	}

}
