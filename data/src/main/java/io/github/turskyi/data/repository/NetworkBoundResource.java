package io.github.turskyi.data.repository;

import java.util.function.Predicate;
import java.util.function.Supplier;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

final class NetworkBoundResource {
    private NetworkBoundResource() {
    }

    static <ResultType, RequestType> Observable<ResultType> load(
            Supplier<Single<ResultType>> query,
            Supplier<Single<RequestType>> fetch,
            io.reactivex.rxjava3.functions.Function<RequestType, Single<ResultType>> saveFetchResult,
            Predicate<ResultType> isEmpty,
            Supplier<ResultType> fallback
    ) {
        Observable<ResultType> initial = query.get()
                .map(cached -> isEmpty.test(cached) ? fallback.get() : cached)
                .onErrorReturn(error -> fallback.get())
                .toObservable();
        Observable<ResultType> refreshed = Observable.defer(() -> fetch.get()
                .flatMap(saveFetchResult)
                .toObservable()
                .filter(result -> !isEmpty.test(result)));

        return Observable.concat(initial, refreshed);
    }
}
