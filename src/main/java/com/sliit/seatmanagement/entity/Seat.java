package com.sliit.seatmanagement.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "seats")
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer seatId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id")
    private Hall hall;

    private String seatNumber;
    private String type; // Normal, Couple
    private String category; // standard, box
    private String layout; // Front, Middle, Back, Balcony
    private String status; // available, booked, blocked
    private int rowNum;
    private int colNum;
    private BigDecimal price;

    public Seat() {

    }

    public Seat(Hall hall, String seatNumber, String type, String category, String layout,
                String status, int rowNum, int colNum, BigDecimal price) {
        this.hall = hall;
        this.seatNumber = seatNumber;
        this.type = type;
        this.category = category;
        this.layout = layout;
        this.status = status;
        this.rowNum = rowNum;
        this.colNum = colNum;
        this.price = price;
    }

    // Getters & Setters
    public Integer getSeatId() {
        return seatId; }

    public void setSeatId(Integer seatId) {
        this.seatId = seatId; }

    public Hall getHall() {
        return hall; }

    public void setHall(Hall hall) {
        this.hall = hall; }

    public String getSeatNumber() {
        return seatNumber; }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber; }

    public String getType() {
        return type; }

    public void setType(String type) {
        this.type = type; }

    public String getCategory() {
        return category; }

    public void setCategory(String category) {
        this.category = category; }

    public String getLayout() {
        return layout; }

    public void setLayout(String layout) {
        this.layout = layout; }

    public String getStatus() {
        return status; }

    public void setStatus(String status) {
        this.status = status; }

    public int getRowNum() {
        return rowNum; }

    public void setRowNum(int rowNum) {
        this.rowNum = rowNum; }

    public int getColNum() {
        return colNum; }
    public void setColNum(int colNum) {
        this.colNum = colNum; }

    public BigDecimal getPrice() {
        return price; }

    public void setPrice(BigDecimal price) {
        this.price = price; }


}