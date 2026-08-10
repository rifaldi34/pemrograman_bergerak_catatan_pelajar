package com.rifaldi.PelajarTaskManager.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TaskDao {

    @Query("SELECT * FROM activities ORDER BY id DESC")
    List<TaskEntity> getAllTasks();

    @Query("SELECT * FROM activities WHERE id = :id LIMIT 1")
    TaskEntity getTaskById(int id);

    @Insert
    long insert(TaskEntity task);

    @Update
    void update(TaskEntity task);

    @Delete
    void delete(TaskEntity task);

    @Query("DELETE FROM activities")
    void deleteAll();
}
