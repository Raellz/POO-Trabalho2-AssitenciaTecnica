package assistencia.model;

public class Peca {
    private final String codigo;
    private final String descricao;
    private final double precoUnitario;
    private int quantidadeEstoque;

    public Peca(String codigo, String descricao, double precoUnitario, int quantidadeEstoque) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Código da peça inválido!");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descrição da peça inválida!");
        }
        if (precoUnitario < 0 || Double.isNaN(precoUnitario) || Double.isInfinite(precoUnitario)) {
            throw new IllegalArgumentException("Preço unitário da peça inválido!");
        }
        if (quantidadeEstoque < 0) {
            throw new IllegalArgumentException("Quantidade em estoque inválida!");
        }

        this.codigo = codigo.trim();
        this.descricao = descricao.trim();
        this.precoUnitario = precoUnitario;
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public int getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public void reporEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade para reposição inválida!");
        }
        quantidadeEstoque += quantidade;
    }

    public void retirarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade para retirada inválida!");
        }
        if (quantidade > quantidadeEstoque) {
            throw new EstoqueInsuficienteException("Quantidade solicitada maior que o estoque disponível!");
        }
        quantidadeEstoque -= quantidade;
    }

    @Override
    public String toString() {
        return "Peça [Código=" + codigo +
               ", Descrição=" + descricao +
               ", Preço unitário=R$ " + String.format("%.2f", precoUnitario) +
               ", Quantidade em estoque=" + quantidadeEstoque + "]";
    }
}
