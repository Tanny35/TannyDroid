package com.app.rappelscarburants.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class CompleteTaskWorker_AssistedFactory_Impl implements CompleteTaskWorker_AssistedFactory {
  private final CompleteTaskWorker_Factory delegateFactory;

  CompleteTaskWorker_AssistedFactory_Impl(CompleteTaskWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public CompleteTaskWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<CompleteTaskWorker_AssistedFactory> create(
      CompleteTaskWorker_Factory delegateFactory) {
    return InstanceFactory.create(new CompleteTaskWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<CompleteTaskWorker_AssistedFactory> createFactoryProvider(
      CompleteTaskWorker_Factory delegateFactory) {
    return InstanceFactory.create(new CompleteTaskWorker_AssistedFactory_Impl(delegateFactory));
  }
}
