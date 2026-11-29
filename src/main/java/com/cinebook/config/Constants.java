
package com.cinebook.config;

public final class Constants {

    private Constants() {
    }

    public static final class Headers {

        private Headers() {
        }

        public static final String USER_ID = "X-User-ID";
        public static final String USER_NAME = "X-User-Name";
        public static final String CORRELATION_ID = "X-Correlation-ID";
    }

    public static final class MDC {

        private MDC() {
        }

        public static final String CORRELATION_ID = "correlationId";
    }
}
