package chamax;

// Suporte físico. Um ChamadoTIC É UM Chamado.
public class ChamadoTIC extends Chamado {
    private boolean temReserva;   // o colaborador ficou com um computador reserva?

    public ChamadoTIC(int numero, String descricao, boolean urgente, Solicitante solicitante,
    boolean temReserva) throws ChamadoInvalidoException {
        super(numero, descricao, urgente, solicitante);
        this.temReserva = temReserva;
    }

    public boolean isTemReserva() { return temReserva; }

    @Override
    public int calcularPrazo() {
        if (isUrgente()) {
            return 1;    // reunião parada: prazo mais curto
        }
        if (temReserva) {
            return 48;   // o colaborador segue trabalhando no reserva
        }
        return 4;        // colaborador parado
    }

    @Override
    public String getTipo() {
        return "TIC";
    }
}