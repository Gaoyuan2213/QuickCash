package com.example.quickcash3130.core.rust_types;

@FunctionalInterface
public interface ThrowingSupplier<S> {
    S get() throws Exception;
}
