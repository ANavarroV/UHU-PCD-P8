package p8;

import java.util.Random;

/**
 *
 * @author ANTONIO
 */
public class Tabla implements Runnable{
    
    private int id;
    private Equipamiento equipa;
    
    public Tabla(int id, Equipamiento equipamiento){
        this.id = id;
        this.equipa = equipamiento;
    }

    @Override
    public void run() {
        
        Random rd = new Random();
        
        try {
            equipa.entrarBotasTabla();
            System.out.println("[Tabla " + id + "] -> Entra en Botas");
            Thread.sleep(rd.nextInt(2000, 3001));
            
            equipa.pasarTraje();
            System.out.println("[Tabla " + id + "] -> Entra en Trajes");
            Thread.sleep(rd.nextInt(2000, 3001));
            
            equipa.pasarTablas();
            System.out.println("[Tabla " + id + "] -> Entra en Tablas");
            Thread.sleep(rd.nextInt(2000, 3001));
            
            equipa.salirTablas();
            System.out.println("[Tabla " + id + "] -> Sale");
        } catch (InterruptedException ex) {
            System.getLogger(Tabla.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
    }
    
}
