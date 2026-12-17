package com.music.android.sensilence.di;

import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module(includes = {
        RepositoryModule.class,
        UseCaseModule.class,
        io.github.turskyi.data.remote.NetworkModule.class
})
@InstallIn(SingletonComponent.class)
public class DataModule {
}
