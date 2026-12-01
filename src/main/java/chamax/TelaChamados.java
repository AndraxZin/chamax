package chamax;

import javax.swing.*;
import java.awt.*;

// A tela não tem SQL: lê os campos, monta os objetos e pede ao DAO.
public class TelaChamados extends JFrame {
    private JTextField campoDescricao = new JTextField(25);
    private JTextField campoNome = new JTextField(25);
    private JTextField campoGerencia = new JTextField(25);
    private JCheckBox checkUrgente = new JCheckBox("Urgente (ex.: reunião parada)");
    private JCheckBox checkReserva = new JCheckBox("Ficou com computador reserva (só TIC)");
    private JTextField campoPrioridade = new JTextField(3);
    private JTextField campoNumero = new JTextField(5);
    private JTextArea areaChamados = new JTextArea(12, 70);
    private ChamadoDAO dao = new ChamadoDAO();

    public TelaChamados() {
        super("Chamax");

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Descrição:"));
        form.add(campoDescricao);
        form.add(new JLabel("Quem abriu:"));
        form.add(campoNome);
        form.add(new JLabel("Gerência:"));
        form.add(campoGerencia);
        form.add(checkUrgente);
        form.add(checkReserva);
        form.add(new JLabel("Prioridade 1 a 3 (só Sistemas):"));
        form.add(campoPrioridade);
        form.add(new JLabel("Número do chamado para excluir:"));
        form.add(campoNumero);

        JButton botaoTIC = new JButton("Abrir chamado TIC");
        JButton botaoSistemas = new JButton("Abrir chamado Sistemas");
        JButton botaoExcluir = new JButton("Excluir");
        JPanel botoes = new JPanel();
        botoes.add(botaoTIC);
        botoes.add(botaoSistemas);
        botoes.add(botaoExcluir);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(form, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);
        areaChamados.setEditable(false);
        add(new JScrollPane(areaChamados), BorderLayout.CENTER);

        // "quando clicar neste botão, chame este método"
        botaoTIC.addActionListener(e -> abrirTIC());
        botaoSistemas.addActionListener(e -> abrirSistemas());
        botaoExcluir.addActionListener(e -> excluir());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void abrirTIC() {
        try {
            Solicitante s = new Solicitante(campoNome.getText(), campoGerencia.getText());
            Chamado c = new ChamadoTIC(0, campoDescricao.getText(), checkUrgente.isSelected(), s,
                    checkReserva.isSelected());
            dao.salvar(c);
            limparCampos();
            carregar();
        } catch (Exception ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void abrirSistemas() {
        try {
            int prioridade = Integer.parseInt(campoPrioridade.getText().trim());
            Solicitante s = new Solicitante(campoNome.getText(), campoGerencia.getText());
            Chamado c = new ChamadoSistemas(0, campoDescricao.getText(), checkUrgente.isSelected(), s, prioridade);
            dao.salvar(c);
            limparCampos();
            carregar();
        } catch (NumberFormatException ex) {
            mostrarErro("Digite a prioridade: 1, 2 ou 3.");
        } catch (Exception ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void excluir() {
        try {
            int numero = Integer.parseInt(campoNumero.getText().trim());
            dao.excluir(numero);
            campoNumero.setText("");
            carregar();
        } catch (NumberFormatException ex) {
            mostrarErro("Digite o número do chamado.");
        } catch (Exception ex) {
            mostrarErro(ex.getMessage());
        }
    }

    // List<Chamado>: cada linha chama o resumo(), e o prazo sai da filha certa
    public void carregar() {
        try {
            areaChamados.setText("");
            for (Chamado c : dao.listar()) {
                areaChamados.append(c.resumo() + "\n");
            }
        } catch (Exception ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void limparCampos() {
        campoDescricao.setText("");
        campoPrioridade.setText("");
        checkUrgente.setSelected(false);
        checkReserva.setSelected(false);
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Chamax", JOptionPane.WARNING_MESSAGE);
    }
}