package p8;

import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.Random;

public class Generador {

    public static void main(String[] args)
            throws InterruptedException, InvocationTargetException {

        CanvasEquipamiento canvas = new CanvasEquipamiento();
        EventQueue.invokeAndWait(() -> {
            Frame ventana = new Frame("Estacion de esqui");
            ventana.add(canvas);
            ventana.pack();
            ventana.setResizable(false);
            ventana.setLocationRelativeTo(null);
            ventana.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    System.exit(0);
                }
            });
            ventana.setVisible(true);
        });

        Random rd = new Random();
        Equipamiento equipa = new Equipamiento(canvas);
        Thread[] hilos = new Thread[20];

        for (int i = 0; i < hilos.length; i++) {
            Thread.sleep(rd.nextInt(100, 201));
            if (rd.nextInt(1, 101) > 40) {
                Esquis esqui = new Esquis(i, equipa);
                esqui.setName("E" + i);
                hilos[i] = esqui;
            } else {
                Tabla tabla = new Tabla(i, equipa);
                hilos[i] = new Thread(tabla, "T" + i);
            }
            hilos[i].start();
        }

        for (int i = 0; i < hilos.length; i++) {
            hilos[i].join();
        }
        System.out.println("Todos los clientes han terminado.");
    }
}
