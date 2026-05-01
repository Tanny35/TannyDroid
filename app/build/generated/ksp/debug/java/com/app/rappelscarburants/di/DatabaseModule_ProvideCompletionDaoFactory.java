package com.app.rappelscarburants.di;

import com.app.rappelscarburants.data.local.AppDatabase;
import com.app.rappelscarburants.data.local.dao.CompletionDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideCompletionDaoFactory implements Factory<CompletionDao> {
  private final Provider<AppDatabase> dbProvider;

  public DatabaseModule_ProvideCompletionDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public CompletionDao get() {
    return provideCompletionDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideCompletionDaoFactory create(
      Provider<AppDatabase> dbProvider) {
    return new DatabaseModule_ProvideCompletionDaoFactory(dbProvider);
  }

  public static CompletionDao provideCompletionDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideCompletionDao(db));
  }
}
