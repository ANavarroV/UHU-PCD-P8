package p8;

import java.util.Random;

/**
 *
 * @author ANTONIO
 */
public class Generador {

    public static void main(String[] args) throws InterruptedException {
        
        Random rd = new Random();
        Equipamiento equipa = new Equipamiento();
        Thread[] hilos = new Thread[20];
        
        for (int i = 0; i < hilos.length; i++) {
            
            Thread.sleep(rd.nextInt(100,201));
            
            if(rd.nextInt(1, 101) > 40){
                Esquis esqui = new Esquis(i, equipa);
                hilos[i] = esqui;
                esqui.start();
                
            } else {
                Tabla tabla = new Tabla(i, equipa);
                Thread hilo = new Thread(tabla);
                hilos[i] = hilo;
                hilo.start();
            }
            
        }
        
        for (int i = 0; i < hilos.length; i++) {
            hilos[i].join();
        }
        
    }
    
}
