package com.ww.csv.validators;

public class EnumValidator implements IFieldValidator {
    private Class enumToParse;
    public EnumValidator(Class enumToParse) {
        this.enumToParse = enumToParse;
    }

    public boolean validateField(String value) {
        try {
            Enum.valueOf(enumToParse, value);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
