package gui;

import model.Process;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class InputPanel extends JPanel {

    private DefaultTableModel tableModel;
    private JTable processTable;
    private JComboBox<String> algorithmBox;
    private JSpinner quantumSpinner;
    private JLabel quantumLabel;
    private JButton startButton;
    private JButton pauseButton;
    private JButton resetButton;
    private JTextField pidField;
    private JTextField arrivalField;
    private JTextField burstField;

    private boolean paused = false;

    public interface SimulationListener {
        void onStart(List<Process> processes, String algorithm, int quantum);
        void onPause();
        void onResume();
        void onReset();
    }

    private SimulationListener listener;

    public InputPanel(SimulationListener listener) {
        this.listener = listener;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder("Giriş Yapılandırma"));
        add(buildProcessTablePanel(), BorderLayout.CENTER);
        add(buildControlPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildProcessTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        String[] columns = {"PID", "Varış Zamanı", "Burst Dizisi (cpu,io,cpu,...)"};
        tableModel = new DefaultTableModel(columns, 0);
        processTable = new JTable(tableModel);
        processTable.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(processTable);
        scrollPane.setPreferredSize(new Dimension(500, 150));

        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));

        pidField     = new JTextField(6);
        arrivalField = new JTextField(5);
        burstField   = new JTextField(18);

        pidField.setToolTipText("Örn: P1");
        arrivalField.setToolTipText("Örn: 0");
        burstField.setToolTipText("Örn: 8,15,5  (cpu,io,cpu)");

        JButton addBtn    = new JButton("Ekle");
        JButton removeBtn = new JButton("Sil");

        addPanel.add(new JLabel("PID:"));
        addPanel.add(pidField);
        addPanel.add(new JLabel("Varış:"));
        addPanel.add(arrivalField);
        addPanel.add(new JLabel("Burst Dizisi:"));
        addPanel.add(burstField);
        addPanel.add(addBtn);
        addPanel.add(removeBtn);

        addBtn.addActionListener(e -> addProcess());
        removeBtn.addActionListener(e -> removeSelectedProcess());

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(addPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));

        algorithmBox = new JComboBox<>(new String[]{"FCFS", "Round Robin", "STCF"});
        algorithmBox.addActionListener(e -> updateQuantumState());

        quantumLabel   = new JLabel("Quantum:");
        quantumSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 100, 1));
        quantumSpinner.setPreferredSize(new Dimension(60, 26));

        startButton = new JButton("▶ Başlat");
        pauseButton = new JButton("⏸ Duraklat");
        resetButton = new JButton("↺ Sıfırla");

        startButton.setBackground(new Color(70, 160, 70));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);

        pauseButton.setBackground(new Color(200, 140, 0));
        pauseButton.setForeground(Color.WHITE);
        pauseButton.setFocusPainted(false);
        pauseButton.setEnabled(false); // Başta pasif

        resetButton.setBackground(new Color(180, 80, 70));
        resetButton.setForeground(Color.WHITE);
        resetButton.setFocusPainted(false);

        startButton.addActionListener(e -> startSimulation());

        pauseButton.addActionListener(e -> {
            if (!paused) {
                paused = true;
                pauseButton.setText("▶ Devam");
                pauseButton.setBackground(new Color(70, 160, 70));
                if (listener != null) listener.onPause();
            } else {
                paused = false;
                pauseButton.setText("⏸ Duraklat");
                pauseButton.setBackground(new Color(200, 140, 0));
                if (listener != null) listener.onResume();
            }
        });

        resetButton.addActionListener(e -> {
            paused = false;
            pauseButton.setText("⏸ Duraklat");
            pauseButton.setBackground(new Color(200, 140, 0));
            pauseButton.setEnabled(false);
            startButton.setEnabled(true);
            if (listener != null) listener.onReset();
        });

        panel.add(new JLabel("Algoritma:"));
        panel.add(algorithmBox);
        panel.add(quantumLabel);
        panel.add(quantumSpinner);
        panel.add(startButton);
        panel.add(pauseButton);
        panel.add(resetButton);

        updateQuantumState();
        return panel;
    }

    private void addProcess() {
        String pid     = pidField.getText().trim();
        String arrival = arrivalField.getText().trim();
        String bursts  = burstField.getText().trim();

        if (pid.isEmpty() || arrival.isEmpty() || bursts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen tüm alanları doldurun.", "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Integer.parseInt(arrival);
            String[] parts = bursts.split(",");
            for (String p : parts) Integer.parseInt(p.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Varış zamanı ve burst dizisi sayısal olmalıdır.\nÖrn: 8,15,5", "Format Hatası", JOptionPane.ERROR_MESSAGE);
            return;
        }

        tableModel.addRow(new Object[]{pid, arrival, bursts});
        pidField.setText("");
        arrivalField.setText("");
        burstField.setText("");
    }

    private void removeSelectedProcess() {
        int row = processTable.getSelectedRow();
        if (row >= 0) {
            tableModel.removeRow(row);
        } else {
            JOptionPane.showMessageDialog(this, "Silmek için bir satır seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateQuantumState() {
        boolean isRR = "Round Robin".equals(algorithmBox.getSelectedItem());
        quantumLabel.setEnabled(isRR);
        quantumSpinner.setEnabled(isRR);
    }

    private void startSimulation() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "En az bir süreç ekleyin.", "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<Process> processes = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String pid      = tableModel.getValueAt(i, 0).toString();
            int arrival     = Integer.parseInt(tableModel.getValueAt(i, 1).toString());
            String[] parts  = tableModel.getValueAt(i, 2).toString().split(",");
            List<Integer> seq = new ArrayList<>();
            for (String p : parts) seq.add(Integer.parseInt(p.trim()));
            processes.add(new Process(pid, arrival, seq));
        }

        String algorithm = algorithmBox.getSelectedItem().toString();
        int quantum      = (int) quantumSpinner.getValue();

        pauseButton.setEnabled(true);
        startButton.setEnabled(false);

        if (listener != null) listener.onStart(processes, algorithm, quantum);
    }

    @Override
    public void setEnabled(boolean enabled) {
        startButton.setEnabled(enabled);
    }
}