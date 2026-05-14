package simulation;

import model.Process;
import scheduler.Scheduler;

import java.util.ArrayList;
import java.util.List;

public class Simulator {

    public static class GanttEntry {
        public final int time;
        public final String cpuPid;
        public final String ioPid;

        public GanttEntry(int time, String cpuPid, String ioPid) {
            this.time = time;
            this.cpuPid = cpuPid;
            this.ioPid = ioPid;
        }
    }

    private Scheduler scheduler;
    private List<Process> processes;
    private List<GanttEntry> ganttLog = new ArrayList<>();

    private List<Process> ioQueue = new ArrayList<>();
    private Process currentIOProcess = null;

    private int currentTime = 0;

    public Simulator(Scheduler scheduler, List<Process> processes) {
        this.scheduler = scheduler;
        this.processes = processes;
        this.scheduler.loadProcesses(processes);
    }

    public void runAll() {
        ganttLog.clear();
        currentTime = 0;
        ioQueue.clear();
        currentIOProcess = null;

        int maxTicks = 10000;
        int tick = 0;

        while (!isFinished() && tick < maxTicks) {
            step();
            tick++;
        }

        calculateMetrics();
    }

    public void step() {

        // 1) I/O cihazını yönet
        String ioPid = null;

        if (currentIOProcess != null) {
            currentIOProcess.setRemainingTime(currentIOProcess.getRemainingTime() - 1);
            ioPid = currentIOProcess.getPid();

            if (currentIOProcess.getRemainingTime() == 0) {
                currentIOProcess.advanceBurst();

                if (!currentIOProcess.isFinished()) {
                    currentIOProcess.setArrivalTimeForReentry(currentTime + 1);
                }
                currentIOProcess = null;
            }
        }

        // I/O cihazı boşsa kuyruktan al
        if (currentIOProcess == null && !ioQueue.isEmpty()) {
            currentIOProcess = ioQueue.remove(0);
        }

        // 2) CPU tick'i al
        String cpuPid = scheduler.tick(currentTime);

        // 3) I/O'ya geçmesi gereken süreçleri kuyruğa ekle
        for (Process p : processes) {
            if (!p.isFinished() && p.isOnIO()) {
                if (currentIOProcess != p && !ioQueue.contains(p)) {
                    ioQueue.add(p);
                }
            }
        }

        // 4) Gantt kaydı
        ganttLog.add(new GanttEntry(currentTime, cpuPid, ioPid));

        currentTime++;
    }

    // PUBLIC — MainFrame tarafından kullanılıyor
    public boolean isFinished() {
        for (Process p : processes) {
            if (!p.isFinished()) return false;
        }
        return true;
    }

    // PUBLIC — MainFrame tarafından kullanılıyor
    public void calculateMetrics() {
        for (Process p : processes) {
            int turnaround = p.getCompletionTime() - p.getArrivalTime();
            p.setTurnaroundTime(turnaround);

            int totalCPU = 0;
            List<Integer> seq = p.getBurstSequence();
            for (int i = 0; i < seq.size(); i += 2) {
                totalCPU += seq.get(i);
            }
            p.setWaitingTime(turnaround - totalCPU);
        }
    }

    public double getAverageWaitingTime() {
        double sum = 0;
        for (Process p : processes) sum += p.getWaitingTime();
        return sum / processes.size();
    }

    public double getCpuUtilization() {
        long busyTicks = ganttLog.stream()
                .filter(e -> e.cpuPid != null)
                .count();
        return ganttLog.isEmpty() ? 0 : (busyTicks * 100.0 / ganttLog.size());
    }

    public List<GanttEntry> getGanttLog() { return ganttLog; }
    public List<Process> getProcesses() { return processes; }
    public int getCurrentTime() { return currentTime; }
}