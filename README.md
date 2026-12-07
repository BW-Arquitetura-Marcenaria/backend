# backend
API REST responsável pelas regras de negócio, serviços e integração com o banco de dados, desenvolvida com Java e Spring Boot.

## Assinatura de contratos

`POST /v1/projetos/{projetoId}/assinaturas` aceita arquivos de até 10 MB.
O limite da requisição multipart é 12 MB, incluindo os dados dos signatários;
uma requisição acima do limite retorna HTTP 413.

CPF e telefone são opcionais, exceto quando o método de autenticação exige telefone
(`sms` ou `whatsapp`). O CPF deve ser válido, com 11 dígitos, com ou sem máscara;
o telefone deve conter DDD e 8 ou 9 dígitos, sem DDI. O backend envia o CPF
mascarado e o telefone apenas com dígitos, conforme a documentação da
[Clicksign API 3.0](https://developers.clicksign.com/reference/signatario-campos-e-regras-de-negocio).
Confirme o envio no ambiente sandbox antes de utilizar credenciais de produção.

`GET /v1/projetos` já é paginado: clientes devem percorrer as páginas usando
`page` e `size` e verificar `totalPages`/`last`, em vez de limitar a seleção
à primeira página de 100 projetos.
