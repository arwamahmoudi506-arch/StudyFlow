package com.example.studyflow.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "subjects")
public class Subject {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public int color;
    public int difficulty; // 1 easy, 2 medium, 3 hard
}
