package com.app.rappelscarburants.ui.rappels;

import android.content.Context;
import androidx.lifecycle.SavedStateHandle;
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
public final class AddTaskViewModel_Factory implements Factory<AddTaskViewModel> {
  private final Provider<TaskRepository> taskRepoProvider;

  private final Provider<NotificationHelper> notificationHelperProvider;

  private final Provider<Context> contextProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public AddTaskViewModel_Factory(Provider<TaskRepository> taskRepoProvider,
      Provider<NotificationHelper> notificationHelperProvider, Provider<Context> contextProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.taskRepoProvider = taskRepoProvider;
    this.notificationHelperProvider = notificationHelperProvider;
    this.contextProvider = contextProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public AddTaskViewModel get() {
    return newInstance(taskRepoProvider.get(), notificationHelperProvider.get(), contextProvider.get(), savedStateHandleProvider.get());
  }

  public static AddTaskViewModel_Factory create(Provider<TaskRepository> taskRepoProvider,
      Provider<NotificationHelper> notificationHelperProvider, Provider<Context> contextProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new AddTaskViewModel_Factory(taskRepoProvider, notificationHelperProvider, contextProvider, savedStateHandleProvider);
  }

  public static AddTaskViewModel newInstance(TaskRepository taskRepo,
      NotificationHelper notificationHelper, Context context, SavedStateHandle savedStateHandle) {
    return new AddTaskViewModel(taskRepo, notificationHelper, context, savedStateHandle);
  }
}
