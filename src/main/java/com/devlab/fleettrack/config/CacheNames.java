package com.devlab.fleettrack.config;

// @Cacheable / @CacheEvict annotasiyalarında istifadə olunan keş adları
public final class CacheNames {

    public static final String VEHICLES = "vehicles";
    public static final String DRIVERS = "drivers";
    public static final String LAST_LOCATIONS = "last-locations";

    private CacheNames() {
    }
}
