package gui;

import simulation.Simulator.GanttEntry;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GanttPanel extends JPanel {

    private List<GanttEntry> ganttLog;
    private Map<String, Color> colorMap = new HashMap<>();

    private static final int ROW_HEIGHT = 40;
    private static final int CELL_WIDTH = 30;
    private static final int LABEL_WIDTH = 60;
    private static final int TOP_MARGIN = 20;
    private static final int ROW_GAP = 20;

    private static final Color[] COLORS = {
            new Color(70, 130, 180),   // steel blue
            new Color(220, 100, 80),   // kırmızımsı
            new Color(80, 180, 100),   // yeşil
            new Color(200, 160, 60),   // sarı
            new Color(160, 80, 200),   // mor
            new Color(60, 180, 200),   // cyan
            new Color(220, 140, 60),   // turuncu
            new Color(180, 80, 120),   // pembe
    };

    private int colorIndex = 0;

    public GanttPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 180));
    }

    public void setGanttLog(List<GanttEntry> log) {
        this.ganttLog = log;
        // Renkleri ata
        colorMap.clear();
        colorIndex = 0;
        if (log != null) {
            for (GanttEntry e : log) {
                assignColor(e.cpuPid);
                assignColor(e.ioPid);
            }
        }
        // Panel genişliğini güncelle
        if (log != null && !log.isEmpty()) {
            int width = LABEL_WIDTH + log.size() * CELL_WIDTH + 40;
            setPreferredSize(new Dimension(width, 180));
        }
        revalidate();
        repaint();
    }

    private void assignColor(String pid) {
        if (pid != null && !colorMap.containsKey(pid)) {
            colorMap.put(pid, COLORS[colorIndex % COLORS.length]);
            colorIndex++;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (ganttLog == null || ganttLog.isEmpty()) {
            g.setColor(Color.GRAY);
            g.drawString("Simülasyon başlatıldığında Gantt şeması burada görünecek.", 20, 80);
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cpuY = TOP_MARGIN;
        int ioY  = TOP_MARGIN + ROW_HEIGHT + ROW_GAP + 15;

        // --- Satır etiketleri ---
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.setColor(Color.BLACK);
        g2.drawString("CPU", 5, cpuY + ROW_HEIGHT / 2 + 5);
        g2.drawString("I/O", 5, ioY + ROW_HEIGHT / 2 + 5);

        // --- Hücreleri çiz ---
        for (int i = 0; i < ganttLog.size(); i++) {
            GanttEntry entry = ganttLog.get(i);
            int x = LABEL_WIDTH + i * CELL_WIDTH;

            // CPU hücresi
            drawCell(g2, x, cpuY, entry.cpuPid);

            // I/O hücresi
            drawCell(g2, x, ioY, entry.ioPid);
        }

        // --- Zaman ekseni ---
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.setColor(Color.BLACK);

        int timeAxisY = ioY + ROW_HEIGHT + 8;
        int step = Math.max(1, ganttLog.size() / 20); // çok kalabalık olmasın

        for (int i = 0; i <= ganttLog.size(); i++) {
            if (i % step == 0) {
                int x = LABEL_WIDTH + i * CELL_WIDTH;
                g2.drawLine(x, timeAxisY - 3, x, timeAxisY + 3);
                g2.drawString(String.valueOf(i), x - 3, timeAxisY + 15);
            }
        }

        // --- Legend ---
        drawLegend(g2, 10, ioY + ROW_HEIGHT + 30);
    }

    private void drawCell(Graphics2D g2, int x, int y, String pid) {
        if (pid != null) {
            Color c = colorMap.getOrDefault(pid, Color.LIGHT_GRAY);
            g2.setColor(c);
            g2.fillRect(x, y, CELL_WIDTH, ROW_HEIGHT);
            g2.setColor(c.darker());
            g2.drawRect(x, y, CELL_WIDTH, ROW_HEIGHT);
            // Pid yazısı
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (CELL_WIDTH - fm.stringWidth(pid)) / 2;
            int ty = y + ROW_HEIGHT / 2 + fm.getAscent() / 2 - 2;
            g2.drawString(pid, tx, ty);
        } else {
            // Boş hücre
            g2.setColor(new Color(230, 230, 230));
            g2.fillRect(x, y, CELL_WIDTH, ROW_HEIGHT);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawRect(x, y, CELL_WIDTH, ROW_HEIGHT);
        }
    }

    private void drawLegend(Graphics2D g2, int x, int y) {
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        int cx = x;
        for (Map.Entry<String, Color> entry : colorMap.entrySet()) {
            g2.setColor(entry.getValue());
            g2.fillRect(cx, y, 14, 14);
            g2.setColor(Color.BLACK);
            g2.drawRect(cx, y, 14, 14);
            g2.drawString(entry.getKey(), cx + 18, y + 12);
            cx += 50;
        }
    }
}