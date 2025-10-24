package br.com.canide.sentinela.models;

import br.com.canide.sentinela.dtos.PrevisionRequestDTO;

import java.time.LocalDateTime;

public class PrevisionModel {
    private Long latitude;
    private Long longitude;
    private String state;
    private Integer numberDaysNoRain;
    private Integer month;
    private Integer day;
    private Integer hours;
    private Integer dayOfWeek;

    public PrevisionModel() {}

    public Long getLatitude() {
        return latitude;
    }

    public void setLatitude(Long latitude) {
        this.latitude = latitude;
    }

    public Long getLongitude() {
        return longitude;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public void setLongitude(Long longitude) {
        this.longitude = longitude;
    }

    public Integer getNumberDaysNoRain() {
        return numberDaysNoRain;
    }

    public void setNumberDaysNoRain(Integer numberDaysNoRain) {
        this.numberDaysNoRain = numberDaysNoRain;
    }

    public void setDate(LocalDateTime date) {
        this.day = date.getDayOfMonth();
        this.month = date.getMonthValue();
        this.hours = date.getHour();
        this.dayOfWeek = date.getDayOfWeek().getValue();
    }

    public Integer getMonth() {
        return month;
    }

    public Integer getDay() {
        return day;
    }

    public Integer getHours() {
        return hours;
    }

    public Integer getDayOfWeek() {
        return dayOfWeek;
    }
}
