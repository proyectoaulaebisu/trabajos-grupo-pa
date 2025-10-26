package com.example.demo.Model;

public enum CalzadoTallaEnum {
    Na(0), Talla_28(28), Talla_29(29), Talla_30(30), Talla_31(31), Talla_32(32), Talla_33(33), Talla_34(34), Talla_35(35),
    Talla_36(36), Talla_37(37), Talla_38(38), Talla_39(39), Talla_40(40), Talla_41(41), Talla_42(42), Talla_43(43);

    private final int talla;
    CalzadoTallaEnum(int talla) {
        this.talla = talla;
    }
    public int getTalla() {
        return talla;
    }
}
