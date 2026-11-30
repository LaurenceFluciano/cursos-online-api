package api.model.academico;

public enum EnumTipoPeriodoTurma {

    BIMESTRE(2, 34),
    TRIMESTRE(3, 50),
    QUADRIMESTRE(4, 67),
    SEMESTRE(6, 100),
    ANUAL(12, 200);

    private final int meses;
    private final int diasLetivosMinimos;

    EnumTipoPeriodoTurma(int meses, int diasLetivosMinimos) {
        this.meses = meses;
        this.diasLetivosMinimos = diasLetivosMinimos;
    }

    public int getMeses() {
        return meses;
    }

    public int getDiasLetivosMinimos() {
        return diasLetivosMinimos;
    }
}