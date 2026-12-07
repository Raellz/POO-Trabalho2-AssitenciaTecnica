package assistencia.model;

public class Equipamento {
    //Atributos
    private final int codigo;
    private  TipoEquipamento tipoEquipamento;
    private  final String marca;
    private  final String modelo;
    private String descricao;

    //Construtor
    public Equipamento(int codigo, TipoEquipamento tipo, String marca, String modelo, String descricao) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("Código inválido!");
        }
        if(tipo == null){
            throw new IllegalArgumentException("Tipo do equipamento inválido");
        }
        if(marca == null || marca.isBlank()){
            throw new IllegalArgumentException("Marca inválida");
        }
        if(modelo == null || modelo.isBlank()){
            throw new IllegalArgumentException("Modelo inválido");
        }
        if(descricao == null || descricao.isBlank()){
            throw new IllegalArgumentException("Descricao inválida");
        }
        
        this.codigo = codigo;
        this.tipoEquipamento = tipo;
        this.marca = marca;
        this.modelo = modelo;
        this.descricao = descricao;
    }

    // Gets
    public int getCodigo() {
        return codigo;
    }
    
    public TipoEquipamento getTipoEquipamento() {
        return tipoEquipamento;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public String getDescricao() {
        return descricao;
    }

    // Sets
    public void setDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descrição inválida!");
        }
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return "Equipamento [Código=" + codigo +
               ", Tipo=" + tipoEquipamento.getDescricao() +
               ", Marca=" + marca +
               ", Modelo=" + modelo +
               ", Descrição=" + descricao + "]";
    }
}