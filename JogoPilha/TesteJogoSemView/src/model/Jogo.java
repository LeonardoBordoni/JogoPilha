package model;

/**
 * Classe abstrata que serve como base para todos os minijogos.
 * Define os atributos e comportamentos comuns que cada jogo deve implementar.
 * 
 * @GabrielEsteveAqui
 */
public abstract class Jogo {
    protected String nome;             // É o nome do jogo uai
    protected Dificuldade dificuldade; // É um enum
    protected EstruturaDados estrutura;  // qual estrutura usa
    protected String descricao;        // descricao do jogo
    protected String instrucoes;       // instrucoes de como jogar
    protected int pontuacao;           // pontos dos jogos

    protected Jogo(String nome, Dificuldade dificuldade,
            EstruturaDados estrutura, String descricao,
            String instrucoes) {
        this.nome = nome;
        this.dificuldade = dificuldade;
        this.estrutura = estrutura;
        this.descricao = descricao;
        this.instrucoes = instrucoes;
        this.pontuacao = 0;
    }

    // Getters
    public String getNome() {
        return nome;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public EstruturaDados getEstrutura() {
        return estrutura;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    // --- MÉTODOS QUE OS JOGOS TEM QUE IMPLEMENTAR ---

    /**
     * Contém a lógica de inicialização ou reinicialização do estado do jogo.
     * Deve ser implementado por cada minijogo.
     */
    public abstract void iniciar();

    /**
     * Calcula a pontuação final do jogador.
     * A fórmula pode variar por jogo, mas geralmente considera o tempo e a dificuldade.
     * 
     * @param pontosMarcados Pontos baseados em ações do jogador.
     * @param tempoSobrando Tempo restante no timer.
     * @return A pontuação final calculada.
     */
    public abstract int calcularPontuacao(int pontosMarcados, int tempoSobrando);

    /**
     * Retorna a estrutura de dados principal utilizada no jogo.
     * 
     * @return O enum EstruturaDados associado.
     */
    public abstract EstruturaDados getEstruturaAssociada();
}