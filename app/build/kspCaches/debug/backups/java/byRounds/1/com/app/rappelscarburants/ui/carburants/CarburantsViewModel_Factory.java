package com.app.rappelscarburants.ui.carburants;

import android.content.Context;
import com.app.rappelscarburants.domain.repository.CarburantsRepository;
import com.app.rappelscarburants.util.UserPreferences;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class CarburantsViewModel_Factory implements Factory<CarburantsViewModel> {
  private final Provider<CarburantsRepository> carburantsRepoProvider;

  private final Provider<UserPreferences> prefsProvider;

  private final Provider<Context> contextProvider;

  public CarburantsViewModel_Factory(Provider<CarburantsRepository> carburantsRepoProvider,
      Provider<UserPreferences> prefsProvider, Provider<Context> contextProvider) {
    this.carburantsRepoProvider = carburantsRepoProvider;
    this.prefsProvider = prefsProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public CarburantsViewModel get() {
    return newInstance(carburantsRepoProvider.get(), prefsProvider.get(), contextProvider.get());
  }

  public static CarburantsViewModel_Factory create(
      Provider<CarburantsRepository> carburantsRepoProvider,
      Provider<UserPreferences> prefsProvider, Provider<Context> contextProvider) {
    return new CarburantsViewModel_Factory(carburantsRepoProvider, prefsProvider, contextProvider);
  }

  public static CarburantsViewModel newInstance(CarburantsRepository carburantsRepo,
      UserPreferences prefs, Context context) {
    return new CarburantsViewModel(carburantsRepo, prefs, context);
  }
}
