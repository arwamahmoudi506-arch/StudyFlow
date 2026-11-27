package com.example.studyflow.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ExamDao {
    @Insert
    void insert(Exam exam);

    @Update
    void update(Exam exam);

    @Delete
    void delete(Exam exam);

    @Query("SELECT * FROM exams ORDER BY date ASC")
    LiveData<List<Exam>> getAll();

    @Query("SELECT * FROM exams ORDER BY date ASC")
    List<Exam> getAllNow();
}
