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
public final class RescheduleNotificationsWorker_AssistedFactory_Impl implements RescheduleNotificationsWorker_AssistedFactory {
  private final RescheduleNotificationsWorker_Factory delegateFactory;

  RescheduleNotificationsWorker_AssistedFactory_Impl(
      RescheduleNotificationsWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public RescheduleNotificationsWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<RescheduleNotificationsWorker_AssistedFactory> create(
      RescheduleNotificationsWorker_Factory delegateFactory) {
    return InstanceFactory.create(new RescheduleNotificationsWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<RescheduleNotificationsWorker_AssistedFactory> createFactoryProvider(
      RescheduleNotificationsWorker_Factory delegateFactory) {
    return InstanceFactory.create(new RescheduleNotificationsWorker_AssistedFactory_Impl(delegateFactory));
  }
}
