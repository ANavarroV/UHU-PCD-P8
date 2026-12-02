package p8;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Set;

public class CanvasEquipamiento extends Canvas {

    public enum Lugar {
        BOTAS, TRAJE, ESQUIS, TABLAS,
        COLA_BOTAS_ESQUI, COLA_BOTAS_TABLA,
        COLA_TRAJE, COLA_ESQUIS, COLA_TABLAS
    }

    private final EnumMap<Lugar, Set<String>> clientes = new EnumMap<>(Lugar.class);
    private final Color azul = new Color(37, 99, 235);
    private final Color naranja = new Color(194, 92, 12);
    private final Color tinta = new Color(35, 48, 65);

    public CanvasEquipamiento() {
        setPreferredSize(new Dimension(920, 520));
        for (Lugar lugar : Lugar.values()) {
            clientes.put(lugar, new LinkedHashSet<>());
        }
    }

    // Estas operaciones se solicitan desde Equipamiento bajo su mutex.
    // Las listas gráficas solo se modifican en el hilo de eventos de AWT.
    public void esperar(Lugar cola) {
        String nombre = Thread.currentThread().getName();
        actualizar(() -> clientes.get(cola).add(nombre));
    }

    public void quitarEspera(Lugar cola) {
        String nombre = Thread.currentThread().getName();
        actualizar(() -> clientes.get(cola).remove(nombre));
    }

    public void mover(Lugar origen, Lugar cola, Lugar destino) {
        String nombre = Thread.currentThread().getName();
        actualizar(() -> {
            if (origen != null) clientes.get(origen).remove(nombre);
            if (cola != null) clientes.get(cola).remove(nombre);
            if (destino != null) clientes.get(destino).add(nombre);
        });
    }

    private void actualizar(Runnable cambio) {
        EventQueue.invokeLater(() -> {
            cambio.run();
            repaint();
        });
    }

    @Override
    public void update(Graphics g) {
        paint(g);
    }

    @Override
    public void paint(Graphics g) {
        if (getWidth() <= 0 || getHeight() <= 0) return;
        BufferedImage imagen = new BufferedImage(getWidth(), getHeight(),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D p = imagen.createGraphics();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        p.setColor(new Color(239, 244, 249));
        p.fillRect(0, 0, getWidth(), getHeight());

        texto(p, "ALQUILER DE EQUIPAMIENTO", 24, 34, 24);
        texto(p, "Colas de entrada a botas", 24, 58, 14);
        cola(p, Lugar.COLA_BOTAS_ESQUI, "Esquis", 24, 68, 428, 110);
        cola(p, Lugar.COLA_BOTAS_TABLA, "Tablas", 468, 68, 428, 110);

        texto(p, "Puestos de equipamiento (2 plazas por zona)", 24, 207, 16);
        puesto(p, Lugar.BOTAS, "BOTAS", 24, 220);
        puesto(p, Lugar.TRAJE, "TRAJE", 248, 220);
        puesto(p, Lugar.ESQUIS, "ESQUIS", 472, 220);
        puesto(p, Lugar.TABLAS, "TABLAS", 696, 220);

        texto(p, "Esperas para avanzar (el cliente conserva su puesto anterior)",
                24, 355, 14);
        cola(p, Lugar.COLA_TRAJE, "Hacia traje", 24, 366, 280, 100);
        cola(p, Lugar.COLA_ESQUIS, "Hacia esquis", 320, 366, 280, 100);
        cola(p, Lugar.COLA_TABLAS, "Hacia tablas", 616, 366, 280, 100);

        ficha(p, "E", 24, 480);
        texto(p, "Cliente de esquis", 67, 497, 13);
        ficha(p, "T", 225, 480);
        texto(p, "Cliente de tablas", 268, 497, 13);
        p.dispose();
        g.drawImage(imagen, 0, 0, this);
    }

    private void panel(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 14, 14);
        g.setColor(new Color(194, 205, 217));
        g.drawRoundRect(x, y, w, h, 14, 14);
    }

    private void cola(Graphics2D g, Lugar lugar, String titulo,
            int x, int y, int w, int h) {
        panel(g, x, y, w, h);
        Set<String> lista = clientes.get(lugar);
        texto(g, titulo + "  |  En espera: " + lista.size(), x + 12, y + 23, 14);
        int columnas = (w - 24) / 40;
        int i = 0;
        for (String nombre : lista) {
            ficha(g, nombre, x + 12 + (i % columnas) * 40,
                    y + 34 + (i / columnas) * 32);
            i++;
        }
    }

    private void puesto(Graphics2D g, Lugar lugar, String titulo, int x, int y) {
        panel(g, x, y, 200, 104);
        Set<String> lista = clientes.get(lugar);
        texto(g, titulo, x + 12, y + 23, 16);
        texto(g, "Libres: " + (2 - lista.size()) + "/2", x + 12, y + 44, 13);
        String[] nombres = lista.toArray(new String[0]);
        for (int i = 0; i < 2; i++) {
            int px = x + 12 + i * 90;
            if (i < nombres.length) {
                ficha(g, nombres[i], px, y + 58);
            } else {
                g.setColor(new Color(230, 236, 242));
                g.fillRoundRect(px, y + 58, 35, 26, 7, 7);
                texto(g, "-", px + 14, y + 76, 13);
            }
        }
    }

    private void ficha(Graphics2D g, String nombre, int x, int y) {
        g.setColor(nombre.startsWith("E") ? azul : naranja);
        g.fillRoundRect(x, y, 35, 26, 7, 7);
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        g.setColor(Color.WHITE);
        int ancho = g.getFontMetrics().stringWidth(nombre);
        g.drawString(nombre, x + (35 - ancho) / 2, y + 17);
    }

    private void texto(Graphics2D g, String s, int x, int y, int tam) {
        g.setColor(tinta);
        g.setFont(new Font("SansSerif", Font.BOLD, tam));
        g.drawString(s, x, y);
    }
}
