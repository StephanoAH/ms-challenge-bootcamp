package com.pragma.bootcamp.domain.constants;

public final class Constants {
    private Constants() {
        throw new IllegalStateException("Utility class");
    }

    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_DESCRIPTION_LENGTH = 255;
    public static final int MIN_CAPABILITIES = 1;
    public static final int MAX_CAPABILITIES = 4;
    public static final int MAX_PAGE_SIZE = 100;

    public static final String SORT_BY_NAME = "name";
    public static final String SORT_BY_CAPABILITY_COUNT = "capabilityCount";
    public static final String SORT_ASC = "asc";
    public static final String SORT_DESC = "desc";
}
