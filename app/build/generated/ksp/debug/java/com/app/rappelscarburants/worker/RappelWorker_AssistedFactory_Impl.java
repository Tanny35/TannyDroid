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
public final class RappelWorker_AssistedFactory_Impl implements RappelWorker_AssistedFactory {
  private final RappelWorker_Factory delegateFactory;

  RappelWorker_AssistedFactory_Impl(RappelWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public RappelWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<RappelWorker_AssistedFactory> create(
      RappelWorker_Factory delegateFactory) {
    return InstanceFactory.create(new RappelWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<RappelWorker_AssistedFactory> createFactoryProvider(
      RappelWorker_Factory delegateFactory) {
    return InstanceFactory.create(new RappelWorker_AssistedFactory_Impl(delegateFactory));
  }
}
