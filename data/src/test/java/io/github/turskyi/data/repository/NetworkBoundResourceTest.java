package io.github.turskyi.data.repository;

import org.junit.Test;

import java.util.Collections;
import java.util.List;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.observers.TestObserver;
import io.reactivex.rxjava3.subjects.SingleSubject;

public class NetworkBoundResourceTest {
    @Test
    public void load_emitsCachedDataBeforeRefreshCompletes() {
        List<String> cached = Collections.singletonList("cached");
        List<String> refreshed = Collections.singletonList("refreshed");
        SingleSubject<List<String>> refreshSource = SingleSubject.create();

        TestObserver<List<String>> observer = NetworkBoundResource
                .load(
                        () -> Single.just(cached),
                        () -> refreshSource,
                        Single::just,
                        List::isEmpty,
                        () -> Collections.singletonList("fallback")
                )
                .test();

        observer.assertValue(cached).assertNotComplete();
        refreshSource.onSuccess(refreshed);
        observer.assertValues(cached, refreshed).assertComplete();
    }

    @Test
    public void load_keepsInitialDataWhenRefreshFails() {
        List<String> cached = Collections.singletonList("cached");
        IllegalStateException refreshError = new IllegalStateException("refresh failed");

        TestObserver<List<String>> observer = NetworkBoundResource
                .<List<String>, List<String>>load(
                        () -> Single.just(cached),
                        () -> Single.error(refreshError),
                        Single::just,
                        List::isEmpty,
                        () -> Collections.singletonList("fallback")
                )
                .test();

        observer.assertValue(cached).assertError(refreshError);
    }

    @Test
    public void load_emitsFallbackWhenCacheIsEmptyAndDoesNotReplaceItWithEmptyRefresh() {
        List<String> fallback = Collections.singletonList("fallback");

        TestObserver<List<String>> observer = NetworkBoundResource
                .<List<String>, List<String>>load(
                        () -> Single.just(Collections.emptyList()),
                        () -> Single.just(Collections.emptyList()),
                        Single::just,
                        List::isEmpty,
                        () -> fallback
                )
                .test();

        observer.assertValue(fallback).assertComplete();
    }
}
