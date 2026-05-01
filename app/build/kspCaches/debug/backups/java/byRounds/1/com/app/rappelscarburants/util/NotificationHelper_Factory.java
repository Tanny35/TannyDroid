package com.app.rappelscarburants.util;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class NotificationHelper_Factory implements Factory<NotificationHelper> {
  @Override
  public NotificationHelper get() {
    return newInstance();
  }

  public static NotificationHelper_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static NotificationHelper newInstance() {
    return new NotificationHelper();
  }

  private static final class InstanceHolder {
    private static final NotificationHelper_Factory INSTANCE = new NotificationHelper_Factory();
  }
}
