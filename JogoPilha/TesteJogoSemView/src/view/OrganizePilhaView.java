package view;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

import controller.OrganizePilhaController;
import model.Dificuldade;
import model.minigames.OrganizePilha;
import controller.OrganizePilhaController.GameState;

public class OrganizePilhaView extends JFrame {

    // ... (nenhuma mudança nos atributos da classe)
    private static final long serialVersionUID = 1L;
    private OrganizePilhaController controller;
    private EstruturaVisualPanel pnlPilhaMeta;
    private EstruturaVisualPanel pnlPilhaJogador;
    private EstruturaVisualPanel pnlInventario;
    private JButton btnReiniciar;
    private JLabel lblTimer;
    private Timer renderLoop;
    private boolean jogoAcabouMensagemExibida = false;

    public OrganizePilhaView(OrganizePilhaController controller) {
        // ... (nenhuma mudança no construtor)
        this.controller = controller;
        setTitle("Organize a Pilha");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 800, 600);
        inicializarComponentes();
        vincularEventos();
        iniciarRenderLoop();
    }
    
    private void inicializarComponentes() {
        // ... (nenhuma mudança aqui)
        JPanel contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(contentPane);
        contentPane.setLayout(new BoxLayout(contentPane, BoxLayout.Y_AXIS));

        JPanel pnlSuperior = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        lblTimer = new JLabel("Tempo: " + controller.getTempoRestante());
        lblTimer.setFont(new Font("Tahoma", Font.BOLD, 16));
        btnReiniciar = new JButton("Reiniciar");
        pnlSuperior.add(lblTimer);
        pnlSuperior.add(btnReiniciar);
        contentPane.add(pnlSuperior);
        
        JPanel pnlJogo = new JPanel(new GridLayout(1, 3, 20, 20));
        pnlJogo.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        pnlPilhaMeta = new EstruturaVisualPanel(true);
        pnlPilhaMeta.setBorder(new TitledBorder(null, "Meta", TitledBorder.CENTER, TitledBorder.TOP));
        
        pnlPilhaJogador = new EstruturaVisualPanel(true);
        pnlPilhaJogador.setBorder(new TitledBorder(null, "Sua Pilha", TitledBorder.CENTER, TitledBorder.TOP));
        
        pnlInventario = new EstruturaVisualPanel(false);
        pnlInventario.setBorder(new TitledBorder(null, "Inventário", TitledBorder.CENTER, TitledBorder.TOP));
        
        pnlJogo.add(pnlPilhaMeta);
        pnlJogo.add(pnlPilhaJogador);
        pnlJogo.add(pnlInventario);
        contentPane.add(pnlJogo);
    }

    private void vincularEventos() {
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                OrganizePilha model = controller.getModel();
                
                if (e.getButton() == MouseEvent.BUTTON1) { // Mover para inventário
                    if (!model.getPilhaJogador().isEmpty()) {
                        Color corMovida = model.getPilhaJogador().peek(); // Pega a cor ANTES de mover
                        controller.executarAcaoPilhaParaInventario();
                        pnlInventario.iniciarBounce(corMovida); // ANIMAÇÃO MOVIDA PARA CÁ
                    }
                } else if (e.getButton() == MouseEvent.BUTTON3) { // Mover para pilha
                    if (!model.getInventario().isEmpty()) {
                        Color corMovida = model.getInventario().peek(); // Pega a cor ANTES de mover
                        controller.executarAcaoInventarioParaPilha();
                        pnlPilhaJogador.iniciarBounce(corMovida); // ANIMAÇÃO MOVIDA PARA CÁ
                    }
                }
            }
        });

        btnReiniciar.addActionListener(e -> {
            controller.reiniciarJogo();
            jogoAcabouMensagemExibida = false;
        });
    }

    private void iniciarRenderLoop() {
        renderLoop = new Timer(16, e -> atualizarComponentes());
        renderLoop.start();
    }

    private void atualizarComponentes() {
        OrganizePilha model = controller.getModel();
        
        pnlPilhaMeta.setDataSource(model.getPilhaMeta());
        pnlPilhaJogador.setDataSource(model.getPilhaJogador());
        pnlInventario.setDataSource(model.getInventario());
        
        // A CHAMADA DE ANIMAÇÃO FOI REMOVIDA DESTA ÁREA
        
        lblTimer.setText("Tempo: " + controller.getTempoRestante());
        
        GameState estadoAtual = controller.getGameState();
        if (estadoAtual != GameState.JOGANDO && !jogoAcabouMensagemExibida) {
            jogoAcabouMensagemExibida = true;
            if (estadoAtual == GameState.VITORIA) {
                JOptionPane.showMessageDialog(this, "Parabéns, você venceu! Pontuação: " + model.getPontuacao(), "Vitória!", JOptionPane.INFORMATION_MESSAGE);
            } else if (estadoAtual == GameState.DERROTA) {
                 JOptionPane.showMessageDialog(this, "O tempo acabou! Tente novamente.", "Fim de Jogo", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
    
    public static void main(String[] args) {
        // 1. Cria o Model (os dados)
        OrganizePilha model = new OrganizePilha(Dificuldade.FACIL);
        
        // 2. Cria o Controller (a lógica), passando o model para ele
        OrganizePilhaController controller = new OrganizePilhaController(model);
        
        // 3. Cria a View (a interface), passando o controller para ela
        OrganizePilhaView view = new OrganizePilhaView(controller);
        
        // 4. Torna a janela visível
        view.setVisible(true);
    }
}