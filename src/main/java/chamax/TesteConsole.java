package chamax;

import java.util.ArrayList;
import java.util.List;

// Teste rápido, sem banco e sem tela: confere as classes antes de ligar o resto.
public class TesteConsole {
    public static void main(String[] args) {
        try {
            Solicitante marina = new Solicitante("Marina", "Marketing");
            List<Chamado> chamados = new ArrayList<>();
            chamados.add(new ChamadoTIC(1, "Projetor não liga", true, marina, false));
            chamados.add(new ChamadoTIC(2, "Formatar notebook", false, marina, true));
            chamados.add(new ChamadoSistemas(3, "Corrigir data no site", false, marina, 2));

            for (Chamado c : chamados) {      // polimorfismo: cada um calcula do seu jeito
                System.out.println(c.resumo());
            }

            new ChamadoSistemas(4, "Teste", false, marina, 5);   // prioridade inválida
            System.out.println("Esta linha não deveria aparecer");
        } catch (ChamadoInvalidoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}