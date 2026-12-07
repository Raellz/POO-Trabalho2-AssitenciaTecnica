package assistencia.model;

public class PagamentoCartao implements FormaPagamento {

    @Override
    public double calcularValorCobrado(double valorBase) {
        if (valorBase < 0 || Double.isNaN(valorBase) || Double.isInfinite(valorBase)) {
            throw new IllegalArgumentException("Valor base inválido!");
        }
        return valorBase;
    }

    @Override
    public String toString() {
        return "Cartão";
    }
}
