# Plano e Casos de Teste - Spotfacisa

**Projeto:** Spotfacisa - Projeto Integrador 26.2  
**Revisao:** 09/12/2026

**Escopo:** fluxos existentes de artistas e musicas e incrementos prioritarios de conta/perfil, Study Sessions e Conteudo/Campus.  
**Ambiente:** Angular + TypeScript; API Spring Boot + Java; MongoDB. Os testes automatizados devem usar doubles ou banco isolado, sem depender de credenciais reais do Atlas.

## Objetivo

Verificar os fluxos funcionais e as regras de negocio com foco em validacao, autorizacao, privacidade, integridade da persistencia e mensagens de erro. Os requisitos ainda nao implementados permanecem marcados como **Bloqueado por funcionalidade ausente**; nao devem ser apresentados como aprovados.

## Criterios gerais

- Entradas invalidas sao recusadas no cliente e validadas novamente pela API.
- Operacoes privadas exigem autenticacao; a API aplica autorizacao e propriedade do recurso.
- Campos privados nao sao retornados a outros usuarios.
- Erros retornam status HTTP coerente e mensagem compreensivel, sem stack trace ou segredos.
- Persistencia e regras criticas sao verificadas por testes automatizados; fluxos de interface sao verificados em desktop e mobile.
- Cada execucao registra comando, data, resultado, defeitos encontrados e evidencia vinculada ao commit.

## Casos de teste

| ID | Requisito/area | Cenario e passos | Resultado esperado | Tipo | Situacao inicial |
|---|---|---|---|---|---|
| TC-01 | Build Angular | Executar `npm run build` na pasta `spotfacisa-frontend`. | Build termina com codigo 0; avisos de tamanho ficam registrados. | Build | Passou (30/11/2026); 2 avisos de budget CSS em telas legadas |
| TC-02 | Testes Angular | Executar `npm test -- --watch=false`. | Todos os testes automatizados passam. | Unitario | Passou: 6 arquivos, 13 testes (30/11/2026) |
| TC-03 | CRUD artista | Criar artista valido, consultar lista/detalhe, editar e excluir. | Operacoes persistem e retornam estados HTTP apropriados. | Integracao/API | Implementado parcialmente; testar com API e Mongo isolados |
| TC-04 | CRUD musica | Criar musica ligada a artista existente; consultar, editar e excluir. | Relacao de artista consistente; operacoes persistem. | Integracao/API | Implementado parcialmente; testar com API e Mongo isolados |
| TC-05 | Validacao de entrada | Enviar campos obrigatorios ausentes, texto em branco e valores numericos invalidos. | API retorna 400 com erros de campo; nenhum registro invalido e persistido. | API | Parcial: cadastro invalido; demais recursos requerem ampliar cobertura |
| TC-06 | Cadastro e autenticacao (RF01) | Registrar conta valida, autenticar, recarregar a pagina e sair explicitamente. | Conta e criada; login HTTP Basic autenticado; usuario permanece ao recarregar a aba; logout remove a sessao; hash da senha nao e devolvido. | UI/API/seguranca | Passou: integracao de autenticacao e testes frontend de restauracao apos reload, rejeicao 401 e logout (10/12/2026) |
| TC-07 | Credenciais invalidas (RF01) | Tentar login com senha incorreta e email inexistente; tentar cadastrar email ja usado. | Senha errada retorna 401 e orienta corrigir a senha; email inexistente retorna 404 e orienta criar conta; email duplicado retorna 409 e orienta entrar. | UI/API/seguranca | Passou: respostas 401/404/409 cobertas no backend e mensagens/acoes correspondentes no frontend (10/12/2026) |
| TC-08 | Perfil e privacidade (RF02-RF03, RB01) | Editar perfil; abrir a visualizacao pelo avatar; conferir dados salvos, playlists/sessoes/eventos criados e acessar a edicao por "Meu perfil"; consultar como outro usuario campos privados. | A visualizacao separa edicao e leitura; proprietario ve os dados e conteudos proprios; outros recebem somente campos autorizados, privados por padrao. | UI/API/seguranca | Passou: componente exibe dados e conteudos em teste frontend; separacao de rotas validada no teste do header; endpoints `/mine` autenticados cobertos por integracao com dois usuarios (09/12/2026). Matriz completa de visibilidade ainda pendente |
| TC-09 | Afinidades (RF04, RB02) | Configurar interesses compartilhados e consultar sugestoes. | Sugestoes explicam apenas interesses compartilhados; nenhum atributo sensivel e inferido. | API | Bloqueado por funcionalidade ausente |
| TC-10 | Criar Study Session (RF05-RF06) | Criar sessao com tema, data futura, duracao, modalidade e capacidade validos; consultar detalhes. | Sessao persiste e apresenta vagas e estado corretos. | API | Passou no teste de integracao de participacao (28/11/2026) |
| TC-11 | Participacao e lotacao (RF07, RB03) | Entrar duas vezes na mesma sessao; tentar ultrapassar capacidade; cancelar participacao. | Duplicidade e excesso recusados atomicamente; cancelamento libera vaga. | Unidade/integracao | Passou: duplicidade e excesso retornam conflito; sair reduz contagem de participantes (30/11/2026). Concorrencia simultanea nao foi simulada |
| TC-12 | Playlist com link externo (RF08-RF09, RB04) | Criar playlist contextual e adicionar referencia externa valida; tentar URL/protocolo invalido. | Playlist salva metadados e link; musica comercial nao e carregada/hospedada. | API | Passou: privacidade, HTTPS e recusa de javascript (28/11/2026) |
| TC-13 | Radar do Campus (RF10) | Criar e consultar evento com organizador, data, local e descricao; tentar publicar sem permissao. | Evento valido aparece conforme visibilidade; usuario sem permissao recebe 403. | API | Passou: criacao sem autenticacao retorna 401; eventos de comunidade e publicos respeitam visibilidade; visibilidade invalida retorna 400 (30/11/2026). Nao ha papeis de publicacao separados |
| TC-14 | Denuncia (RF11, RB06) | Denunciar perfil, sessao, evento ou conteudo com motivo. | Denuncia e registrada para analise; alvo nao e removido automaticamente. | API | Passou para evento: alvo inexistente, duplicidade e registro (28/11/2026); outros alvos pendentes |
| TC-15 | Moderacao (RF12) | Moderador analisa denuncia, registra decisao e justificativa; estudante tenta acessar fila. | Decisao fica auditavel; moderador autorizado acessa; estudante recebe 403. | API/seguranca | Passou: estudante negado e moderador registra decisao (28/11/2026) |
| TC-16 | Bloqueio (RF13) | Bloquear outro perfil; tentar duplicar bloqueio ou bloquear a propria conta. | Interacoes previstas pela politica sao restringidas; duplicidade e auto-bloqueio recusados. | API | Passou: bloqueio impede entrada em sessao, duplicidade retorna 409 e auto-bloqueio 400 (30/11/2026) |
| TC-17 | Responsividade e estados (RNF01, RF14) | Acessar fluxos em desktop/mobile e simular carregamento, sucesso, lista vazia e falha da API. | Layout utilizavel; estados e mensagens compreensiveis, sem depender do console. | UI/E2E | Parcial: smoke manual a 390x844 verificou menu mobile, navegacao e formulario de sessao; estados de falha/lista vazia e todos os fluxos nao foram cobertos (30/11/2026) |
| TC-18 | Segredos (RNF05) | Inspecionar arquivos versionados e historico com detector de segredos; conferir configuracao local. | Nenhum segredo real versionado; exemplos contem apenas placeholders. | Seguranca | Parcial: busca por padroes de chaves/PEM/URIs Atlas na arvore e historico sem ocorrencias; sem ferramenta dedicada instalada e sem auditoria de todos os formatos (30/11/2026) |

