package com.app.rappelscarburants.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.app.rappelscarburants.domain.repository.TaskRepository;
import dagger.internal.DaggerGenerated;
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
public final class RescheduleNotificationsWorker_Factory {
  private final Provider<TaskRepository> taskRepositoryProvider;

  public RescheduleNotificationsWorker_Factory(Provider<TaskRepository> taskRepositoryProvider) {
    this.taskRepositoryProvider = taskRepositoryProvider;
  }

  public RescheduleNotificationsWorker get(Context context, WorkerParameters workerParams) {
    return newInstance(context, workerParams, taskRepositoryProvider.get());
  }

  public static RescheduleNotificationsWorker_Factory create(
      Provider<TaskRepository> taskRepositoryProvider) {
    return new RescheduleNotificationsWorker_Factory(taskRepositoryProvider);
  }

  public static RescheduleNotificationsWorker newInstance(Context context,
      WorkerParameters workerParams, TaskRepository taskRepository) {
    return new RescheduleNotificationsWorker(context, workerParams, taskRepository);
  }
}
