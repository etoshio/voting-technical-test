package com.example.voting.mobile;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
/**
 * Generic JSON contract for the FORMULARIO and SELECAO screen types supported by the mobile client.
 */
public record MobileScreen(
        String tipo,
        String titulo,
        List<Item> itens,
        Action botaoOk,
        Action botaoCancelar
) {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Item(String tipo, String id, String titulo, Object valor, String texto, String url, Map<String, Object> body) {
        public static Item text(String text) { return new Item("TEXTO", null, null, null, text, null, null); }
        public static Item inputText(String id, String title, Object value) { return new Item("INPUT_TEXTO", id, title, value, null, null, null); }
        public static Item inputNumber(String id, String title, Object value) { return new Item("INPUT_NUMERO", id, title, value, null, null, null); }
        public static Item inputDate(String id, String title, Object value) { return new Item("INPUT_DATA", id, title, value, null, null, null); }
        public static Item selection(String text, String url, Map<String, Object> body) { return new Item(null, null, null, null, text, url, body); }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Action(String texto, String url, Map<String, Object> body) {}
}
