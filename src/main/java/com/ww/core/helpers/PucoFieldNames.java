package com.ww.core.helpers;

public final class PucoFieldNames {
    private PucoFieldNames() {}

    // Common dropdowns
    public static final String UTILITY_TYPE = "Utility Type";
    public static final String CITY = "City";

    // Website label changed from "Report Date"
    public static final String REPORT_DATE = "Date of Report";

    // Website uses Schedule Type (not Customer Type)
    public static final String ELECTRIC_SCHEDULE_TYPE = "Electric Schedule Type";
    public static final String GAS_SCHEDULE_TYPE = "Gas Schedule Type";
    public static final String TELEPHONE_SCHEDULE_TYPE = "Telephone Schedule Type";

    // Electric textboxes
    public static final String MONTHLY_USAGE_KWH = "Monthly Usage (kWh)";
    public static final String DEMAND_KW = "Demand (kW)";
    public static final String NET_SERVICE_PEAK_LOAD_KW = "Net Service Peak Load (kW)";
    public static final String REACTIVE_DEMAND_KVAR = "Reactive Demand (kVAR)";
    public static final String CHOICE_RATE_PER_KWH_OVERRIDE = "Choice Rate per kWh Override";

    // Gas textboxes/dropdowns
    public static final String MCF_OR_CCF = "Mcf or Ccf";
    public static final String GAS_MONTHLY_USAGE = "Monthly Usage (Mcf or Ccf)";
    public static final String CHOICE_RATE_PER_MCF_OVERRIDE = "Choice Rate per Mcf Override";

    // Legacy constant (keep so older CSV/header code doesn’t break)
    public static final String CUSTOMER_TYPE = "Customer Type";

    @Deprecated
    public static final String RECORD_TYPE = "Record Type";
}