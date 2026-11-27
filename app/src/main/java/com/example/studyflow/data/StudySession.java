package com.example.studyflow.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sessions")
public class StudySession {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int subjectId;
    public int minutes;
    public long date;
}
