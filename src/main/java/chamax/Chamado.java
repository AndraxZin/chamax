package chamax;

// Classe mãe ABSTRATA: não existe chamado genérico, só TIC ou Sistemas.
public abstract class Chamado implements Priorizavel {
    private int numero;               // sem setter: quem gera o número é o banco
    private String descricao;
    private boolean urgente;
    private Solicitante solicitante;  // composição: o chamado TEM um solicitante

    public Chamado(int numero, String descricao, boolean urgente, Solicitante solicitante)
            throws ChamadoInvalidoException {
        this.numero = numero;
        this.urgente = urgente;
        setDescricao(descricao);      // o construtor passa pelas validações
        setSolicitante(solicitante);
    }

    // Validação 1: a descrição não pode ficar vazia
    public void setDescricao(String descricao) throws ChamadoInvalidoException {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new ChamadoInvalidoException("A descrição do chamado não pode ficar vazia.");
        }
        this.descricao = descricao.trim();
    }

    // Validação 2: todo chamado precisa de alguém com nome
    public void setSolicitante(Solicitante solicitante) throws ChamadoInvalidoException {
        if (solicitante == null || solicitante.getNome().trim().isEmpty()) {
            throw new ChamadoInvalidoException("Informe o nome de quem abriu o chamado.");
        }
        this.solicitante = solicitante;
    }

    public int getNumero() { return numero; }
    public String getDescricao() { return descricao; }
    public boolean isUrgente() { return urgente; }
    public Solicitante getSolicitante() { return solicitante; }

    // Cada filha diz o próprio tipo. É o que vai para a coluna "tipo" do banco.
    public abstract String getTipo();

    // Uma linha da lista da tela. getTipo() e calcularPrazo() rodam a versão da filha.
    public String resumo() {
        return "#" + numero + " | " + getTipo() + " | " + descricao
                + " | " + solicitante.getNome() + " (" + solicitante.getGerencia() + ")"
                + " | prazo: " + calcularPrazo() + " h";
    }
}