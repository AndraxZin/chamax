package chamax;

// Quem abriu o chamado. Composição: o Chamado TEM um Solicitante.
public class Solicitante {
    private String nome;
    private String gerencia;

    public Solicitante(String nome, String gerencia) {
        this.nome = nome;
        this.gerencia = gerencia;
    }

    public String getNome() { return nome; }
    public String getGerencia() { return gerencia; }
}