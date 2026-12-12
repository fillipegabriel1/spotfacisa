# Spotfacisa - Projeto Integrador 26.2

Aplicacao web para aproximar estudantes da UNIFACISA por interesses, estudo e atividades do campus. Referencias e musicas comerciais sao tratadas por links externos; o projeto nao hospeda catalogo de streaming.

# Grupo: Fillipe Gabriel Barreto De Lucena e João Vitor da Silva Oliveira

## Stack atual

- Frontend: Angular 21, TypeScript, RxJS.
- Backend: Java 17 no ambiente atual, Spring Boot 4.1.1, Spring Security, Spring Data MongoDB.
- Persistencia: MongoDB.
- Autenticacao: HTTP Basic com senhas armazenadas por BCrypt. O frontend mantem a credencial da sessao no `sessionStorage` para sobreviver a recargas, valida-a com `/api/v1/auth/me` e remove-a no logout ou quando o servidor responde 401/403. O armazenamento dura enquanto a aba estiver aberta; como HTTP Basic e reversivel no navegador, use apenas para desenvolvimento/demonstracao sobre HTTPS e substitua por token ou cookie HttpOnly antes de producao.

## Requisitos locais

- Node.js e npm compativeis com `spotfacisa-frontend/package.json`.
- JDK 17 e MongoDB local, ou uma URI de banco de desenvolvimento fornecida por variavel de ambiente.
- Nunca inclua URI real do Atlas, senha, token ou chave no repositorio.

## Executar

1. Inicie um MongoDB local em `mongodb://localhost:27017` ou defina `MONGODB_URI` e, opcionalmente, `MONGODB_DATABASE` no ambiente do processo backend.
2. Em `spotfacisa-backend`, execute `.\mvnw.cmd spring-boot:run` no PowerShell.
3. Em `spotfacisa-frontend`, execute `npm ci` uma vez e depois `npm start`.
4. Acesse `http://localhost:4200`, crie uma conta e entre. A sessao permanece ao atualizar a pagina e e encerrada pelo botao `Sair` ou ao fechar a aba.

O CORS local aceita `http://localhost:4200`. Para outro ambiente, configure `CORS_ALLOWED_ORIGINS` com uma lista separada por virgulas. Deploy requer HTTPS, revisao de CORS, protecao contra abuso e configuracao operacional apropriada.

## Funcionalidades implementadas

- Cadastro, login, perfil e visibilidade de campos opcionais.
- Criacao e consulta de Study Sessions, participacao, cancelamento e controle atomico de vagas.
- Playlists contextuais com referencias externas HTTPS.
- Radar do Campus com publicacao e consulta de eventos.
- Denuncias registradas para analise humana, fila restrita a moderadores e registro de decisao/justificativa.
- Bloqueio de perfil com restricao de participacao conjunta em Study Sessions.
- CRUD legado de artistas e musicas, mantido para compatibilidade durante a transicao.

Spotcast (upload/armazenamento privado/player), busca avancada, afinidades e aplicacao de medidas de moderacao sobre o conteudo ainda nao estao implementados.

## Moderadores

O endpoint de cadastro cria somente usuarios `STUDENT`. Promover um moderador e uma operacao administrativa; nao existe rota publica para alterar papeis. Em banco local de desenvolvimento, um administrador pode promover uma conta registrada pelo `email` usando mongosh:

```javascript
db.users.updateOne({ email: "moderador@example.org" }, { $set: { role: "MODERATOR" } })
```

Nao execute essa alteracao em producao sem processo administrativo, auditoria e autorizacao apropriados.

## Testes e artefatos da entrega

- Frontend: `npm test -- --watch=false` e `npm run build`.
- Backend: `.\mvnw.cmd test` (usa `mongodb://localhost:27017/spotfacisa-test`).
- Casos e criterios: [`TestCasePlan.md`](TestCasePlan.md).
- Evidencias: `docs/evidencias/`.
- Registro de uso de IA: `output/pdf/Registro_de_Utilização_da_IA.pdf`.
- Guia visual e etapas do sistema: [DOCX](docs/guia-visual/Guia_Visual_e_Etapas_do_Spotfacisa.docx) e [PDF](docs/guia-visual/Guia_Visual_e_Etapas_do_Spotfacisa.pdf). Capturas em docs/guia-visual/imagens.
