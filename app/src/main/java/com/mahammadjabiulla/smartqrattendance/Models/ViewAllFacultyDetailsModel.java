package com.mahammadjabiulla.smartqrattendance.Models;

import android.content.Context;

import java.io.Serializable;
import java.util.List;

public class ViewAllFacultyDetailsModel implements Serializable {
    private String facultyname;
    private String facultyid;
    private String facultycontactno;
    private String facultyemailid;
    private String facultycourse;
    private String facultybatch;
    private String gender;
    private String facultyaddress;
    private String date_time;

    public ViewAllFacultyDetailsModel() {}



    public ViewAllFacultyDetailsModel(String facultyname, String facultyid, String facultycontactno, String facultyemailid,
                                      String facultycourse, String facultybatch, String gender,
                                      String facultyaddress, String date_time) {
        this.facultyname = facultyname;
        this.facultyid = facultyid;
        this.facultycontactno = facultycontactno;
        this.facultyemailid = facultyemailid;
        this.facultycourse = facultycourse;
        this.facultybatch = facultybatch;
        this.gender = gender;
        this.facultyaddress = facultyaddress;
        this.date_time = date_time;
    }

    public String getFacultyname() { return facultyname; }
    public void setFacultyname(String facultyname) { this.facultyname = facultyname; }

    public String getFacultyid() { return facultyid; }
    public void setFacultyid(String facultyid) { this.facultyid = facultyid; }

    public String getFacultycontactno() { return facultycontactno; }
    public void setFacultycontactno(String facultycontactno) { this.facultycontactno = facultycontactno; }

    public String getFacultyemailid() { return facultyemailid; }
    public void setFacultyemailid(String facultyemailid) { this.facultyemailid = facultyemailid; }

    public String getFacultycourse() { return facultycourse; }
    public void setFacultycourse(String facultycourse) { this.facultycourse = facultycourse; }

    public String getFacultybatch() { return facultybatch; }
    public void setFacultybatch(String facultybatch) { this.facultybatch = facultybatch; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getFacultyaddress() { return facultyaddress; }
    public void setFacultyaddress(String facultyaddress) { this.facultyaddress = facultyaddress; }

    public String getDate_time() { return date_time; }
    public void setDate_time(String date_time) { this.date_time = date_time; }
}
