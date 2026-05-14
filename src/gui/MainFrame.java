package gui;

import model.Process;
import scheduler.FCFSScheduler;
import scheduler.RoundRobinScheduler;
import scheduler.STCFScheduler;
import scheduler.Scheduler;
import simulation.Simulator;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame implements InputPanel.SimulationListener {

    private InputPanel inputPanel;
    private GanttPanel ganttPanel;
    private StatsPanel statsPanel;

    private Simulator simulator;
    private Timer animationTimer;
    private boolean paused = false;

    public MainFrame() {
        setTitle("CPU Zamanlama Simülatörü — BIL302");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        inputPanel = new InputPanel(this);
        ganttPanel = new GanttPanel();
        statsPanel = new StatsPanel();

        JScrollPane ganttScroll = new JScrollPane(ganttPanel);
        ganttScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        ganttScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        ganttScroll.setBorder(BorderFactory.createTitledBorder("Gantt Şeması (CPU & I/O)"));
        ganttScroll.setPreferredSize(new Dimension(800, 200));

        add(inputPanel,  BorderLayout.NORTH);
        add(ganttScroll, BorderLayout.CENTER);
        add(statsPanel,  BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void onStart(List<Process> processes, String algorithm, int quantum) {
        // Timer varsa durdur
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }

        // Scheduler seç
        Scheduler scheduler;
        switch (algorithm) {
            case "Round Robin":
                RoundRobinScheduler rr = new RoundRobinScheduler();
                rr.setQuantum(quantum);
                scheduler = rr;
                break;
            case "STCF":
                scheduler = new STCFScheduler();
                break;
            default:
                scheduler = new FCFSScheduler();
                break;
        }

        simulator = new Simulator(scheduler, processes);
        paused = false;

        // Her 50ms'de bir tick — animasyonlu simülasyon
        animationTimer = new Timer(50, e -> {
            if (!paused && !simulator.isFinished()) {
                simulator.step();
                ganttPanel.setGanttLog(simulator.getGanttLog());

                if (simulator.isFinished()) {
                    animationTimer.stop();
                    simulator.calculateMetrics();
                    statsPanel.update(
                            simulator.getProcesses(),
                            simulator.getAverageWaitingTime(),
                            simulator.getCpuUtilization()
                    );
                }
            }
        });
        animationTimer.start();
    }

    @Override
    public void onPause() {
        paused = true;
    }

    @Override
    public void onResume() {
        paused = false;
    }

    @Override
    public void onReset() {
        if (animationTimer != null) animationTimer.stop();
        paused = false;
        simulator = null;
        ganttPanel.setGanttLog(null);
        statsPanel.clear();
    }
}