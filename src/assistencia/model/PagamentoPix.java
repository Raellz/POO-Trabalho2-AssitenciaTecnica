package assistencia.model;

public class PagamentoPix implements FormaPagamento {

    @Override
    public double calcularValorCobrado(double valorBase) {
        if (valorBase < 0 || Double.isNaN(valorBase) || Double.isInfinite(valorBase)) {
            throw new IllegalArgumentException("Valor base inválido!");
        }
        return valorBase * 0.95;
    }

    @Override
    public String toString() {
        return "PIX";
    }
}
