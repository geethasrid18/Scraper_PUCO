package com.ww.csv.validators;

import com.ww.core.helpers.ReportDatesGenerator;

public class ReportDateValidator implements IFieldValidator{
    @Override
    public boolean validateField(String value) {
        return ReportDatesGenerator.getCurrentReportDates().contains(value.toUpperCase());
    }
}
