package chamax;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// O único lugar com SQL. Mesmo molde do VendaDAO da Aula 9, com o excluir a mais.
public class ChamadoDAO {

    public void salvar(Chamado chamado) throws SQLException {
        String sqlSolicitante = "INSERT INTO solicitante (nome, gerencia) VALUES (?, ?) RETURNING id";
        String sqlChamado = "INSERT INTO chamado (descricao, tipo, urgente, tem_reserva, prioridade, solicitante_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexao.abrir()) {
            // 1) grava quem abriu e pega o id que o banco gerou para essa pessoa
            int idSolicitante;
            try (PreparedStatement ps = con.prepareStatement(sqlSolicitante)) {
                ps.setString(1, chamado.getSolicitante().getNome());
                ps.setString(2, chamado.getSolicitante().getGerencia());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    idSolicitante = rs.getInt("id");
                }
            }
            // 2) o que só uma das filhas tem: reserva (TIC) ou prioridade (Sistemas)
            boolean temReserva = false;
            int prioridade = 0;                     // 0 = não se aplica
            if (chamado instanceof ChamadoTIC) {
                temReserva = ((ChamadoTIC) chamado).isTemReserva();
            } else {
                prioridade = ((ChamadoSistemas) chamado).getPrioridade();
            }
            // 3) grava o chamado apontando para a pessoa (a chave estrangeira)
            try (PreparedStatement ps = con.prepareStatement(sqlChamado)) {
                ps.setString(1, chamado.getDescricao());
                ps.setString(2, chamado.getTipo());
                ps.setBoolean(3, chamado.isUrgente());
                ps.setBoolean(4, temReserva);
                ps.setInt(5, prioridade);
                ps.setInt(6, idSolicitante);
                ps.executeUpdate();
            }
        }
    }

    public List<Chamado> listar() throws SQLException, ChamadoInvalidoException {
        String sql = "SELECT c.id, c.descricao, c.tipo, c.urgente, c.tem_reserva, c.prioridade, s.nome, s.gerencia "
                + "FROM chamado c JOIN solicitante s ON s.id = c.solicitante_id ORDER BY c.id";
        List<Chamado> chamados = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {   // uma volta por linha
                Solicitante s = new Solicitante(rs.getString("nome"), rs.getString("gerencia"));
                chamados.add(criar(rs.getInt("id"), rs.getString("descricao"), rs.getString("tipo"),
                        rs.getBoolean("urgente"), rs.getBoolean("tem_reserva"), rs.getInt("prioridade"), s));
            }
        }
        return chamados;
    }

    public void excluir(int numero) throws SQLException {
        String sql = "DELETE FROM chamado WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numero);
            if (ps.executeUpdate() == 0) {   // quantas linhas foram apagadas
                throw new SQLException("Não existe chamado com o número " + numero + ".");
            }
        }
    }

    // Recria a filha certa a partir da coluna "tipo" (igual ao criar do VendaDAO)
    private Chamado criar(int id, String descricao, String tipo, boolean urgente,
                          boolean temReserva, int prioridade, Solicitante s) throws ChamadoInvalidoException {
        if (tipo.equals("TIC")) {
            return new ChamadoTIC(id, descricao, urgente, s, temReserva);
        }
        return new ChamadoSistemas(id, descricao, urgente, s, prioridade);
    }
}