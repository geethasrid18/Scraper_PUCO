package com.ww.csv.validators;

public class DoubleValidator implements IFieldValidator{
    @Override
    public boolean validateField(String value) {
        try {
            Double.parseDouble(value);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
