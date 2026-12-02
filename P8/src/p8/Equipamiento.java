package p8;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 *
 * @author ANTONIO
 */
public class Equipamiento {

    private int libreBotas;
    private int libreTraje;
    private int libreEsquis;
    private int libreTablas;

    private int esperaEsquis;
    private int esperaTablas;

    private ReentrantLock mutex;

    private Condition colaBotasEsqui;
    private Condition colaBotasTabla;
    private Condition colaTraje;
    private Condition colaEsquis;
    private Condition colaTablas;

    public Equipamiento() {

        this.libreBotas = 2;
        this.libreTraje = 2;
        this.libreEsquis = 2;
        this.libreTablas = 2;

        this.esperaEsquis = 0;
        this.esperaTablas = 0;

        this.mutex = new ReentrantLock();
        this.colaBotasEsqui = mutex.newCondition();
        this.colaBotasTabla = mutex.newCondition();
        this.colaTraje = mutex.newCondition();
        this.colaEsquis = mutex.newCondition();
        this.colaTablas = mutex.newCondition();
    }

    public void entrarBotasEsqui() throws InterruptedException {

        mutex.lock();

        try {
            esperaEsquis++;
            while (libreBotas == 0 || esperaEsquis < esperaTablas) {
                colaBotasEsqui.await();
            }
            
            System.out.println("Entra ESQUI | Esperando esquis: "
            + esperaEsquis + " | Esperando tablas: "
            + esperaTablas);

            libreBotas--;

        } finally {
            esperaEsquis--;

            avisarBotas();

            mutex.unlock();
        }

    }

    public void entrarBotasTabla() throws InterruptedException {

        mutex.lock();

        try {
            esperaTablas++;
            while (libreBotas == 0 || esperaTablas <= esperaEsquis) {
                colaBotasTabla.await();
            }
            System.out.println("Entra TABLA | Esperando esquis: "
            + esperaEsquis + " | Esperando tablas: "
            + esperaTablas);
            libreBotas--;

        } finally {

            esperaTablas--;

            avisarBotas();

            mutex.unlock();

        }

    }

    public void pasarTraje() throws InterruptedException {

        mutex.lock();

        try {

            while (libreTraje == 0) {
                colaTraje.await();
            }

            libreTraje--;
            libreBotas++;
            
            System.out.println("Plazas libres en BOTAS: " + libreBotas);
            System.out.println("Plazas libres en TRAJE: " + libreTraje);
            
            avisarBotas();

        } finally {

            mutex.unlock();
        }
    }

    public void pasarEsquis() throws InterruptedException {

        mutex.lock();

        try {

            while (libreEsquis == 0) {
                colaEsquis.await();
            }

            libreEsquis--;
            libreTraje++;
            System.out.println("Plazas libres en ESQUIS: " + libreEsquis);
            System.out.println("Plazas libres en TRAJE: " + libreTraje);
            colaTraje.signal();

        } finally {
            mutex.unlock();
        }
    }

    public void pasarTablas() throws InterruptedException {

        mutex.lock();

        try {

            while (libreTablas == 0) {
                colaTablas.await();
            }

            libreTablas--;
            libreTraje++;
            System.out.println("Plazas libres en TABLAS: " + libreTablas);
            System.out.println("Plazas libres en TRAJE: " + libreTraje);
            colaTraje.signal();

        } finally {
            mutex.unlock();
        }
    }

    public void salirEsquis() {

        mutex.lock();

        try {

            libreEsquis++;
            colaEsquis.signal();

        } finally {
            mutex.unlock();
        }

    }

    public void salirTablas() {
        mutex.lock();

        try {
            libreTablas++;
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
