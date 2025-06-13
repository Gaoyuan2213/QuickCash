package com.example.quickcash3130.Core.RustTypes;

@FunctionalInterface
public interface ThrowingSupplier<S> {
    S get() throws Exception;
}
