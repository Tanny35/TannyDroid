package com.app.rappelscarburants.ui.rappels;

import android.content.Context;
import com.app.rappelscarburants.domain.repository.TaskRepository;
import com.app.rappelscarburants.util.NotificationHelper;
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
public final class RappelsViewModel_Factory implements Factory<RappelsViewModel> {
  private final Provider<TaskRepository> taskRepoProvider;

  private final Provider<NotificationHelper> notificationHelperProvider;

  private final Provider<Context> contextProvider;

  public RappelsViewModel_Factory(Provider<TaskRepository> taskRepoProvider,
      Provider<NotificationHelper> notificationHelperProvider, Provider<Context> contextProvider) {
    this.taskRepoProvider = taskRepoProvider;
    this.notificationHelperProvider = notificationHelperProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public RappelsViewModel get() {
    return newInstance(taskRepoProvider.get(), notificationHelperProvider.get(), contextProvider.get());
  }

  public static RappelsViewModel_Factory create(Provider<TaskRepository> taskRepoProvider,
      Provider<NotificationHelper> notificationHelperProvider, Provider<Context> contextProvider) {
    return new RappelsViewModel_Factory(taskRepoProvider, notificationHelperProvider, contextProvider);
  }

  public static RappelsViewModel newInstance(TaskRepository taskRepo,
      NotificationHelper notificationHelper, Context context) {
    return new RappelsViewModel(taskRepo, notificationHelper, context);
  }
}
