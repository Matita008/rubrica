package rubrica;

public record ContactRecord(
        String azienda,
        String indirizzo,
        String paese,
        String provincia,
        String nazione,
        String prefisso,
        String telefono,
        String direttore,
        String telefonoDirettore,
        String riferimento,
        String telefonoRiferimento,
        String richiesta,
        String materialeAcquistato,
        String ultimoAcquisto,
        String note
) {
    static ContactRecord empty() {
        return new ContactRecord("", "", "", "", "", "", "",
                "", "", "", "",
                "", "", "", ""
        );
    }
}
