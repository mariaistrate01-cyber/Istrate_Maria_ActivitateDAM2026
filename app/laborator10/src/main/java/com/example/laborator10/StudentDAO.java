package com.example.laborator10;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface StudentDAO {

    @Insert
    long insert(Student student);

    @Query("SELECT * FROM studenti")
    List<Student> getAll();

    @Query("SELECT * FROM studenti WHERE medie >= :medieMinima")
    List<Student> getStudentiCuMedieMare(double medieMinima);

    @Update
    int update(Student student);

    @Delete
    int delete(Student student);
}