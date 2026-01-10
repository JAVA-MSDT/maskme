package com.javamsdt.maskme;

import com.javamsdt.maskme.logging.MaskMeLogger;

public class Runner {

    public static void main(String[] args) {

        MaskMeLogger logger = MaskMeLogger.getLogger(Runner.class);
        // Enable with specific level


        // Test all log levels
        logger.debug("This is a DEBUG message");
        logger.info("This is an INFO message");
        logger.warn("This is a WARN message");
        logger.error("This is an ERROR message");

    }
}
