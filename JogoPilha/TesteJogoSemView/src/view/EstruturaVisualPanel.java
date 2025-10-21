package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Timer;

public class EstruturaVisualPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    
    private static final int LARGURA_BLOCO = 100;
    private static final int ALTURA_BLOCO = 40;
    private static final int GAP = 5;
    private static final int MAX_ITENS = 8;
    private static final int PADDING_VERTICAL = 10;

    private Collection<Color> dataSource;
    private boolean ehPilha;

    private Timer animationTimer;
    private double bounceScale = 1.0;
    private Color corAnimada;
    private boolean isBouncing = false;

    public EstruturaVisualPanel(boolean ehPilha) {
        this.ehPilha = ehPilha;
        int alturaTotal = (ALTURA_BLOCO + GAP) * MAX_ITENS + (PADDING_VERTICAL * 2);
        this.setPreferredSize(new Dimension(LARGURA_BLOCO + 20, alturaTotal));
    }

    public void setDataSource(Collection<Color> dataSource) {
        this.dataSource = dataSource;
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int panelWidth = getWidth();
        int x = (panelWidth - LARGURA_BLOCO) / 2;

        // 1. Desenha os contornos
        g2d.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i < MAX_ITENS; i++) {
            int y = ehPilha 
                ? getHeight() - PADDING_VERTICAL - ((i + 1) * (ALTURA_BLOCO + GAP)) + GAP 
                : PADDING_VERTICAL + (i * (ALTURA_BLOCO + GAP));
            g2d.drawRect(x, y, LARGURA_BLOCO, ALTURA_BLOCO);
        }

        // 2. Desenha os blocos
        if (dataSource == null || dataSource.isEmpty()) {
            g2d.dispose();
            return;
        }
        
        // Convertendo para ArrayList, a ordem da Stack é mantida: 
        // index 0 é o fundo da pilha, último index é o topo.
        List<Color> items = new ArrayList<>(dataSource);

        for (int i = 0; i < items.size(); i++) {
            Color cor = items.get(i);
            int yBase;

            if (ehPilha) {
                // LÓGICA CORRIGIDA:
                // O item no índice 'i' da lista (que representa a altura na pilha)
                // é desenhado na posição 'i' a partir da base do painel.
                // i=0 (fundo da pilha) -> desenhado na posição mais baixa.
                // i=1 -> desenhado acima de i=0.
                yBase = getHeight() - PADDING_VERTICAL - ((i + 1) * (ALTURA_BLOCO + GAP)) + GAP;
            } else {
                // Fila é desenhada de cima para baixo. A ordem natural da lista está correta.
                yBase = PADDING_VERTICAL + (i * (ALTURA_BLOCO + GAP));
            }
            
            // Lógica de animação (inalterada)
            if (isBouncing && cor.equals(corAnimada)) {
                int bounceWidth = (int)(LARGURA_BLOCO * bounceScale);
                int bounceHeight = (int)(ALTURA_BLOCO * bounceScale);
                int bounceX = x - (bounceWidth - LARGURA_BLOCO) / 2;
                int bounceY = yBase - (bounceHeight - ALTURA_BLOCO) / 2;
                desenharBloco(g2d, bounceX, bounceY, bounceWidth, bounceHeight, cor);
            } else {
                 desenharBloco(g2d, x, yBase, LARGURA_BLOCO, ALTURA_BLOCO, cor);
            }
        }
        g2d.dispose();
    }
    
    private void desenharBloco(Graphics2D g2d, int x, int y, int w, int h, Color cor) {
        g2d.setColor(cor);
        g2d.fillRect(x, y, w, h);
        g2d.setColor(cor.darker());
        g2d.drawRect(x, y, w, h);
    }
    
    public void iniciarBounce(Color cor) {
        // ADICIONADA UMA VERIFICAÇÃO DE SEGURANÇA
        if (isBouncing) {
            return; // Se já estiver animando, ignora a nova chamada
        }
        
        this.corAnimada = cor;
        this.isBouncing = true;
        this.bounceScale = 1.5;

        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }
        
        animationTimer = new Timer(15, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bounceScale -= 0.04;
                if (bounceScale <= 1.0) {
                    bounceScale = 1.0;
                    isBouncing = false;
                    corAnimada = null;
                    animationTimer.stop();
                }
                repaint();
            }
        });
        animationTimer.start();
    }
}