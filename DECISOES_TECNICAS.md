# Decisões técnicas

1. **Sessão por intervalo de tempo, sem scheduler:** `closes_at` define o encerramento e sobrevive a restart.
2. **Consistência concorrente:** `UNIQUE (agenda_id, associate_id)` é a proteção final contra voto duplicado.
3. **Performance:** contabilização com `COUNT` e índice por pauta/opção.
4. **API versionada:** `/api/v1`.
5. **Contrato mobile isolado:** `/api/v1/mobile` compõe JSON `FORMULARIO`/`SELECAO` sem misturar regra de negócio.
6. **Callback configurável:** `CALLBACK_BASE_URL` atende emulador, aparelho físico e cloud.
7. **Integração externa opcional:** bônus de CPF implementado, sem criar dependência obrigatória para execução local.
