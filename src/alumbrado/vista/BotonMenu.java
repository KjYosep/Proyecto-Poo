/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.vista;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

/** Boton del menu lateral; se pinta a mano para que se vea igual en cualquier Look and Feel. */
public class BotonMenu extends JButton {

    private static final long serialVersionUID = 1L;
    private boolean activo;
    private boolean encima;

    public BotonMenu(String texto) {
        super(texto);
        setFont(new Font("SansSerif", Font.PLAIN, 14));
        setForeground(Color.WHITE);
        setHorizontalAlignment(LEFT);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(190, 42));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        setMargin(new java.awt.Insets(0, 18, 0, 8));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                encima = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                encima = false;
                repaint();
            }
        });
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
        setFont(getFont().deriveFont(activo ? Font.BOLD : Font.PLAIN));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (activo) {
            g2.setColor(new Color(0x2C6AA3));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(0xFFC857));
            g2.fillRect(0, 0, 4, getHeight());
        } else if (encima) {
            g2.setColor(new Color(0x1B4672));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        g2.setColor(getForeground());
        g2.setFont(getFont());
        int y = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
        g2.drawString(getText(), 18, y);
        g2.dispose();
    }
}
