package com.app.rappelscarburants.worker;

import androidx.hilt.work.WorkerAssistedFactory;
import androidx.work.ListenableWorker;
import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.codegen.OriginatingElement;
import dagger.hilt.components.SingletonComponent;
import dagger.multibindings.IntoMap;
import dagger.multibindings.StringKey;
import javax.annotation.processing.Generated;

@Generated("androidx.hilt.AndroidXHiltProcessor")
@Module
@InstallIn(SingletonComponent.class)
@OriginatingElement(
    topLevelClass = CompleteTaskWorker.class
)
public interface CompleteTaskWorker_HiltModule {
  @Binds
  @IntoMap
  @StringKey("com.app.rappelscarburants.worker.CompleteTaskWorker")
  WorkerAssistedFactory<? extends ListenableWorker> bind(
      CompleteTaskWorker_AssistedFactory factory);
}
