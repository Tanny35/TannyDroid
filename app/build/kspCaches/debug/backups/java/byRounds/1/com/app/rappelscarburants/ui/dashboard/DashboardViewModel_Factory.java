package com.app.rappelscarburants.ui.dashboard;

import com.app.rappelscarburants.domain.repository.CarburantsRepository;
import com.app.rappelscarburants.domain.repository.TaskRepository;
import com.app.rappelscarburants.util.UserPreferences;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class DashboardViewModel_Factory implements Factory<DashboardViewModel> {
  private final Provider<TaskRepository> taskRepoProvider;

  private final Provider<CarburantsRepository> carburantsRepoProvider;

  private final Provider<UserPreferences> prefsProvider;

  public DashboardViewModel_Factory(Provider<TaskRepository> taskRepoProvider,
      Provider<CarburantsRepository> carburantsRepoProvider,
      Provider<UserPreferences> prefsProvider) {
    this.taskRepoProvider = taskRepoProvider;
    this.carburantsRepoProvider = carburantsRepoProvider;
    this.prefsProvider = prefsProvider;
  }

  @Override
  public DashboardViewModel get() {
    return newInstance(taskRepoProvider.get(), carburantsRepoProvider.get(), prefsProvider.get());
  }

  public static DashboardViewModel_Factory create(Provider<TaskRepository> taskRepoProvider,
      Provider<CarburantsRepository> carburantsRepoProvider,
      Provider<UserPreferences> prefsProvider) {
    return new DashboardViewModel_Factory(taskRepoProvider, carburantsRepoProvider, prefsProvider);
  }

  public static DashboardViewModel newInstance(TaskRepository taskRepo,
      CarburantsRepository carburantsRepo, UserPreferences prefs) {
    return new DashboardViewModel(taskRepo, carburantsRepo, prefs);
  }
}
