package chamax;

// Documentos e sites. Um ChamadoSistemas É UM Chamado.
public class ChamadoSistemas extends Chamado {
    private int prioridade;   // 1 = alta, 2 = média, 3 = baixa (o analista escolhe)

    public ChamadoSistemas(int numero, String descricao, boolean urgente, Solicitante solicitante,
                           int prioridade) throws ChamadoInvalidoException {
        super(numero, descricao, urgente, solicitante);
        setPrioridade(prioridade);
    }

    // Validação 3: a prioridade só pode ser 1, 2 ou 3
    public void setPrioridade(int prioridade) throws ChamadoInvalidoException {
        if (prioridade < 1 || prioridade > 3) {
            throw new ChamadoInvalidoException("A prioridade deve ser 1 (alta), 2 (média) ou 3 (baixa).");
        }
        this.prioridade = prioridade;
    }

    public int getPrioridade() { return prioridade; }

    @Override
    public int calcularPrazo() {
        if (isUrgente()) {
            return 1;
        }
        if (prioridade == 1) {
            return 8;
        }
        if (prioridade == 2) {
            return 24;
        }
        return 72;
    }

    @Override
    public String getTipo() {
        return "SISTEMAS";
    }
}