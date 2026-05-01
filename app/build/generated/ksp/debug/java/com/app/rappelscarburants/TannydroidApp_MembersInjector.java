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
public final class TannydroidApp_MembersInjector implements MembersInjector<TannydroidApp> {
  private final Provider<NotificationHelper> notificationHelperProvider;

  public TannydroidApp_MembersInjector(Provider<NotificationHelper> notificationHelperProvider) {
    this.notificationHelperProvider = notificationHelperProvider;
  }

  public static MembersInjector<TannydroidApp> create(
      Provider<NotificationHelper> notificationHelperProvider) {
    return new TannydroidApp_MembersInjector(notificationHelperProvider);
  }

  @Override
  public void injectMembers(TannydroidApp instance) {
    injectNotificationHelper(instance, notificationHelperProvider.get());
  }

  @InjectedFieldSignature("com.app.rappelscarburants.TannydroidApp.notificationHelper")
  public static void injectNotificationHelper(TannydroidApp instance,
      NotificationHelper notificationHelper) {
    instance.notificationHelper = notificationHelper;
  }
}
