package com.mahammadjabiulla.smartqrattendance.Models;
public class AttendanceStatusModel {

    private String studentname;
    private String rollno;
    private String status;
    private String date;
    private String contactno;
    private String email;

    public String getDate() {
        return date;
    }

    public String getContactno() {
        return contactno;
    }

    public void setContactno(String contactno) {
        this.contactno = contactno;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setDate(String date) {
        this.date = date;
    }


    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    private String gender;



    public AttendanceStatusModel(String name, String rollno, String status, String gender,String date,String contactno,String email) {
        this.studentname = name;
        this.rollno = rollno;
        this.status = status;
        this.gender = gender;
        this.date = date;
        this.contactno = contactno;
        this.email = email;

    }
    public void setRollno(String rollno) {
        this.rollno = rollno;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setStudentname(String studentname) {
        this.studentname = studentname;
    }



    public AttendanceStatusModel() {}  // Required for Firebase

    public String getStudentname() {
        return studentname;
    }

    public String getRollno() {
        return rollno;
    }

    public String getStatus() {
        return status;
    }



}