## Evidencias

Manter registros de cada execucao em `docs/evidencias/` com data, commit, comando, resultado e defeito/correcao relacionada. Capturas de tela devem usar dados ficticios. Nao registrar credenciais, dados academicos reais ou tokens.

## Registro inicial da auditoria

- Frontend: `npm test -- --watch=false` - 7 testes, 3 passaram e 4 falharam por dependencia `ActivatedRoute` ausente nos testes de App, Header e Home.
- Frontend: `npm run build` - passou; os estilos de Home, Musicas e Artistas ultrapassam o budget configurado.
- Backend: `mvnw test` - 1 teste com erro ao inicializar MongoDB, pois `MONGODB_URI` nao esta definida no ambiente de auditoria. O teste atual tenta subir toda a aplicacao e nao esta isolado do banco.

## Execucao apos correcoes de configuracao

- Data: 27/11/2026.
- Frontend: `npm test -- --watch=false` - **passou**, 6 arquivos e 7 testes. Os testes de App, Header e Home agora fornecem o roteador utilizado pelos componentes.
- Backend: `mvnw.cmd test` - **passou**, 1 teste de contexto. Foi usado `mongodb://localhost:27017/spotfacisa-test`; a instancia local respondeu. Nenhuma conexao com Atlas foi solicitada.
- Frontend production build: a linha de base passou antes da alteracao dos testes; repetir ao final das mudancas de produto.

Esses resultados sao a linha de base da auditoria, nao evidencias de aprovacao dos casos funcionais acima.

- Frontend production build: 
pm run build - **passou** em 27/11/2026; permanecem tres avisos de budget de CSS.


## Execucao de 30/11/2026

Consultar `docs/evidencias/execucao-2026-11-30.md` para comandos, resultados, correcao do POM, ampliacao dos cenarios negativos, smoke mobile e limites da varredura de segredos.


## Correcao da falha ao salvar perfil - 09/12/2026

O preflight CORS da atualizacao PATCH /api/v1/profiles/me retornava HTTP 403 porque PATCH nao estava listado em CorsConfig. A configuracao foi corrigida e o caso automatizado foi adicionado. Consulte docs/evidencias/execucao-2026-12-09.md.
