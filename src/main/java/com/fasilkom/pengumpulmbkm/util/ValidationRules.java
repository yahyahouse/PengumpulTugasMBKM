package com.fasilkom.pengumpulmbkm.util;

import lombok.experimental.UtilityClass;

/** Input rules shared by registration and profile updates, so both accept the same values. */
@UtilityClass
public class ValidationRules {

    public static final String NPM_PATTERN = "\\d{10,20}";
    public static final String NPM_MESSAGE = "must be 10-20 digits";

    /** Indonesian mobile number: 08…, 628… or +628…, 10-15 digits in total. */
    public static final String PHONE_PATTERN = "(\\+62|62|0)8\\d{7,12}";
    public static final String PHONE_MESSAGE = "must be a phone number such as 081234567890";
}
