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
public final class RappelWorker_Factory {
  private final Provider<TaskRepository> taskRepositoryProvider;

  public RappelWorker_Factory(Provider<TaskRepository> taskRepositoryProvider) {
    this.taskRepositoryProvider = taskRepositoryProvider;
  }

  public RappelWorker get(Context context, WorkerParameters workerParams) {
    return newInstance(context, workerParams, taskRepositoryProvider.get());
  }

  public static RappelWorker_Factory create(Provider<TaskRepository> taskRepositoryProvider) {
    return new RappelWorker_Factory(taskRepositoryProvider);
  }

  public static RappelWorker newInstance(Context context, WorkerParameters workerParams,
      TaskRepository taskRepository) {
    return new RappelWorker(context, workerParams, taskRepository);
  }
}
