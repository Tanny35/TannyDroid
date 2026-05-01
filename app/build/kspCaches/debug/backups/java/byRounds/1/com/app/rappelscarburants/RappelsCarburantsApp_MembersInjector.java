package com.app.rappelscarburants;

import com.app.rappelscarburants.util.NotificationHelper;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class RappelsCarburantsApp_MembersInjector implements MembersInjector<RappelsCarburantsApp> {
  private final Provider<NotificationHelper> notificationHelperProvider;

  public RappelsCarburantsApp_MembersInjector(
      Provider<NotificationHelper> notificationHelperProvider) {
    this.notificationHelperProvider = notificationHelperProvider;
  }

  public static MembersInjector<RappelsCarburantsApp> create(
      Provider<NotificationHelper> notificationHelperProvider) {
    return new RappelsCarburantsApp_MembersInjector(notificationHelperProvider);
  }

  @Override
  public void injectMembers(RappelsCarburantsApp instance) {
    injectNotificationHelper(instance, notificationHelperProvider.get());
  }

  @InjectedFieldSignature("com.app.rappelscarburants.RappelsCarburantsApp.notificationHelper")
  public static void injectNotificationHelper(RappelsCarburantsApp instance,
      NotificationHelper notificationHelper) {
    instance.notificationHelper = notificationHelper;
  }
}
