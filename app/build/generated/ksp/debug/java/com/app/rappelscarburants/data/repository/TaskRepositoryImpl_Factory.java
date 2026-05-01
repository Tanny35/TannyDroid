package com.app.rappelscarburants.data.repository;

import com.app.rappelscarburants.data.local.dao.BadgeDao;
import com.app.rappelscarburants.data.local.dao.CompletionDao;
import com.app.rappelscarburants.data.local.dao.StreakDao;
import com.app.rappelscarburants.data.local.dao.TaskDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class TaskRepositoryImpl_Factory implements Factory<TaskRepositoryImpl> {
  private final Provider<TaskDao> taskDaoProvider;

  private final Provider<StreakDao> streakDaoProvider;

  private final Provider<CompletionDao> completionDaoProvider;

  private final Provider<BadgeDao> badgeDaoProvider;

  public TaskRepositoryImpl_Factory(Provider<TaskDao> taskDaoProvider,
      Provider<StreakDao> streakDaoProvider, Provider<CompletionDao> completionDaoProvider,
      Provider<BadgeDao> badgeDaoProvider) {
    this.taskDaoProvider = taskDaoProvider;
    this.streakDaoProvider = streakDaoProvider;
    this.completionDaoProvider = completionDaoProvider;
    this.badgeDaoProvider = badgeDaoProvider;
  }

  @Override
  public TaskRepositoryImpl get() {
    return newInstance(taskDaoProvider.get(), streakDaoProvider.get(), completionDaoProvider.get(), badgeDaoProvider.get());
  }

  public static TaskRepositoryImpl_Factory create(Provider<TaskDao> taskDaoProvider,
      Provider<StreakDao> streakDaoProvider, Provider<CompletionDao> completionDaoProvider,
      Provider<BadgeDao> badgeDaoProvider) {
    return new TaskRepositoryImpl_Factory(taskDaoProvider, streakDaoProvider, completionDaoProvider, badgeDaoProvider);
  }

  public static TaskRepositoryImpl newInstance(TaskDao taskDao, StreakDao streakDao,
      CompletionDao completionDao, BadgeDao badgeDao) {
    return new TaskRepositoryImpl(taskDao, streakDao, completionDao, badgeDao);
  }
}
