package com.mahammadjabiulla.smartqrattendance.Models;

import java.io.Serializable;

/**
 * Model class representing student details for ViewAllStudentsActivity.
 */
public class ViewAllStudentsDetailsModel implements Serializable {

    private String studentname;
    private String rollno;
    private String batch;
    private String contactno;
    private String email;
    private String address;
    private String gender;
    private String course;
    private String date_time;
    private String status;



    // Required empty constructor for Firebase deserialization
    public ViewAllStudentsDetailsModel() {
    }

    // Parameterized constructor
    public ViewAllStudentsDetailsModel(String studentname, String rollno, String contactno,
                                       String email, String course, String batch,
                                       String gender, String address, String date_time, String status) {
        this.studentname = studentname;
        this.rollno = rollno;
        this.contactno = contactno;
        this.email = email;
        this.course = course;
        this.batch = batch;
        this.gender = gender;
        this.address = address;
        this.date_time = date_time;
        this.status = status;
    }

    // Getters and Setters
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public String getStudentname() {
        return studentname;
    }

    public void setStudentname(String studentname) {
        this.studentname = studentname;
    }

    public String getRollno() {
        return rollno;
    }

    public void setRollno(String rollno) {
        this.rollno = rollno;
    }

    public String getBatch() {
        return batch;
    }

    public void setBatch(String batch) {
        this.batch = batch;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getDate_time() {
        return date_time;
    }

    public void setDate_time(String date_time) {
        this.date_time = date_time;
    }
}
