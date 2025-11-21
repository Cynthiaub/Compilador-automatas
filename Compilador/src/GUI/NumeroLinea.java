package GUI;

import java.awt.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Element;

public class NumeroLinea extends JPanel {
    private final JTextArea textArea;
    private final Font fuente = new Font("Consolas", Font.PLAIN, 14);

    public NumeroLinea(JTextArea textArea) {
        this.textArea = textArea;
        setFont(fuente);
        setBackground(new Color(230, 230, 230));
        setForeground(Color.BLACK);

        // 🔥 Cada vez que el documento cambia, se repinta el panel
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                repaint();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                repaint();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                repaint();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(40, textArea.getHeight()); // ancho fijo para la columna de números
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        FontMetrics fm = getFontMetrics(getFont());
        int lineHeight = fm.getHeight();
        int start = textArea.viewToModel(new Point(0, 0));
        int end = textArea.viewToModel(new Point(0, textArea.getHeight()));

        Element root = textArea.getDocument().getDefaultRootElement();
        int startLine = root.getElementIndex(start);
        int endLine = root.getElementIndex(end);

        int y = -textArea.getInsets().top + fm.getAscent();

        for (int i = startLine; i <= endLine; i++) {
            String lineNumber = String.valueOf(i + 1);
            int x = getWidth() - fm.stringWidth(lineNumber) - 5;
            g.drawString(lineNumber, x, y + (i - startLine) * lineHeight);
        }
    }
}
