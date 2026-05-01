package com.app.rappelscarburants.ui.rappels;

import com.app.rappelscarburants.domain.repository.TaskRepository;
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
public final class BadgesViewModel_Factory implements Factory<BadgesViewModel> {
  private final Provider<TaskRepository> taskRepositoryProvider;

  public BadgesViewModel_Factory(Provider<TaskRepository> taskRepositoryProvider) {
    this.taskRepositoryProvider = taskRepositoryProvider;
  }

  @Override
  public BadgesViewModel get() {
    return newInstance(taskRepositoryProvider.get());
  }

  public static BadgesViewModel_Factory create(Provider<TaskRepository> taskRepositoryProvider) {
    return new BadgesViewModel_Factory(taskRepositoryProvider);
  }

  public static BadgesViewModel newInstance(TaskRepository taskRepository) {
    return new BadgesViewModel(taskRepository);
  }
}
