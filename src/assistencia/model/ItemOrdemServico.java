package assistencia.model;

public class ItemOrdemServico {
    private final String descricao;
    private final int quantidade;
    private final double valorUnitario;

    public ItemOrdemServico(String descricao, int quantidade, double valorUnitario) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descricao inválida");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade de serviço inválida");
        }
        if (valorUnitario < 0 || Double.isNaN(valorUnitario) || Double.isInfinite(valorUnitario)) {
            throw new IllegalArgumentException("Valor unitario inválido");
        }

        this.descricao = descricao;
        this.quantidade = quantidade;
        this.valorUnitario = valorUnitario;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public double getValorUnitario() {
        return valorUnitario;
    }

    public double getSubtotal() {
        return quantidade * valorUnitario;
    }

    @Override
    public String toString() {
        return descricao + " (quantidade=" + quantidade
                + ", valor unitário=R$ " + String.format("%.2f", valorUnitario)
                + ", subtotal=R$ " + String.format("%.2f", getSubtotal()) + ")";
    }
}
