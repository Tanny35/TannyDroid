package com.app.rappelscarburants.di;

import com.app.rappelscarburants.data.remote.api.CarburantsApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import retrofit2.Retrofit;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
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
public final class NetworkModule_ProvideCarburantsApiFactory implements Factory<CarburantsApiService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideCarburantsApiFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public CarburantsApiService get() {
    return provideCarburantsApi(retrofitProvider.get());
  }

  public static NetworkModule_ProvideCarburantsApiFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideCarburantsApiFactory(retrofitProvider);
  }

  public static CarburantsApiService provideCarburantsApi(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideCarburantsApi(retrofit));
  }
}
