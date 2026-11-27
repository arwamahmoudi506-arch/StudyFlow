package com.example.studyflow.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface SessionDao {
    @Insert
    void insert(StudySession session);

    @Query("SELECT subjectId, SUM(minutes) AS total FROM sessions GROUP BY subjectId")
    LiveData<List<SubjectTotal>> totals();
}
