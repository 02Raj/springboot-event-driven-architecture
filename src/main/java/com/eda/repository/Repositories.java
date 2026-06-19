package com.eda.repository;

// ============================================================
// FACADE — Access all repositories from one single place
// ============================================================
public final class Repositories {
    private Repositories() {}

    public static Class<OrderRepository>    order()    { return OrderRepository.class; }
    public static Class<ProductRepository>  product()  { return ProductRepository.class; }
    public static Class<AppUserRepository>  user()     { return AppUserRepository.class; }
    public static Class<EventLogRepository> eventLog() { return EventLogRepository.class; }
}
