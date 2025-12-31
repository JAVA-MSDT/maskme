/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme;


import com.javamsdt.maskme.api.annotation.MaskMe;
import com.javamsdt.maskme.implementation.condition.AlwaysMaskCondition;
import com.javamsdt.maskme.implementation.condition.MaskOnInput;
import com.javamsdt.maskme.implementation.condition.MaskPhone;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.util.Map;

public class TestRunner {
    public static void main(String[] args) throws MalformedURLException, URISyntaxException {

        MaskMeProcessor processor = new MaskMeProcessor();
        Map<String, Object> maskOnInputConditions = Map.of(MaskOnInput.MASK_ON_INPUT_ONE_KEY, "MaskInput",
                MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, "MaskInput");

        Map<String, Object> maskPhoneInputCondition = Map.of(MaskPhone.MASK_PHONE_KEY_ONE, "MaskPhone",
                MaskPhone.MASK_PHONE_KEY_ONE_CONFIRMATION, "MaskPhone");

        processor.setConditionInput(MaskOnInput.class, maskOnInputConditions);
        processor.setConditionInput(MaskPhone.class, maskPhoneInputCondition);
        processor.setConditionInput(AlwaysMaskCondition.class, null);

        Testing testing = new Testing();
        testing.number = "true";
        System.out.println(processor.process(testing).number);
        // 7a943129-ad19-47ce-b851-22126f584400
    }
}

class Testing {
    @MaskMe(conditions = {AlwaysMaskCondition.class})
    public String number;

    public String provided = "[new string]";

    Testing() throws MalformedURLException, URISyntaxException {
    }
}

enum TestingEnum {
    ONE, TWO, THREE
}
