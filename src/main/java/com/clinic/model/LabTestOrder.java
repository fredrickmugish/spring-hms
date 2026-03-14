package com.clinic.model;

import jakarta.persistence.*;

@Entity
public class LabTestOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Visit visit;

    private String testName;
    private Double price; // set by lab
    private String result;
    private boolean resultReady = false;

    public LabTestOrder() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Visit getVisit() { return visit; }
    public void setVisit(Visit visit) { this.visit = visit; }
    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public boolean isResultReady() { return resultReady; }
    public void setResultReady(boolean resultReady) { this.resultReady = resultReady; }
}
