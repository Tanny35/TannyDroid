package com.app.rappelscarburants.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.app.rappelscarburants.data.local.entities.StreakEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class StreakDao_Impl implements StreakDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<StreakEntity> __insertionAdapterOfStreakEntity;

  public StreakDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfStreakEntity = new EntityInsertionAdapter<StreakEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `streaks` (`taskId`,`currentStreak`,`longestStreak`,`lastCompletedDate`,`totalPoints`,`freezesUsedThisMonth`,`freezeResetMonth`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final StreakEntity entity) {
        statement.bindLong(1, entity.getTaskId());
        statement.bindLong(2, entity.getCurrentStreak());
        statement.bindLong(3, entity.getLongestStreak());
        statement.bindString(4, entity.getLastCompletedDate());
        statement.bindLong(5, entity.getTotalPoints());
        statement.bindLong(6, entity.getFreezesUsedThisMonth());
        statement.bindLong(7, entity.getFreezeResetMonth());
      }
    };
  }

  @Override
  public Object upsert(final StreakEntity streak, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfStreakEntity.insert(streak);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<StreakEntity> observeStreak(final long taskId) {
    final String _sql = "SELECT * FROM streaks WHERE taskId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, taskId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"streaks"}, new Callable<StreakEntity>() {
      @Override
      @Nullable
      public StreakEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
          final int _cursorIndexOfCurrentStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStreak");
          final int _cursorIndexOfLongestStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "longestStreak");
          final int _cursorIndexOfLastCompletedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCompletedDate");
          final int _cursorIndexOfTotalPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "totalPoints");
          final int _cursorIndexOfFreezesUsedThisMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "freezesUsedThisMonth");
          final int _cursorIndexOfFreezeResetMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "freezeResetMonth");
          final StreakEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpTaskId;
            _tmpTaskId = _cursor.getLong(_cursorIndexOfTaskId);
            final int _tmpCurrentStreak;
            _tmpCurrentStreak = _cursor.getInt(_cursorIndexOfCurrentStreak);
            final int _tmpLongestStreak;
            _tmpLongestStreak = _cursor.getInt(_cursorIndexOfLongestStreak);
            final String _tmpLastCompletedDate;
            _tmpLastCompletedDate = _cursor.getString(_cursorIndexOfLastCompletedDate);
            final int _tmpTotalPoints;
            _tmpTotalPoints = _cursor.getInt(_cursorIndexOfTotalPoints);
            final int _tmpFreezesUsedThisMonth;
            _tmpFreezesUsedThisMonth = _cursor.getInt(_cursorIndexOfFreezesUsedThisMonth);
            final int _tmpFreezeResetMonth;
            _tmpFreezeResetMonth = _cursor.getInt(_cursorIndexOfFreezeResetMonth);
            _result = new StreakEntity(_tmpTaskId,_tmpCurrentStreak,_tmpLongestStreak,_tmpLastCompletedDate,_tmpTotalPoints,_tmpFreezesUsedThisMonth,_tmpFreezeResetMonth);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getStreak(final long taskId, final Continuation<? super StreakEntity> $completion) {
    final String _sql = "SELECT * FROM streaks WHERE taskId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, taskId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<StreakEntity>() {
      @Override
      @Nullable
      public StreakEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
          final int _cursorIndexOfCurrentStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStreak");
          final int _cursorIndexOfLongestStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "longestStreak");
          final int _cursorIndexOfLastCompletedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCompletedDate");
          final int _cursorIndexOfTotalPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "totalPoints");
          final int _cursorIndexOfFreezesUsedThisMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "freezesUsedThisMonth");
          final int _cursorIndexOfFreezeResetMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "freezeResetMonth");
          final StreakEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpTaskId;
            _tmpTaskId = _cursor.getLong(_cursorIndexOfTaskId);
            final int _tmpCurrentStreak;
            _tmpCurrentStreak = _cursor.getInt(_cursorIndexOfCurrentStreak);
            final int _tmpLongestStreak;
            _tmpLongestStreak = _cursor.getInt(_cursorIndexOfLongestStreak);
            final String _tmpLastCompletedDate;
            _tmpLastCompletedDate = _cursor.getString(_cursorIndexOfLastCompletedDate);
            final int _tmpTotalPoints;
            _tmpTotalPoints = _cursor.getInt(_cursorIndexOfTotalPoints);
            final int _tmpFreezesUsedThisMonth;
            _tmpFreezesUsedThisMonth = _cursor.getInt(_cursorIndexOfFreezesUsedThisMonth);
            final int _tmpFreezeResetMonth;
            _tmpFreezeResetMonth = _cursor.getInt(_cursorIndexOfFreezeResetMonth);
            _result = new StreakEntity(_tmpTaskId,_tmpCurrentStreak,_tmpLongestStreak,_tmpLastCompletedDate,_tmpTotalPoints,_tmpFreezesUsedThisMonth,_tmpFreezeResetMonth);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<Integer> observeTotalStreak() {
    final String _sql = "SELECT SUM(currentStreak) FROM streaks";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"streaks"}, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
