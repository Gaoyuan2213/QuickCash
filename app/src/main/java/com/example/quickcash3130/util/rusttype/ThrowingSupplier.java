package com.example.quickcash3130.util.rusttype;

@FunctionalInterface
public interface ThrowingSupplier<S> {
    S get() throws Exception;
}
