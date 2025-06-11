package com.example.quickcash3130.core.rust_types;


/*
Implementation Stolen from
[here](https://github.com/samwho/result/blob/b924ae8ec277826fcee42ac3b172957493987ec7/src/main/java/uk/co/samwho/result/Result.java).
*/

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A type for storing either a successful or failed result of some operation.
 */
public final class Result<S> implements Supplier<S> {
    /**
     * Create a successful Result.
     *
     * @param s the result value, must be non-null.
     * @return the successful result.
     */
    public static <S> Result<S> ok(S s) {
        return new Result<>(null, Objects.requireNonNull(s));
    }

    /**
     * Create a failed Result.
     *
     * @param e the error, must be non-null.
     * @return the erroneous Result.
     */
    public static <S> Result<S> err(Exception e) {
        return new Result<>(Objects.requireNonNull(e), null);
    }

    /**
     * Creates a Result based on what happens when the given
     * supplier is called. If a value is returned, the Result
     * will be successful. If an exception is thrown, the
     * Result will be a failure.
     *
     * @param s the value supplier.
     * @return the Result.
     */
    public static <S> Result<S> from(ThrowingSupplier<S> s) {
        Objects.requireNonNull(s);
        try {
            return ok(s.get());
        } catch (Exception t) {
            return err(t);
        }
    }

    private final Exception e;
    private final S s;

    private Result(Exception e, S s) {
        this.e = e;
        this.s = s;
    }

    /**
     * Returns {@code true} if the Result is erroneous, {@code false}
     * otherwise.
     */
    public boolean isError() {
        return e != null;
    }

    /**
     * Returns {@code true} if the Result is successful, {@code false}
     * otherwise.
     */
    public boolean isOk() {
        return s != null;
    }

    /**
     * Returns the erroneous result, which is always some type of
     * {@code Exception}. If the Result is not erroneous, a
     * {@code NoSuchElementException} is thrown.
     *
     * It is expected that you always check if the result is
     * erroneous before trying to get the error value.
     *
     * @see Result#isError()
     */
    public Exception getError() {
        if (!isError())
            throw new NoSuchElementException("Attempted to retrieve error on non-erroneous result");
        return e;
    }

    /**
     * Returns the result value. If the Result is erroneous, a
     * {@code NoSuchElementException} is thrown.
     *
     * It is expected that you always check if the result is
     * erroneous before trying to get the value.
     *
     * @see Result#isError()
     */
    @Override
    public S get() {
        if (isError())
            throw new NoSuchElementException("Attempted to retrieve value on erroneous result");
        return s;
    }

    /**
     * Returns the result value. If the Result is erroneous, a
     * {@code NoSuchElementException} is thrown.
     *
     * It is expected that you always check if the result is
     * erroneous before trying to get the value.
     *
     * @see Result#isError()
     */
    public S unwrap() {
        if (isError())
            throw new NoSuchElementException("Attempted to retrieve value on erroneous result. Value: " + this.e);
        return s;
    }

    /**
     * Returns the result value. If the Result is erroneous, a
     * {@code NoSuchElementException} is thrown.
     *
     * It is expected that you always check if the result is
     * erroneous before trying to get the value.
     *
     * @param message this is the error message which gets thrown if the value isn't ok.
     * @see Result#isError()
     */
    public S expect(String message) {
        if (isError())
            throw new NoSuchElementException(message);
        return s;
    }



    /**
     * Returns the result value unless the Result is erroneous,
     * in which case a supplied default is returned.
     *
     * @param S the default to return if this Result is erroneous.
     */
    public S getOrElse(S def) {
        if (isError()) return def;
        return s;
    }

    /**
     * Returns the result value unless the Result is erroneous,
     * in which case a function is called and the result of that
     * function is used.
     *
     * @param Function<Exception,S> a function that takes the error
     *    value and returns a suitable default.
     */
    public S getOrElse(Function<Exception, S> f) {
        if (isError()) return f.apply(e);
        return s;
    }

    /**
     * Returns the result value unless the Result is erroneous,
     * in which case the error value is thrown.
     */
    public S getOrThrow() throws Exception {
        if (isError()) throw e;
        return s;
    }

    /**
     * Maps the result value to some other value.
     *
     * If the Result is erroneous, this method returns the original
     * Result without calling the mapping function. The returned
     * value is casted, but this cast is safe because the value
     * being cast is guaranteed to be {@code null}.
     *
     * @param Function<S,N> mapping function.
     */
    @SuppressWarnings("unchecked")
    public <N> Result<N> map(Function<S, N> f) {
        if (isError()) return (Result<N>)this;
        return Result.from(() -> f.apply(s));
    }

    /**
     * Maps the error value to some other error value, which
     * must be of type {@code Exception}.
     *
     * If the Result is successful, this method returns the
     * original Result without doing anything.
     *
     * @param Function<Exception,Exception> mapping function.
     */
    public Result<S> mapError(Function<Exception, Exception> f) {
        if (isError()) return Result.err(f.apply(e));
        return this;
    }

    /**
     * If the Result is erroneous, calls the given {@code Consumer} on
     * the error result.
     *
     * @return this
     */
    public Result<S> ifError(Consumer<Exception> consumer) {
        if (isError()) consumer.accept(e);
        return this;
    }

    /**
     * If the Result is successful, calls the given {@code Consumer} on
     * the result.
     *
     * @return this
     */
    public Result<S> ifSuccess(Consumer<S> consumer) {
        if (isOk()) consumer.accept(s);
        return this;
    }

    /**
     * A convenience method for wrapping an erroneous result object
     * with more information.
     *
     * <pre>
     *   Result.fail(new IOException()).wrapError(IllegalArgumentException::new, "invalid param");
     * </pre>
     *
     * If the Result is successful, this method returns the original
     * Result without doing anything.
     */
    public Result<S> wrapError(BiFunction<String, Exception, Exception> f, String message) {
        if (isError()) return Result.err(f.apply(message, e));
        return this;
    }

    /**
     * Alias for {@code Result#mapError(Function)}.
     *
     * @see Result#mapError(Function)
     */
    public Result<S> wrapError(Function<Exception, Exception> f) {
        return mapError(f);
    }

    /**
     * Converts this Result<S> to an Optional<S>, discarding
     * the error value in the process. If the Result is
     * erroneous, {@code Optional.empty()} is returned.
     */
    public Optional<S> asOptional() {
        return Optional.ofNullable(s);
    }
}