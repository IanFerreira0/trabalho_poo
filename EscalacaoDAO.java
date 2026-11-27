import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

public class EscalacaoDAO {

    public void salvarTreinador(Connection conn, Treinador t) throws SQLException {
        String sqlPessoa = "INSERT INTO pessoa (nome, cpf, data_nascimento) VALUES (?, ?, ?) RETURNING id_pessoa";
        try (PreparedStatement ps = conn.prepareStatement(sqlPessoa)) {
            ps.setString(1, t.getNome());
            ps.setString(2, t.getCpf());
            ps.setDate(3, Date.valueOf(t.getDataNascimento()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    t.setId(rs.getInt("id_pessoa"));
                }
            }
        }

        String sqlTreinador = "INSERT INTO treinador (id_pessoa, registro_cbf, esquema_tatico_preferido) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlTreinador)) {
            ps.setInt(1, t.getId());
            ps.setString(2, t.getRegistroCBF());
            ps.setString(3, t.getEsquemaTaticoPreferido());
            ps.executeUpdate();
        }
    }

    public void salvarTime(Connection conn, Time time) throws SQLException {
        String sql = "INSERT INTO time (nome, id_treinador) VALUES (?, ?) RETURNING id_time";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, time.getNome());
            ps.setInt(2, time.getTreinador().getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    time.setId(rs.getInt("id_time"));
                }
            }
        }
    }

    public void salvarJogador(Connection conn, Jogador j, int idTime) throws SQLException {
        String sqlPessoa = "INSERT INTO pessoa (nome, cpf, data_nascimento) VALUES (?, ?, ?) RETURNING id_pessoa";
        try (PreparedStatement ps = conn.prepareStatement(sqlPessoa)) {
            ps.setString(1, j.getNome());
            ps.setString(2, j.getCpf());
            ps.setDate(3, Date.valueOf(j.getDataNascimento()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    j.setId(rs.getInt("id_pessoa"));
                }
            }
        }

        String sqlJogador = "INSERT INTO jogador (id_pessoa, id_time, numero_camisa, posicao) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlJogador)) {
            ps.setInt(1, j.getId());
            ps.setInt(2, idTime);
            ps.setInt(3, j.getNumeroCamisa());
            ps.setString(4, j.getPosicao());
            ps.executeUpdate();
        }
    }

    public void cadastrarTreinador(Treinador t) throws SQLException {
        try (Connection conn = ConexaoBD.conectar()) {
            conn.setAutoCommit(false);
            try {
                salvarTreinador(conn, t);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void cadastrarTime(Time time) throws SQLException {
        try (Connection conn = ConexaoBD.conectar()) {
            salvarTime(conn, time);
        }
    }

    public void cadastrarJogador(Jogador j, int idTime) throws SQLException {
        try (Connection conn = ConexaoBD.conectar()) {
            conn.setAutoCommit(false);
            try {
                salvarJogador(conn, j, idTime);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void listarTreinadores() throws SQLException {
        String sql = "SELECT p.id_pessoa, p.nome, t.registro_cbf FROM pessoa p JOIN treinador t ON p.id_pessoa = t.id_pessoa ORDER BY p.id_pessoa";
        try (Connection conn = ConexaoBD.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- TREINADORES CADASTRADOS ---");
            while (rs.next()) {
                System.out.printf("ID: %d | %s (CBF: %s)%n",
                    rs.getInt("id_pessoa"),
                    rs.getString("nome"),
                    rs.getString("registro_cbf"));
            }
        }
    }

    public void listarTimes() throws SQLException {
        String sql = "SELECT tm.id_time, tm.nome, p.nome AS treinador FROM time tm JOIN pessoa p ON tm.id_treinador = p.id_pessoa ORDER BY tm.id_time";
        try (Connection conn = ConexaoBD.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- TIMES CADASTRADOS ---");
            while (rs.next()) {
                System.out.printf("ID: %d | %s (Técnico: %s)%n",
                    rs.getInt("id_time"),
                    rs.getString("nome"),
                    rs.getString("treinador"));
            }
        }
    }

    public void listarJogadoresPorTime(int idTime) throws SQLException {
        String sql = "SELECT p.id_pessoa, p.nome, j.numero_camisa, j.posicao FROM pessoa p JOIN jogador j ON p.id_pessoa = j.id_pessoa WHERE j.id_time = ? ORDER BY j.numero_camisa";
        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTime);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- JOGADORES DO TIME ---");
                while (rs.next()) {
                    System.out.printf("ID: %d | #%02d %s (%s)%n",
                        rs.getInt("id_pessoa"),
                        rs.getInt("numero_camisa"),
                        rs.getString("nome"),
                        rs.getString("posicao"));
                }
            }
        }
    }

    public int cadastrarPartidaEEscalacao(Partida p, int idTreinador, List<Integer> idsJogadores) throws SQLException {
        try (Connection conn = ConexaoBD.conectar()) {
            conn.setAutoCommit(false);
            try {
                String sqlPartida = "INSERT INTO partida (data_hora, time_adversario, local) VALUES (?, ?, ?) RETURNING id_partida";
                try (PreparedStatement ps = conn.prepareStatement(sqlPartida)) {
                    ps.setTimestamp(1, Timestamp.valueOf(p.getDataHora()));
                    ps.setString(2, p.getTimeAdversario());
                    ps.setString(3, p.getLocal());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            p.setId(rs.getInt("id_partida"));
                        }
                    }
                }

                int idEscalacaoGerado = 0;
                String sqlEsc = "INSERT INTO escalacao (id_partida, id_treinador) VALUES (?, ?) RETURNING id_escalacao";
                try (PreparedStatement ps = conn.prepareStatement(sqlEsc)) {
                    ps.setInt(1, p.getId());
                    ps.setInt(2, idTreinador);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            idEscalacaoGerado = rs.getInt("id_escalacao");
                        }
                    }
                }

                String sqlJog = "INSERT INTO escalacao_jogador (id_escalacao, id_jogador) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlJog)) {
                    for (int idJog : idsJogadores) {
                        ps.setInt(1, idEscalacaoGerado);
                        ps.setInt(2, idJog);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                conn.commit();
                return idEscalacaoGerado;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Escalacao buscarEscalacaoPorId(int idEscalacao) throws SQLException {
        String sqlCabecalho = """
            SELECT e.id_escalacao,
                   p.id_partida, p.data_hora, p.time_adversario, p.local,
                   t.id_pessoa AS id_treinador, pt.nome AS nome_treinador, pt.cpf AS cpf_treinador,
                   pt.data_nascimento AS nasc_treinador, t.registro_cbf, t.esquema_tatico_preferido
            FROM escalacao e
            JOIN partida p ON e.id_partida = p.id_partida
            JOIN treinador t ON e.id_treinador = t.id_pessoa
            JOIN pessoa pt ON t.id_pessoa = pt.id_pessoa
            WHERE e.id_escalacao = ?
        """;

        String sqlJogadores = """
            SELECT j.id_pessoa, pj.nome, pj.cpf, pj.data_nascimento, j.numero_camisa, j.posicao
            FROM escalacao_jogador ej
            JOIN jogador j ON ej.id_jogador = j.id_pessoa
            JOIN pessoa pj ON j.id_pessoa = pj.id_pessoa
            WHERE ej.id_escalacao = ?
            ORDER BY j.numero_camisa
        """;

        try (Connection conn = ConexaoBD.conectar()) {
            Escalacao escalacao = null;

            try (PreparedStatement ps = conn.prepareStatement(sqlCabecalho)) {
                ps.setInt(1, idEscalacao);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Partida partida = new Partida(
                            rs.getInt("id_partida"),
                            rs.getTimestamp("data_hora").toLocalDateTime(),
                            rs.getString("time_adversario"),
                            rs.getString("local")
                        );
                        Treinador treinador = new Treinador(
                            rs.getInt("id_treinador"),
                            rs.getString("nome_treinador"),
                            rs.getString("cpf_treinador"),
                            rs.getDate("nasc_treinador").toLocalDate(),
                            rs.getString("registro_cbf"),
                            rs.getString("esquema_tatico_preferido")
                        );
                        escalacao = new Escalacao(rs.getInt("id_escalacao"), partida, treinador);
                    }
                }
            }

            if (escalacao != null) {
                try (PreparedStatement ps = conn.prepareStatement(sqlJogadores)) {
                    ps.setInt(1, idEscalacao);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Jogador jogador = new Jogador(
                                rs.getInt("id_pessoa"),
                                rs.getString("nome"),
                                rs.getString("cpf"),
                                rs.getDate("data_nascimento").toLocalDate(),
                                rs.getInt("numero_camisa"),
                                rs.getString("posicao")
                            );
                            escalacao.escalarJogador(jogador);
                        }
                    }
                }
            }

            return escalacao;
        }
    }
}