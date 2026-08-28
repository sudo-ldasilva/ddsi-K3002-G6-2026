package com.ddsi.donaciones.domain.Donante;

public class Documento {
    TipoDocumento tipoDocumento;
    String documento;

    public Documento(TipoDocumento tipoDocumento, String documento) /*throws Exception*/ {
        // if(tipoDocumento==null) throw new Exception();
        // if(documento==null) throw new Exception();
        this.tipoDocumento = tipoDocumento;
        this.documento = documento;
    }

    public String getDocumento() {
        return documento;
    }

    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
}
