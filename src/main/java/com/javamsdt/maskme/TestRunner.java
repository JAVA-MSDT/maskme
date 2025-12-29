/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme;


import com.javamsdt.maskme.examples.domain.User;
import com.javamsdt.maskme.examples.service.UserService;
import com.javamsdt.maskme.implementation.condition.MaskOnInput;
import com.javamsdt.maskme.implementation.condition.MaskPhone;

import java.util.Map;

public class TestRunner {
    public static void main(String[] args) {

        MaskProcessor processor = new MaskProcessor();
        Map<String, Object> maskOnInputConditions = Map.of(MaskOnInput.MASK_ON_INPUT_ONE_KEY, "MaskInput",
                MaskOnInput.MASK_ON_INPUT_TWO_KEY, "MaskInput");

        Map<String, Object> maskPhoneInputCondition = Map.of(MaskPhone.MASK_PHONE_KEY_ONE, "MaskPhone",
                MaskPhone.MASK_PHONE_KEY_TWO, "MaskPhone");

        processor.setConditionInput(MaskOnInput.class, maskOnInputConditions);
        processor.setConditionInput(MaskPhone.class, maskPhoneInputCondition);

        UserService service = new UserService();

        User user = processor.process(service.findUserById(1L));

        System.out.println(user);
    }
}
