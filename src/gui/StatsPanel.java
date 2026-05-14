package gui;

import model.Process;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StatsPanel extends JPanel {

    private DefaultTableModel tableModel;
    private JLabel avgWaitingLabel;
    private JLabel cpuUtilLabel;

    public StatsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder("İstatistikler ve Metrikler"));

        // --- Tablo ---
        String[] columns = {"PID", "Varış", "Bitiş", "Turnaround", "Bekleme"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // Tablo sadece okunur
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);

        // Sütun genişlikleri
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(60);
        table.getColumnModel().getColumn(2).setPreferredWidth(60);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(400, 150));
        add(scrollPane, BorderLayout.CENTER);

        // --- Özet ortalamalar ---
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 6));
        summaryPanel.setBorder(BorderFactory.createEtchedBorder());

        avgWaitingLabel = new JLabel("Ort. Bekleme Süresi: -");
        cpuUtilLabel    = new JLabel("CPU Kullanım %: -");

        avgWaitingLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        cpuUtilLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        summaryPanel.add(avgWaitingLabel);
        summaryPanel.add(cpuUtilLabel);
        add(summaryPanel, BorderLayout.SOUTH);
    }

    // Simülasyon bittikten sonra çağrılır
    public void update(List<Process> processes, double avgWaiting, double cpuUtil) {
        tableModel.setRowCount(0); // Tabloyu temizle

        for (Process p : processes) {
            tableModel.addRow(new Object[]{
                    p.getPid(),
                    p.getArrivalTime(),
                    p.getCompletionTime(),
                    p.getTurnaroundTime(),
                    p.getWaitingTime()
            });
        }

        avgWaitingLabel.setText(String.format("Ort. Bekleme Süresi: %.2f ms", avgWaiting));
        cpuUtilLabel.setText(String.format("CPU Kullanım %%: %.1f%%", cpuUtil));
    }

    // Sıfırla
    public void clear() {
        tableModel.setRowCount(0);
        avgWaitingLabel.setText("Ort. Bekleme Süresi: -");
        cpuUtilLabel.setText("CPU Kullanım %: -");
    }
}