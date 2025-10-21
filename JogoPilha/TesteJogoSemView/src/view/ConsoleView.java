package view;

import java.util.Scanner;
import controller.OrganizePilhaController;
import controller.OrganizePilhaController.GameState;
import model.Dificuldade;
import model.minigames.OrganizePilha;

/**
 * Uma implementação alternativa de View que roda inteiramente no console.
 * Ela usa o mesmo Controller e Model da versão gráfica, demonstrando
 * a separação das camadas.
 */
public class ConsoleView {

    private OrganizePilhaController controller;
    private Scanner scanner;

    public ConsoleView(OrganizePilhaController controller) {
        this.controller = controller;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Inicia e gerencia o loop principal do jogo no console.
     */
    public void iniciarJogo() {
        System.out.println("=============================================");
        System.out.println("    BEM-VINDO AO ORGANIZE A PILHA (CONSOLE)    ");
        System.out.println("=============================================");
        
        darInstrucoes();

        // O loop principal do jogo continua enquanto o estado for "JOGANDO"
        while (controller.getGameState() == GameState.JOGANDO) {
            desenharEstadoDoJogo();
            processarInputDoUsuario();
            
            // Uma pequena pausa para o loop não rodar rápido demais e sobrecarregar o console
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // Exibe o resultado final do jogo quando o loop termina
        exibirResultadoFinal();
        
        scanner.close();
    }

    /**
     * Imprime o estado atual do jogo (pilhas, inventário e tempo) no console.
     */
    private void desenharEstadoDoJogo() {
        OrganizePilha model = controller.getModel();
        System.out.println("\n---------------------------------------------");
        System.out.println(" Tempo Restante: " + controller.getTempoRestante());
        System.out.println("---------------------------------------------");
        System.out.println(" META:       " + formatarEstrutura(model.getPilhaMeta()));
        System.out.println(" SUA PILHA:  " + formatarEstrutura(model.getPilhaJogador()));
        System.out.println(" INVENTÁRIO: " + formatarEstrutura(model.getInventario()));
        System.out.println("---------------------------------------------");
    }

    /**
     * Espera por um comando do usuário e o traduz em uma chamada para o Controller.
     */
    private void processarInputDoUsuario() {
        System.out.print("Sua jogada (e, d, reiniciar, sair): ");
        String input = scanner.nextLine();

        // Este bloco é o equivalente do "addMouseListener" da versão gráfica.
        // Ele "escuta" o usuário e chama o método apropriado no Controller.
        switch (input.toLowerCase()) {
            case "e":
                controller.executarAcaoPilhaParaInventario();
                break;
            case "d":
                controller.executarAcaoInventarioParaPilha();
                break;
            case "reiniciar":
                controller.reiniciarJogo();
                System.out.println("\n>> JOGO REINICIADO! <<");
                darInstrucoes();
                break;
            case "sair":
                // Força a saída do loop mudando o estado do jogo (uma forma de fazer isso)
                // ou simplesmente parando o timer e quebrando o loop.
                // Aqui, vamos apenas parar o timer para encerrar.
                System.out.println("Saindo do jogo...");
                while(controller.getGameState() == GameState.JOGANDO) {
                    // Simula o tempo passando para forçar a derrota e sair do loop
                    try { Thread.sleep(1000); } catch (InterruptedException e) {}
                }
                break;
            default:
                System.out.println("!! Comando inválido. Tente novamente.");
                break;
        }
    }

    private void darInstrucoes() {
        System.out.println("\nInstruções:");
        System.out.println(" 'e' -> Move o item do topo da SUA PILHA para o INVENTÁRIO.");
        System.out.println(" 'd' -> Move o item da frente do INVENTÁRIO para o topo da SUA PILHA.");
    }
    
    private void exibirResultadoFinal() {
        System.out.println("\n================ FIM DE JOGO ================");
        if (controller.getGameState() == GameState.VITORIA) {
            System.out.println("      PARABÉNS, VOCÊ VENCEU!      ");
            System.out.println(" Pontuação final: " + controller.getModel().getPontuacao());
        } else if (controller.getGameState() == GameState.DERROTA) {
            System.out.println("      TEMPO ESGOTADO! VOCÊ PERDEU.      ");
        }
        System.out.println("=============================================");
    }
    
    /**
     * Um método auxiliar para formatar a saída das coleções, limpando colchetes e vírgulas.
     */
    private String formatarEstrutura(Object estrutura) {
        return estrutura.toString()
            .replace("[", "")
            .replace("]", "")
            .replace(",", " <-"); // Adiciona setas para indicar a ordem
    }
    
    /**
     * Ponto de entrada para a versão de console do jogo.
     */
    public static void main(String[] args) {
        // 1. Cria o Model (os dados)
        OrganizePilha model = new OrganizePilha(Dificuldade.FACIL);
        
        // 2. Cria o Controller (a lógica), passando o model para ele
        OrganizePilhaController controller = new OrganizePilhaController(model);
        
        // 3. Cria a ConsoleView, passando o controller para ela
        ConsoleView consoleView = new ConsoleView(controller);
        
        // 4. Inicia o jogo
        consoleView.iniciarJogo();
    }
}