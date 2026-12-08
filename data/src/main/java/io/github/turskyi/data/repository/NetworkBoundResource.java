package io.github.turskyi.data.repository;

import java.util.function.Predicate;
import java.util.function.Supplier;

import io.reactivex.rxjava3.core.Single;

final class NetworkBoundResource {
    private NetworkBoundResource() {
    }

    static <ResultType, RequestType> Single<ResultType> load(
            Supplier<Single<ResultType>> query,
            Supplier<Single<RequestType>> fetch,
            io.reactivex.rxjava3.functions.Function<RequestType, Single<ResultType>> saveFetchResult,
            Predicate<ResultType> isEmpty,
            Supplier<ResultType> fallback
    ) {
        return query.get()
                .flatMap(cached -> fetch.get()
                        .flatMap(saveFetchResult)
                        .onErrorResumeNext(error ->
                                Single.just(isEmpty.test(cached) ? fallback.get() : cached)))
                .onErrorResumeNext(error -> query.get()
                        .onErrorResumeNext(queryError -> Single.just(fallback.get())))
                .onErrorResumeNext(error -> Single.just(fallback.get()));
    }
}
