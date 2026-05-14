package scheduler;

import model.Process;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class FCFSScheduler implements Scheduler {

    private Queue<Process> readyQueue = new LinkedList<>();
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

        if (currentProcess == null && !readyQueue.isEmpty()) {
            currentProcess = readyQueue.poll();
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