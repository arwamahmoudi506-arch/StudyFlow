package com.example.studyflow.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "exams")
public class Exam {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public int subjectId;
    public long date;
}
