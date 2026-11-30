package api.model.academico;

/**
 * Unidade usada para interpretar a duração numérica de um curso.
 * Meses e anos seguem a convenção fixa de 30 e 365 dias.
 */
public enum EnumUnidadeDuracao {
    DIA(24L),
    SEMANA(7L * 24L),
    MES(30L * 24L),
    ANO(365L * 24L);

    private final long horas;

    EnumUnidadeDuracao(long horas) {
        this.horas = horas;
    }

    public long converterParaHoras(Integer duracao) {
        return duracao.longValue() * horas;
    }
}
