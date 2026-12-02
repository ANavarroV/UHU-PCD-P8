package p8;

import java.util.Random;

/**
 *
 * @author ANTONIO
 */
public class Esquis extends Thread {

    private Equipamiento equipa;
    private int id;

    public Esquis(int id, Equipamiento equipamiento) {
        this.equipa = equipamiento;
        this.id = id;
    }

    @Override
    public void run() {

        Random rd = new Random();

        try {
            equipa.entrarBotasEsqui();
            System.out.println("[Esqui " + id + "] -> Entra en Botas");
            Thread.sleep(rd.nextInt(2000, 3001));

            equipa.pasarTraje();
            System.out.println("[Esqui " + id + "] -> Entra en Traje");
            Thread.sleep(rd.nextInt(2000, 3001));

            equipa.pasarEsquis();
            System.out.println("[Esqui " + id + "] -> Entra en Esquis");
            Thread.sleep(rd.nextInt(2000, 3001));

            equipa.salirEsquis();
            System.out.println("[Esqui " + id + "] -> Sale");
        } catch (InterruptedException ex) {
            System.getLogger(Esquis.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

    }

}
