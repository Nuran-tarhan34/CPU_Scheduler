package scheduler;

import model.Process;
import java.util.List;

public interface Scheduler {

    // Simülatör başlamadan önce süreçleri yükle
    void loadProcesses(List<Process> processes);

    // Her zaman tick'inde simülatör bunu çağırır
    // currentTime: şu anki saat
    // Döndürür: o tick'te CPU'da çalışan sürecin pid'i, boşsa null
    String tick(int currentTime);

    // Simülasyon bitti mi?
    boolean isFinished();

    // Quantum (sadece RR için anlamlı, diğerleri görmezden gelir)
    default void setQuantum(int quantum) {}
}