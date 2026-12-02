package com.example.laborator10;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "studenti")
public class Student {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String nume;
    private String grupa;
    private double medie;

    public Student(long id, String nume, String grupa, double medie) {
        this.id = id;
        this.nume = nume;
        this.grupa = grupa;
        this.medie = medie;
    }

    @Ignore
    public Student(String nume, String grupa, double medie) {
        this.nume = nume;
        this.grupa = grupa;
        this.medie = medie;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getGrupa() {
        return grupa;
    }

    public void setGrupa(String grupa) {
        this.grupa = grupa;
    }

    public double getMedie() {
        return medie;
    }

    public void setMedie(double medie) {
        this.medie = medie;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", nume='" + nume + '\'' +
                ", grupa='" + grupa + '\'' +
                ", medie=" + medie +
                '}';
    }
}