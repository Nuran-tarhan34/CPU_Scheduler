package scheduler;

import model.Process;
import java.util.ArrayList;
import java.util.List;

public class STCFScheduler implements Scheduler {

    private List<Process> readyQueue = new ArrayList<>();
    private List<Process> allProcesses;
    private Process currentProcess = null;

    @Override
    public void loadProcesses(List<Process> processes) {
        this.allProcesses = processes;
        readyQueue.clear();
        currentProcess = null;
    }

    @Override
    public String tick(int currentTime) {

        for (Process p : allProcesses) {
            if (p.getEffectiveArrivalTime() == currentTime && !p.isFinished() && !readyQueue.contains(p) && p != currentProcess) {
                readyQueue.add(p);
            }
        }

        Process shortest = null;
        for (Process p : readyQueue) {
            if (p.isOnCPU()) {
                if (shortest == null || p.getRemainingTime() < shortest.getRemainingTime()) {
                    shortest = p;
                }
            }
        }

        if (currentProcess != null && shortest != null) {
            if (shortest.getRemainingTime() < currentProcess.getRemainingTime()) {
                readyQueue.add(currentProcess);
                currentProcess = shortest;
                readyQueue.remove(shortest);
            }
        }

        if (currentProcess == null && shortest != null) {
            currentProcess = shortest;
            readyQueue.remove(shortest);
        }

        if (currentProcess != null) {
            currentProcess.setRemainingTime(currentProcess.getRemainingTime() - 1);
            String pid = currentProcess.getPid();

            if (currentProcess.getRemainingTime() == 0) {
                currentProcess.advanceBurst();
                if (currentProcess.isFinished()) {
                    currentProcess.setCompletionTime(currentTime + 1);
                }
                currentProcess = null;
            }

            return pid;
        }

        return null;
    }

    @Override
    public boolean isFinished() {
        if (allProcesses == null) return true;
        for (Process p : allProcesses) {
            if (!p.isFinished()) return false;
        }
        return true;
    }
}