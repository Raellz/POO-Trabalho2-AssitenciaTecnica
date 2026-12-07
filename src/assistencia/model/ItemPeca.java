package assistencia.model;

public class ItemPeca {
    private final Peca peca;
    private final int quantidade;
    private final double precoUnitario;

    public ItemPeca(Peca peca, int quantidade) {
        if (peca == null) {
            throw new IllegalArgumentException("Peça não pode ser nula!");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade da peça inválida!");
        }
        if (quantidade > peca.getQuantidadeEstoque()) {
            throw new EstoqueInsuficienteException("Quantidade solicitada maior que o estoque disponível!");
        }

        this.peca = peca;
        this.quantidade = quantidade;
        this.precoUnitario = peca.getPrecoUnitario();
    }

    public Peca getPeca() {
        return peca;
    }

    public String getCodigo() {
        return peca.getCodigo();
    }

    public String getDescricao() {
        return peca.getDescricao();
    }

    public int getQuantidade() {
        return quantidade;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public double getSubtotal() {
        return quantidade * precoUnitario;
    }

    @Override
    public String toString() {
        return peca.getDescricao() + " (quantidade=" + quantidade
                + ", valor unitário=R$ " + String.format("%.2f", precoUnitario)
                + ", subtotal=R$ " + String.format("%.2f", getSubtotal()) + ")";
    }
}
