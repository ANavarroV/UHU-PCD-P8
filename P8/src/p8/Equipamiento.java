package p8;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import static p8.CanvasEquipamiento.Lugar.*;

public class Equipamiento {

    private int libreBotas, libreTraje, libreEsquis, libreTablas;
    private int esperaEsquis, esperaTablas;
    private final ReentrantLock mutex;
    private final Condition colaBotasEsqui, colaBotasTabla;
    private final Condition colaTraje, colaEsquis, colaTablas;
    private final CanvasEquipamiento canvas;

    public Equipamiento(CanvasEquipamiento canvas) {
        this.canvas = canvas;
        libreBotas = libreTraje = libreEsquis = libreTablas = 2;
        esperaEsquis = esperaTablas = 0;
        mutex = new ReentrantLock();
        colaBotasEsqui = mutex.newCondition();
        colaBotasTabla = mutex.newCondition();
        colaTraje = mutex.newCondition();
        colaEsquis = mutex.newCondition();
        colaTablas = mutex.newCondition();
    }

    public void entrarBotasEsqui() throws InterruptedException {
        mutex.lock();
        try {
            esperaEsquis++;
            while (libreBotas == 0 || esperaEsquis < esperaTablas) {
                canvas.esperar(COLA_BOTAS_ESQUI);
                colaBotasEsqui.await();
            }
            libreBotas--;
            canvas.mover(null, COLA_BOTAS_ESQUI, BOTAS);
        } finally {
            esperaEsquis--;
            canvas.quitarEspera(COLA_BOTAS_ESQUI);
            avisarBotas();
            mutex.unlock();
        }
    }

    public void entrarBotasTabla() throws InterruptedException {
        mutex.lock();
        try {
            esperaTablas++;
            while (libreBotas == 0 || esperaTablas <= esperaEsquis) {
                canvas.esperar(COLA_BOTAS_TABLA);
                colaBotasTabla.await();
            }
            libreBotas--;
            canvas.mover(null, COLA_BOTAS_TABLA, BOTAS);
        } finally {
            esperaTablas--;
            canvas.quitarEspera(COLA_BOTAS_TABLA);
            avisarBotas();
            mutex.unlock();
        }
    }

    public void pasarTraje() throws InterruptedException {
        mutex.lock();
        try {
            while (libreTraje == 0) {
                canvas.esperar(COLA_TRAJE);
                colaTraje.await();
            }
            libreTraje--;
            libreBotas++;
            canvas.mover(BOTAS, COLA_TRAJE, TRAJE);
            avisarBotas();
        } finally {
            canvas.quitarEspera(COLA_TRAJE);
            mutex.unlock();
        }
    }

    public void pasarEsquis() throws InterruptedException {
        mutex.lock();
        try {
            while (libreEsquis == 0) {
                canvas.esperar(COLA_ESQUIS);
                colaEsquis.await();
            }
            libreEsquis--;
            libreTraje++;
            canvas.mover(TRAJE, COLA_ESQUIS, ESQUIS);
            colaTraje.signal();
        } finally {
            canvas.quitarEspera(COLA_ESQUIS);
            mutex.unlock();
        }
    }

    public void pasarTablas() throws InterruptedException {
        mutex.lock();
        try {
            while (libreTablas == 0) {
                canvas.esperar(COLA_TABLAS);
                colaTablas.await();
            }
            libreTablas--;
            libreTraje++;
            canvas.mover(TRAJE, COLA_TABLAS, TABLAS);
            colaTraje.signal();
        } finally {
            canvas.quitarEspera(COLA_TABLAS);
            mutex.unlock();
        }
    }

    public void salirEsquis() {
        mutex.lock();
        try {
            libreEsquis++;
            canvas.mover(ESQUIS, null, null);
            colaEsquis.signal();
        } finally {
            mutex.unlock();
        }
    }

    public void salirTablas() {
        mutex.lock();
        try {
            libreTablas++;
            canvas.mover(TABLAS, null, null);
            colaTablas.signal();
        } finally {
            mutex.unlock();
        }
    }

    private void avisarBotas() {
        if (libreBotas > 0) {
            if (esperaEsquis < esperaTablas) {
                colaBotasTabla.signal();
            } else if (esperaEsquis > 0) {
                colaBotasEsqui.signal();
            }
        }
    }
}
