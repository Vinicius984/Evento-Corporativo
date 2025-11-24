package empresa;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Evento {

    private int numeroOrcamento;
    private String nome;
    private String local;
    private int qtdParticipantes;
    private BigDecimal valorLocal;
    private BigDecimal valorCoffe;
    private BigDecimal valorEquipamentos;
    private boolean antecipado;
    private BigDecimal descontoAplicado;
    private BigDecimal valorTotal;

    // ============================
    // CÁLCULOS
    // ============================
    public static BigDecimal calcularTotal(BigDecimal valorLocal,
                                           BigDecimal valorCoffe,
                                           BigDecimal valorEquipamentos,
                                           boolean antecipado) {

        BigDecimal total = valorLocal
                .add(valorCoffe)
                .add(valorEquipamentos);

        if (antecipado) {
            BigDecimal desconto = total.multiply(new BigDecimal("0.20"));
            total = total.subtract(desconto);
        }

        return total.setScale(2, RoundingMode.HALF_EVEN);
    }

    public static BigDecimal calcularDesconto(BigDecimal valorLocal,
                                              BigDecimal valorCoffe,
                                              BigDecimal valorEquipamentos,
                                              boolean antecipado) {

        if (!antecipado) return BigDecimal.ZERO;

        BigDecimal totalBase = valorLocal
                .add(valorCoffe)
                .add(valorEquipamentos);

        return totalBase.multiply(new BigDecimal("0.20"))
                .setScale(2, RoundingMode.HALF_EVEN);
    }

    // ============================
    // INSERT (AUTO_INCREMENT)
    // ============================
    public void salvar() throws SQLException {

        String sql = """
            INSERT INTO eventos 
            (nome, local_evento, qtd_participantes, valor_local, valor_coffe, 
             valor_equipamentos, antecipado, desconto_aplicado, valor_total)
            VALUES (?,?,?,?,?,?,?,?,?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            this.descontoAplicado = calcularDesconto(valorLocal, valorCoffe, valorEquipamentos, antecipado);
            this.valorTotal       = calcularTotal(valorLocal, valorCoffe, valorEquipamentos, antecipado);

            ps.setString(1, this.nome);
            ps.setString(2, this.local);
            ps.setInt(3, this.qtdParticipantes);
            ps.setBigDecimal(4, this.valorLocal);
            ps.setBigDecimal(5, this.valorCoffe);
            ps.setBigDecimal(6, this.valorEquipamentos);
            ps.setBoolean(7, this.antecipado);
            ps.setBigDecimal(8, this.descontoAplicado);
            ps.setBigDecimal(9, this.valorTotal);

            ps.executeUpdate();

            // pega o número gerado automaticamente
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    this.numeroOrcamento = rs.getInt(1);
                }
            }
        }
    }

    // ============================
    // UPDATE
    // ============================
    public void atualizar() throws SQLException {

        String sql = """
            UPDATE eventos SET 
                nome=?, local_evento=?, qtd_participantes=?, valor_local=?, valor_coffe=?, 
                valor_equipamentos=?, antecipado=?, desconto_aplicado=?, valor_total=? 
            WHERE numero_orcamento=?
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            this.descontoAplicado = calcularDesconto(valorLocal, valorCoffe, valorEquipamentos, antecipado);
            this.valorTotal       = calcularTotal(valorLocal, valorCoffe, valorEquipamentos, antecipado);

            ps.setString(1, this.nome);
            ps.setString(2, this.local);
            ps.setInt(3, this.qtdParticipantes);
            ps.setBigDecimal(4, this.valorLocal);
            ps.setBigDecimal(5, this.valorCoffe);
            ps.setBigDecimal(6, this.valorEquipamentos);
            ps.setBoolean(7, this.antecipado);
            ps.setBigDecimal(8, this.descontoAplicado);
            ps.setBigDecimal(9, this.valorTotal);
            ps.setInt(10, this.numeroOrcamento);

            ps.executeUpdate();
        }
    }

    // ============================
    // DELETE
    // ============================
    public static void excluirPorNumero(int numero) throws SQLException {
        String sql = "DELETE FROM eventos WHERE numero_orcamento=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, numero);
            ps.executeUpdate();
        }
    }

    // ============================
    // BUSCAR POR NÚMERO
    // ============================
    public static Evento buscarPorNumero(int numero) throws SQLException {

        String sql = "SELECT * FROM eventos WHERE numero_orcamento=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, numero);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Evento e = new Evento();

                    e.numeroOrcamento = rs.getInt("numero_orcamento");
                    e.nome = rs.getString("nome");
                    e.local = rs.getString("local_evento");
                    e.qtdParticipantes = rs.getInt("qtd_participantes");
                    e.valorLocal = rs.getBigDecimal("valor_local");
                    e.valorCoffe = rs.getBigDecimal("valor_coffe");
                    e.valorEquipamentos = rs.getBigDecimal("valor_equipamentos");
                    e.antecipado = rs.getBoolean("antecipado");
                    e.descontoAplicado = rs.getBigDecimal("desconto_aplicado");
                    e.valorTotal = rs.getBigDecimal("valor_total");

                    return e;
                }
            }
        }
        return null;
    }

    // ============================
    // LISTAR TODOS
    // ============================
    public static List<Evento> listarTodos() throws SQLException {

        List<Evento> lista = new ArrayList<>();
        String sql = "SELECT * FROM eventos ORDER BY numero_orcamento DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Evento e = new Evento();

                e.numeroOrcamento = rs.getInt("numero_orcamento");
                e.nome = rs.getString("nome");
                e.local = rs.getString("local_evento");
                e.qtdParticipantes = rs.getInt("qtd_participantes");
                e.valorLocal = rs.getBigDecimal("valor_local");
                e.valorCoffe = rs.getBigDecimal("valor_coffe");
                e.valorEquipamentos = rs.getBigDecimal("valor_equipamentos");
                e.antecipado = rs.getBoolean("antecipado");
                e.descontoAplicado = rs.getBigDecimal("desconto_aplicado");
                e.valorTotal = rs.getBigDecimal("valor_total");

                lista.add(e);
            }
        }
        return lista;
    }

    // ============================
    // GETTERS E SETTERS
    // ============================

    public int getNumeroOrcamento() {
        return numeroOrcamento;
    }

    public void setNumeroOrcamento(int numeroOrcamento) {
        this.numeroOrcamento = numeroOrcamento;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public int getQtdParticipantes() {
        return qtdParticipantes;
    }

    public void setQtdParticipantes(int qtdParticipantes) {
        this.qtdParticipantes = qtdParticipantes;
    }

    public BigDecimal getValorLocal() {
        return valorLocal;
    }

    public void setValorLocal(BigDecimal valorLocal) {
        this.valorLocal = valorLocal;
    }

    public BigDecimal getValorCoffe() {
        return valorCoffe;
    }

    public void setValorCoffe(BigDecimal valorCoffe) {
        this.valorCoffe = valorCoffe;
    }

    public BigDecimal getValorEquipamentos() {
        return valorEquipamentos;
    }

    public void setValorEquipamentos(BigDecimal valorEquipamentos) {
        this.valorEquipamentos = valorEquipamentos;
    }

    public boolean isAntecipado() {
        return antecipado;
    }

    public void setAntecipado(boolean antecipado) {
        this.antecipado = antecipado;
    }

    public BigDecimal getDescontoAplicado() {
        return descontoAplicado;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }
}
