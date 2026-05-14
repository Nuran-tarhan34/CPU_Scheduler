package model;

import java.util.ArrayList;
import java.util.List;

public class Process {

    private String pid;
    private int arrivalTime;        // Orijinal varış — hiç değişmez
    private int reentryTime;        // I/O'dan dönüş zamanı (scheduler için)
    private List<Integer> burstSequence;
    private int burstIndex;
    private int remainingTime;
    private int completionTime;
    private int turnaroundTime;
    private int waitingTime;

    public Process(String pid, int arrivalTime, List<Integer> burstSequence) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.reentryTime = arrivalTime; // başlangıçta aynı
        this.burstSequence = new ArrayList<>(burstSequence);
        this.burstIndex = 0;
        this.remainingTime = burstSequence.get(0);
    }

    public boolean isFinished() {
        return burstIndex >= burstSequence.size();
    }

    public boolean isOnCPU() {
        return !isFinished() && (burstIndex % 2 == 0);
    }

    public boolean isOnIO() {
        return !isFinished() && (burstIndex % 2 == 1);
    }

    public void advanceBurst() {
        burstIndex++;
        if (!isFinished()) {
            remainingTime = burstSequence.get(burstIndex);
        }
    }

    // I/O'dan dönerken sadece reentryTime güncellenir
    public void setArrivalTimeForReentry(int time) {
        this.reentryTime = time;
    }

    // Scheduler bu metodu kullanır (hem ilk geliş hem I/O dönüşü)
    public int getEffectiveArrivalTime() {
        return reentryTime;
    }

    public String getPid() { return pid; }
    public int getArrivalTime() { return arrivalTime; } // orijinal, değişmez
    public List<Integer> getBurstSequence() { return burstSequence; }
    public int getBurstIndex() { return burstIndex; }
    public int getRemainingTime() { return remainingTime; }
    public void setRemainingTime(int t) { this.remainingTime = t; }
    public int getCompletionTime() { return completionTime; }
    public void setCompletionTime(int t) { this.completionTime = t; }
    public int getTurnaroundTime() { return turnaroundTime; }
    public void setTurnaroundTime(int t) { this.turnaroundTime = t; }
    public int getWaitingTime() { return waitingTime; }
    public void setWaitingTime(int t) { this.waitingTime = t; }
}