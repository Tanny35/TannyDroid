package com.app.rappelscarburants.data.repository;

import android.content.Context;
import com.app.rappelscarburants.data.remote.api.CarburantsApiService;
import com.google.gson.Gson;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class CarburantsRepositoryImpl_Factory implements Factory<CarburantsRepositoryImpl> {
  private final Provider<CarburantsApiService> apiProvider;

  private final Provider<Context> contextProvider;

  private final Provider<Gson> gsonProvider;

  public CarburantsRepositoryImpl_Factory(Provider<CarburantsApiService> apiProvider,
      Provider<Context> contextProvider, Provider<Gson> gsonProvider) {
    this.apiProvider = apiProvider;
    this.contextProvider = contextProvider;
    this.gsonProvider = gsonProvider;
  }

  @Override
  public CarburantsRepositoryImpl get() {
    return newInstance(apiProvider.get(), contextProvider.get(), gsonProvider.get());
  }

  public static CarburantsRepositoryImpl_Factory create(Provider<CarburantsApiService> apiProvider,
      Provider<Context> contextProvider, Provider<Gson> gsonProvider) {
    return new CarburantsRepositoryImpl_Factory(apiProvider, contextProvider, gsonProvider);
  }

  public static CarburantsRepositoryImpl newInstance(CarburantsApiService api, Context context,
      Gson gson) {
    return new CarburantsRepositoryImpl(api, context, gson);
  }
}
