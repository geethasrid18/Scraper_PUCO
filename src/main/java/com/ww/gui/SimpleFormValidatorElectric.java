package com.ww.gui;

import com.ww.core.enums.City;
import com.ww.core.enums.RateType;
import com.ww.core.enums.UtilityType;

public class SimpleFormValidatorElectric extends SimpleFormValidator {
	private final double monthlyUsage;
	private final double demand;
	private final double reactiveDemand;

	public SimpleFormValidatorElectric(UtilityType utilityType, RateType rateType, City city, String reportDate,
			double monthlyUsage, double demand, double reactiveDemand) {
		super(utilityType, rateType, city, reportDate);
		this.monthlyUsage = monthlyUsage;
		this.demand = demand;
		this.reactiveDemand = reactiveDemand;
	}
	
	private boolean validateMonthlyUsage() {
		return monthlyUsage > 0;
	}
	
	private boolean validateDemand() {
		return demand >= 0;
	}
	
	private boolean validateReactiveDemand() {
		return reactiveDemand >= 0;
	}
	
	@Override
	public boolean validateForm() {
		boolean baseValidate = super.validateForm();
		return baseValidate && validateMonthlyUsage() && validateDemand() && validateReactiveDemand();
	}

}
