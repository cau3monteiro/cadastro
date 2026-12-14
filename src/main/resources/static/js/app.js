const botoesNavegacao = document.querySelectorAll("nav button");
const titulo = document.querySelector("main h2");
const descricao = document.querySelector("main p");
const botaoSair = document.querySelector("#botao-sair");
const secaoVisaoGeral = document.querySelector("#secao-visao-geral");
const mensagemVisaoGeral = document.querySelector("#mensagem-visao-geral");
const secaoUsuarios = document.querySelector("#secao-usuarios");
let tokenCsrf;

async function fetch(url, opcoes = {}) {
    const metodo = (opcoes.method || "GET").toUpperCase();
    const cabecalhos = new Headers(opcoes.headers || {});

    if (!["GET", "HEAD", "OPTIONS", "TRACE"].includes(metodo)) {
        if (!tokenCsrf) {
            const respostaCsrf = await window.fetch("/csrf");
            if (!respostaCsrf.ok) {
                throw new Error(`Falha ao preparar a requisição (HTTP ${respostaCsrf.status}).`);
            }
            tokenCsrf = (await respostaCsrf.json()).token;
        }
        cabecalhos.set("X-XSRF-TOKEN", tokenCsrf);
    }

    const resposta = await window.fetch(url, { ...opcoes, headers: cabecalhos });
    if (
        resposta.redirected &&
        new URL(resposta.url).pathname === "/login.html"
    ) {
        window.location.assign("/login.html");
    }
    return resposta;
}

botaoSair.addEventListener("click", async () => {
    botaoSair.disabled = true;
    try {
        const resposta = await fetch("/logout", { method: "POST" });
        if (!resposta.ok) {
            throw new Error(`Falha ao encerrar sessão (HTTP ${resposta.status}).`);
        }
        window.location.assign("/login.html?logout");
    } catch (erro) {
        botaoSair.disabled = false;
        atualizarMensagemStatus(
            mensagemVisaoGeral,
            `Falha ao encerrar sessão: ${erro.message}`
        );
    }
});

const formUsuario = document.querySelector("#form-usuario");
const listaUsuarios = document.querySelector("#lista-usuarios");
const paginacaoUsuarios = document.querySelector("#paginacao-usuarios");
const paginaAnteriorUsuarios = document.querySelector("#pagina-anterior-usuarios");
const proximaPaginaUsuarios = document.querySelector("#proxima-pagina-usuarios");
const paginaAtualUsuarios = document.querySelector("#pagina-atual-usuarios");
const mensagemForm = document.querySelector("#mensagem-form");
const TAMANHO_PAGINA_USUARIOS = 20;
let usuariosCadastrados = [];
let paginaUsuarios = 0;
let totalPaginasUsuarios = 0;
let usuariosInativos = [];
const formBuscarUsuarios = document.querySelector("#form-buscar-usuarios");
const campoBuscaUsuarios = document.querySelector("#busca-usuarios");
const botaoLimparBuscaUsuarios =
    document.querySelector("#limpar-busca-usuarios");
let termoBuscaUsuarios = "";

const botaoInativos = document.querySelector("#botao-inativos");
const listaInativos = document.querySelector("#lista-inativos");
const paginacaoUsuariosInativos = document.querySelector("#paginacao-usuarios-inativos");
const paginaAnteriorUsuariosInativos =
    document.querySelector("#pagina-anterior-usuarios-inativos");
const proximaPaginaUsuariosInativos =
    document.querySelector("#proxima-pagina-usuarios-inativos");
const paginaAtualUsuariosInativos =
    document.querySelector("#pagina-atual-usuarios-inativos");
let paginaUsuariosInativos = 0;
let totalPaginasUsuariosInativos = 0;
const formEditar = document.querySelector("#form-editar-usuario");
const campoEditarId = document.querySelector("#editar-id");
const campoEditarNome = document.querySelector("#editar-nome");
const campoEditarEmail = document.querySelector("#editar-email");
const campoEditarCpf = document.querySelector("#editar-cpf");
const botaoCancelarEdicao = document.querySelector("#cancelar-edicao");

const secaoLivros = document.querySelector("#secao-livros");
const formLivro = document.querySelector("#form-livro");
const listaLivros = document.querySelector("#lista-livros");
const mensagemLivros = document.querySelector("#mensagem-livros");
const botaoLivrosInativos = document.querySelector("#botao-livros-inativos");
const listaLivrosInativos = document.querySelector("#lista-livros-inativos");
const paginacaoLivros = document.querySelector("#paginacao-livros");
const paginaAnteriorLivros = document.querySelector("#pagina-anterior-livros");
const proximaPaginaLivros = document.querySelector("#proxima-pagina-livros");
const paginaAtualLivros = document.querySelector("#pagina-atual-livros");
const paginacaoLivrosInativos = document.querySelector("#paginacao-livros-inativos");
const paginaAnteriorLivrosInativos =
    document.querySelector("#pagina-anterior-livros-inativos");
const proximaPaginaLivrosInativos =
    document.querySelector("#proxima-pagina-livros-inativos");
const paginaAtualLivrosInativos =
    document.querySelector("#pagina-atual-livros-inativos");
const TAMANHO_PAGINA_LIVROS = 20;
let paginaLivros = 0;
let totalPaginasLivros = 0;
let totalLivrosAtivos = 0;
let paginaLivrosInativos = 0;
let totalPaginasLivrosInativos = 0;
const formBuscarLivros = document.querySelector("#form-buscar-livros");
const campoBuscaLivros = document.querySelector("#busca-livros");
const botaoLimparBuscaLivros =
    document.querySelector("#limpar-busca-livros");
let termoBuscaLivros = "";
const TAMANHO_PAGINA_EXEMPLARES = 20;
const paginasExemplaresAtivos = new WeakMap();
const paginasExemplaresInativos = new WeakMap();
const termosExemplaresAtivos = new WeakMap();
const termosExemplaresInativos = new WeakMap();

const secaoEmprestimos = document.querySelector("#secao-emprestimos");
const formEmprestimo = document.querySelector("#form-emprestimo");
const campoUsuarioEmprestimo = document.querySelector("#usuario-emprestimo");
const campoExemplarEmprestimo = document.querySelector("#exemplar-emprestimo");
const paginacaoExemplaresDisponiveis =
    document.querySelector("#paginacao-exemplares-disponiveis");
const paginaAnteriorExemplaresDisponiveis =
    document.querySelector("#pagina-anterior-exemplares-disponiveis");
const proximaPaginaExemplaresDisponiveis =
    document.querySelector("#proxima-pagina-exemplares-disponiveis");
const paginaAtualExemplaresDisponiveis =
    document.querySelector("#pagina-atual-exemplares-disponiveis");
const formBuscarExemplaresDisponiveis =
    document.querySelector("#form-buscar-exemplares-disponiveis");
const campoBuscaExemplaresDisponiveis =
    document.querySelector("#busca-exemplares-disponiveis");
const botaoLimparBuscaExemplaresDisponiveis =
    document.querySelector("#limpar-busca-exemplares-disponiveis");
const TAMANHO_PAGINA_EXEMPLARES_DISPONIVEIS = 20;
let paginaExemplaresDisponiveis = 0;
let totalPaginasExemplaresDisponiveis = 0;
let termoBuscaExemplaresDisponiveis = "";
const listaEmprestimos = document.querySelector("#lista-emprestimos");
const paginacaoEmprestimosAtivos = document.querySelector("#paginacao-emprestimos-ativos");
const paginaAnteriorEmprestimosAtivos =
    document.querySelector("#pagina-anterior-emprestimos-ativos");
const proximaPaginaEmprestimosAtivos =
    document.querySelector("#proxima-pagina-emprestimos-ativos");
const paginaAtualEmprestimosAtivos =
    document.querySelector("#pagina-atual-emprestimos-ativos");
const formBuscarEmprestimosAtivos =
    document.querySelector("#form-buscar-emprestimos-ativos");
const campoBuscaEmprestimosAtivos =
    document.querySelector("#busca-emprestimos-ativos");
const botaoLimparBuscaEmprestimosAtivos =
    document.querySelector("#limpar-busca-emprestimos-ativos");
const campoDataInicioAtivos =
    document.querySelector("#data-inicio-ativos");
const campoDataFimAtivos =
    document.querySelector("#data-fim-ativos");
const mensagemEmprestimos = document.querySelector("#mensagem-emprestimos");
const botaoHistoricoEmprestimos = document.querySelector("#botao-historico-emprestimos");
const listaHistoricoEmprestimos = document.querySelector("#lista-historico-emprestimos");
const controlesPaginacaoHistorico = document.querySelector(".paginacao-historico");
const filtroHistoricoEmprestimos = document.querySelector("#filtro-historico-emprestimos");
const filtroSituacaoEmprestimos = document.querySelector("#filtro-situacao-emprestimos");
const formBuscarHistoricoEmprestimos =
    document.querySelector("#form-buscar-historico-emprestimos");
const campoBuscaHistoricoEmprestimos =
    document.querySelector("#busca-historico-emprestimos");
const botaoLimparBuscaHistoricoEmprestimos =
    document.querySelector("#limpar-busca-historico-emprestimos");
const campoDataInicioHistorico =
    document.querySelector("#data-inicio-historico");
const campoDataFimHistorico =
    document.querySelector("#data-fim-historico");
const botaoPaginaAnteriorHistorico = document.querySelector("#pagina-anterior-historico");
const botaoProximaPaginaHistorico = document.querySelector("#proxima-pagina-historico");
const paginaAtualHistorico = document.querySelector("#pagina-atual-historico");
const TAMANHO_PAGINA_HISTORICO = 20;
const TAMANHO_PAGINA_EMPRESTIMOS_ATIVOS = 20;
const dialogoConfirmacaoEmprestimo =
    document.querySelector("#confirmar-acao-emprestimo");
const tituloConfirmacaoEmprestimo =
    document.querySelector("#titulo-confirmacao-emprestimo");
const descricaoConfirmacaoEmprestimo =
    document.querySelector("#descricao-confirmacao-emprestimo");
const iconeConfirmacaoEmprestimo =
    document.querySelector("#icone-confirmacao-emprestimo");
const botaoCancelarConfirmacaoEmprestimo =
    document.querySelector("#cancelar-confirmacao-emprestimo");
const botaoExecutarConfirmacaoEmprestimo =
    document.querySelector("#executar-confirmacao-emprestimo");
let acaoEmprestimoPendente = null;
let paginaEmprestimosAtivos = 0;
let totalPaginasEmprestimosAtivos = 0;
let termoBuscaEmprestimosAtivos = "";
let historicoEmprestimos = [];
let paginaHistorico = 0;
let totalPaginasHistorico = 0;
let totalEmprestimosHistorico = 0;
let filtrosHistoricoCarregados = false;
let termoBuscaHistoricoEmprestimos = "";

const secaoMultas = document.querySelector("#secao-multas");
const campoUsuarioMultas = document.querySelector("#usuario-multas");
const saldoMultas = document.querySelector("#saldo-multas");
const listaMultas = document.querySelector("#lista-multas");
const listaPagamentos = document.querySelector("#lista-pagamentos");
const paginacaoPagamentos = document.querySelector("#paginacao-pagamentos");
const paginaAnteriorPagamentos = document.querySelector("#pagina-anterior-pagamentos");
const proximaPaginaPagamentos = document.querySelector("#proxima-pagina-pagamentos");
const paginaAtualPagamentos = document.querySelector("#pagina-atual-pagamentos");
const formBuscarPagamentos = document.querySelector("#form-buscar-pagamentos");
const campoBuscaPagamentos = document.querySelector("#busca-pagamentos");
const botaoLimparBuscaPagamentos =
    document.querySelector("#limpar-busca-pagamentos");
const campoDataInicioPagamentos =
    document.querySelector("#data-inicio-pagamentos");
const campoDataFimPagamentos =
    document.querySelector("#data-fim-pagamentos");
const TAMANHO_PAGINA_PAGAMENTOS = 20;
let paginaPagamentos = 0;
let totalPaginasPagamentos = 0;
let termoBuscaPagamentos = "";
const paginasPagamentosPorEmprestimo = new Map();
const historicosPagamentosAbertos = new Set();
const periodosPagamentosPorEmprestimo = new Map();
const mensagemMultas = document.querySelector("#mensagem-multas");
const listaEmprestimosAtrasados = document.querySelector("#lista-emprestimos-atrasados");
const paginacaoAtrasados = document.querySelector("#paginacao-atrasados");
const paginaAnteriorAtrasados = document.querySelector("#pagina-anterior-atrasados");
const proximaPaginaAtrasados = document.querySelector("#proxima-pagina-atrasados");
const paginaAtualAtrasados = document.querySelector("#pagina-atual-atrasados");
const formBuscarAtrasados = document.querySelector("#form-buscar-atrasados");
const campoBuscaAtrasados = document.querySelector("#busca-atrasados");
const botaoLimparBuscaAtrasados =
    document.querySelector("#limpar-busca-atrasados");
const campoDataPrevistaInicioAtrasados =
    document.querySelector("#data-prevista-inicio-atrasados");
const campoDataPrevistaFimAtrasados =
    document.querySelector("#data-prevista-fim-atrasados");
const TAMANHO_PAGINA_ATRASADOS = 20;
let paginaAtrasados = 0;
let totalPaginasAtrasados = 0;
let termoBuscaAtrasados = "";

const descricoesPorSecao = {
    "Visão geral": "Acompanhe os principais indicadores e acesse rapidamente cada fluxo.",
    "Usuários": "Aqui você poderá consultar e cadastrar usuários.",
    "Livros e exemplares": "Aqui você poderá consultar livros e exemplares.",
    "Empréstimos": "Aqui você poderá acompanhar os empréstimos.",
    "Multas e pagamentos": "Aqui você poderá consultar multas e pagamentos."
};

function atualizarMensagemStatus(elemento, texto) {
    elemento.textContent = texto;
    elemento.classList.toggle("mensagem-erro", texto.startsWith("Falha"));
    elemento.classList.toggle("mensagem-sucesso", !texto.startsWith("Falha"));
    elemento.hidden = false;
}

function adicionarMensagemListaVazia(lista, texto) {
    const item = document.createElement("li");
    item.classList.add("estado-vazio");
    item.textContent = texto;
    lista.append(item);
}

function mostrarMensagem(texto) {
    atualizarMensagemStatus(mensagemForm, texto);
}

function limparMensagem() {
    mensagemForm.textContent = "";
    mensagemForm.hidden = true;
}

async function mensagemDeErroDaResposta(resposta) {
    try {
        const detalhe = await resposta.json();
        return detalhe.erro || `Erro HTTP: ${resposta.status}`;
    } catch {
        return `Erro HTTP: ${resposta.status}`;
    }
}

async function carregarVisaoGeral() {
    const indicadores = [
        document.querySelector("#resumo-usuarios"),
        document.querySelector("#resumo-livros"),
        document.querySelector("#resumo-emprestimos"),
        document.querySelector("#resumo-atrasos")
    ];
    indicadores.forEach((indicador) => {
        indicador.textContent = "—";
    });
    mensagemVisaoGeral.textContent = "Carregando indicadores...";
    mensagemVisaoGeral.hidden = false;
    mensagemVisaoGeral.classList.remove("mensagem-erro", "mensagem-sucesso");

    try {
        const resposta = await fetch("/biblioteca/resumo");
        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const resumo = await resposta.json();

        indicadores[0].textContent = resumo.usuariosAtivos;
        indicadores[1].textContent = resumo.livrosAtivos;
        indicadores[2].textContent = resumo.emprestimosAtivos;
        indicadores[3].textContent = resumo.emprestimosAtrasados;
        atualizarMensagemStatus(mensagemVisaoGeral, "Indicadores atualizados.");
    } catch (erro) {
        atualizarMensagemStatus(
            mensagemVisaoGeral,
            `Falha ao carregar visão geral: ${erro.message}`
        );
    }
}

botoesNavegacao.forEach((botao) => {
    botao.addEventListener("click", () => {
        const nomeSecao = botao.textContent.trim();

        titulo.textContent = nomeSecao;
        descricao.textContent = descricoesPorSecao[nomeSecao];

        botoesNavegacao.forEach((item) => {
            const ativo = item === botao;
            item.classList.toggle("ativo", ativo);
            if (ativo) {
                item.setAttribute("aria-current", "page");
            } else {
                item.removeAttribute("aria-current");
            }
        });

        secaoVisaoGeral.hidden = nomeSecao !== "Visão geral";
        secaoUsuarios.hidden = nomeSecao !== "Usuários";
        secaoLivros.hidden = nomeSecao !== "Livros e exemplares";
        secaoEmprestimos.hidden = nomeSecao !== "Empréstimos";
        secaoMultas.hidden = nomeSecao !== "Multas e pagamentos";

        if (!secaoVisaoGeral.hidden) {
            carregarVisaoGeral();
        }

        if (!secaoUsuarios.hidden) {
            carregarUsuarios();
        }

        if (!secaoLivros.hidden) {
            carregarLivros();
        }

        if (!secaoEmprestimos.hidden) {
            carregarEmprestimos();
        }

        if (!secaoMultas.hidden) {
            carregarUsuariosParaMultas();
        }
    });
});

document.querySelectorAll("[data-secao]").forEach((botao) => {
    botao.addEventListener("click", () => {
        const destino = Array.from(botoesNavegacao).find(
            (item) => item.textContent.trim() === botao.dataset.secao
        );
        destino?.click();
    });
});

formUsuario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    limparMensagem();

    const dados = Object.fromEntries(new FormData(formUsuario));

    try {
        const resposta = await fetch("/usuarios", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(dados)
        });

        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        formUsuario.reset();
        await carregarUsuarios();
        mostrarMensagem("Usuário cadastrado com sucesso.");
    } catch (erro) {
        mostrarMensagem(`Falha ao cadastrar: ${erro.message}`);
    }
});

async function carregarUsuarios() {
    listaUsuarios.replaceChildren();
    paginacaoUsuarios.hidden = true;
    paginaAnteriorUsuarios.disabled = true;
    proximaPaginaUsuarios.disabled = true;

    try {
        const parametros = new URLSearchParams({
            ativo: "true",
            page: String(paginaUsuarios),
            size: String(TAMANHO_PAGINA_USUARIOS)
        });
        if (termoBuscaUsuarios) {
            parametros.set("q", termoBuscaUsuarios);
        }
        const resposta = await fetch(
            `/usuarios/pagina?${parametros}`
        );

        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const pagina = await resposta.json();
        if (pagina.totalPages > 0 && paginaUsuarios >= pagina.totalPages) {
            paginaUsuarios = pagina.totalPages - 1;
            return carregarUsuarios();
        }

        paginaUsuarios = pagina.totalPages === 0 ? 0 : pagina.number;
        totalPaginasUsuarios = pagina.totalPages;
        usuariosCadastrados = pagina.content;
        renderizarUsuarios();
        atualizarControlesPaginacao(
            paginacaoUsuarios,
            paginaAnteriorUsuarios,
            proximaPaginaUsuarios,
            paginaAtualUsuarios,
            pagina,
            true
        );
    } catch (erro) {
        mostrarMensagem(`Falha ao carregar usuários: ${erro.message}`);
    }
}

paginaAnteriorUsuarios.addEventListener("click", async () => {
    if (paginaUsuarios > 0) {
        paginaUsuarios--;
        await carregarUsuarios();
    }
});

proximaPaginaUsuarios.addEventListener("click", async () => {
    if (paginaUsuarios + 1 < totalPaginasUsuarios) {
        paginaUsuarios++;
        await carregarUsuarios();
    }
});

formBuscarUsuarios.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    termoBuscaUsuarios = campoBuscaUsuarios.value.trim();
    paginaUsuarios = 0;
    paginaUsuariosInativos = 0;
    await carregarUsuarios();
    if (!listaInativos.hidden) {
        await carregarUsuariosInativos();
    }
});

botaoLimparBuscaUsuarios.addEventListener("click", async () => {
    campoBuscaUsuarios.value = "";
    termoBuscaUsuarios = "";
    paginaUsuarios = 0;
    paginaUsuariosInativos = 0;
    await carregarUsuarios();
    if (!listaInativos.hidden) {
        await carregarUsuariosInativos();
    }
});

function renderizarUsuarios() {
    listaUsuarios.replaceChildren();

    if (usuariosCadastrados.length === 0) {
        adicionarMensagemListaVazia(listaUsuarios, "Nenhum usuário cadastrado.");
        return;
    }

    usuariosCadastrados.forEach((usuario) => {
        const item = document.createElement("li");
        item.classList.add("usuario-lista-item");

        const dadosUsuario = document.createElement("span");
        dadosUsuario.classList.add("usuario-dados");
        dadosUsuario.textContent =
            `${usuario.id} — ${usuario.nome} (${usuario.email})`;

        const acoes = document.createElement("div");
        acoes.classList.add("usuario-acoes");

        const botaoEditar = document.createElement("button");
        botaoEditar.type = "button";
        botaoEditar.textContent = "Editar";
        botaoEditar.addEventListener("click", () => editarUsuario(usuario.id));

        const botaoDesativar = document.createElement("button");
        botaoDesativar.type = "button";
        botaoDesativar.classList.add("botao-perigo");
        botaoDesativar.textContent = "Desativar";
        botaoDesativar.addEventListener("click", () => desativarUsuario(usuario));

        acoes.append(botaoEditar, botaoDesativar);
        item.append(dadosUsuario, acoes);
        listaUsuarios.append(item);
    });
}

function atualizarControlesPaginacao(
    controles,
    botaoAnterior,
    botaoProxima,
    indicador,
    pagina,
    mostrar
) {
    const temRegistros = pagina.totalElements > 0;
    controles.hidden = !mostrar || !temRegistros;
    botaoAnterior.disabled = !temRegistros || pagina.first;
    botaoProxima.disabled = !temRegistros || pagina.last;

    if (temRegistros) {
        indicador.textContent = `Página ${pagina.number + 1} de ${pagina.totalPages}`;
    }
}

function adicionarControlesPaginacaoExemplares(
    lista,
    pagina,
    recarregar,
    paginas
) {
    const controles = document.createElement("div");
    controles.classList.add("paginacao-exemplares");
    controles.setAttribute("role", "group");
    controles.setAttribute("aria-label", "Paginação dos exemplares");

    const anterior = document.createElement("button");
    anterior.type = "button";
    anterior.textContent = "Anterior";
    anterior.disabled = pagina.first;
    anterior.addEventListener("click", () => {
        const atual = paginas.get(lista) ?? 0;
        if (atual > 0) {
            paginas.set(lista, atual - 1);
            recarregar();
        }
    });

    const indicador = document.createElement("span");
    indicador.setAttribute("aria-live", "polite");
    indicador.textContent = `Página ${pagina.number + 1} de ${pagina.totalPages}`;

    const proxima = document.createElement("button");
    proxima.type = "button";
    proxima.textContent = "Próxima";
    proxima.disabled = pagina.last;
    proxima.addEventListener("click", () => {
        const atual = paginas.get(lista) ?? 0;
        if (atual + 1 < pagina.totalPages) {
            paginas.set(lista, atual + 1);
            recarregar();
        }
    });

    controles.append(anterior, indicador, proxima);
    const item = document.createElement("li");
    item.classList.add("estado-paginacao");
    item.append(controles);
    lista.append(item);
}

function adicionarBuscaExemplares(
    lista,
    termos,
    paginas,
    recarregar
) {
    const item = document.createElement("li");
    item.classList.add("busca-exemplares");

    const formulario = document.createElement("form");
    const rotulo = document.createElement("label");
    const campo = document.createElement("input");
    const buscar = document.createElement("button");
    const limpar = document.createElement("button");

    rotulo.textContent = "Buscar por código patrimonial";
    campo.type = "search";
    campo.autocomplete = "off";
    campo.value = termos.get(lista) ?? "";
    buscar.type = "submit";
    buscar.textContent = "Buscar";
    limpar.type = "button";
    limpar.textContent = "Limpar";

    formulario.addEventListener("submit", (evento) => {
        evento.preventDefault();
        termos.set(lista, campo.value.trim());
        paginas.set(lista, 0);
        recarregar();
    });
    limpar.addEventListener("click", () => {
        campo.value = "";
        termos.set(lista, "");
        paginas.set(lista, 0);
        recarregar();
    });

    formulario.append(rotulo, campo, buscar, limpar);
    item.append(formulario);
    lista.append(item);
}

async function editarUsuario(id) {
    limparMensagem();

    try {
        const resposta = await fetch(`/usuarios/${id}`);

        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const usuario = await resposta.json();

        campoEditarId.value = usuario.id;
        campoEditarNome.value = usuario.nome;
        campoEditarEmail.value = usuario.email;
        campoEditarCpf.value = "";
        formEditar.hidden = false;
    } catch (erro) {
        mostrarMensagem(`Falha ao buscar usuário: ${erro.message}`);
    }
}

formEditar.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    limparMensagem();

    const id = campoEditarId.value;
    const dados = {
        nome: campoEditarNome.value,
        email: campoEditarEmail.value,
        cpf: campoEditarCpf.value
    };

    try {
        const resposta = await fetch(`/usuarios/${id}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(dados)
        });

        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        formEditar.reset();
        formEditar.hidden = true;

        await carregarUsuarios();

        if (!listaInativos.hidden) {
            await carregarUsuariosInativos();
        }

        mostrarMensagem("Usuário atualizado com sucesso.");
    } catch (erro) {
        mostrarMensagem(`Falha ao atualizar: ${erro.message}`);
    }
});

botaoCancelarEdicao.addEventListener("click", () => {
    formEditar.reset();
    formEditar.hidden = true;
    limparMensagem();
});

async function desativarUsuario(usuario) {
    const confirmar = window.confirm(`Desativar o usuário ${usuario.nome}?`);

    if (!confirmar) {
        return;
    }

    limparMensagem();

    try {
        const resposta = await fetch(`/usuarios/${usuario.id}`, {
            method: "DELETE"
        });

        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        await carregarUsuarios();

        if (!listaInativos.hidden) {
            await carregarUsuariosInativos();
        }

        mostrarMensagem("Usuário desativado.");
    } catch (erro) {
        mostrarMensagem(`Falha ao desativar: ${erro.message}`);
    }
}

botaoInativos.addEventListener("click", async () => {
    listaInativos.hidden = !listaInativos.hidden;
    botaoInativos.textContent = listaInativos.hidden
        ? "Ver usuários inativos"
        : "Ocultar usuários inativos";

    if (!listaInativos.hidden) {
        await carregarUsuariosInativos();
    } else {
        paginacaoUsuariosInativos.hidden = true;
    }
});

async function carregarUsuariosInativos() {
    listaInativos.replaceChildren();
    paginacaoUsuariosInativos.hidden = true;
    paginaAnteriorUsuariosInativos.disabled = true;
    proximaPaginaUsuariosInativos.disabled = true;

    try {
        const parametros = new URLSearchParams({
            ativo: "false",
            page: String(paginaUsuariosInativos),
            size: String(TAMANHO_PAGINA_USUARIOS)
        });
        if (termoBuscaUsuarios) {
            parametros.set("q", termoBuscaUsuarios);
        }
        const resposta = await fetch(
            `/usuarios/pagina?${parametros}`
        );

        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const pagina = await resposta.json();
        if (pagina.totalPages > 0 && paginaUsuariosInativos >= pagina.totalPages) {
            paginaUsuariosInativos = pagina.totalPages - 1;
            return carregarUsuariosInativos();
        }

        paginaUsuariosInativos = pagina.totalPages === 0 ? 0 : pagina.number;
        totalPaginasUsuariosInativos = pagina.totalPages;
        usuariosInativos = pagina.content;
        renderizarUsuariosInativos();
        atualizarControlesPaginacao(
            paginacaoUsuariosInativos,
            paginaAnteriorUsuariosInativos,
            proximaPaginaUsuariosInativos,
            paginaAtualUsuariosInativos,
            pagina,
            !listaInativos.hidden
        );
    } catch (erro) {
        mostrarMensagem(`Falha ao carregar usuários inativos: ${erro.message}`);
    }
}

paginaAnteriorUsuariosInativos.addEventListener("click", async () => {
    if (paginaUsuariosInativos > 0) {
        paginaUsuariosInativos--;
        await carregarUsuariosInativos();
    }
});

proximaPaginaUsuariosInativos.addEventListener("click", async () => {
    if (paginaUsuariosInativos + 1 < totalPaginasUsuariosInativos) {
        paginaUsuariosInativos++;
        await carregarUsuariosInativos();
    }
});

function renderizarUsuariosInativos() {
    listaInativos.replaceChildren();

    if (usuariosInativos.length === 0) {
        adicionarMensagemListaVazia(listaInativos, "Nenhum usuário inativo.");
        return;
    }

    usuariosInativos.forEach((usuario) => {
        const item = document.createElement("li");
        item.classList.add("usuario-lista-item");

        const dadosUsuario = document.createElement("span");
        dadosUsuario.classList.add("usuario-dados");
        dadosUsuario.textContent =
            `${usuario.id} — ${usuario.nome} (${usuario.email})`;

        const botaoReativar = document.createElement("button");
        botaoReativar.type = "button";
        botaoReativar.textContent = "Reativar";
        botaoReativar.addEventListener("click", () => reativarUsuario(usuario));

        const acoes = document.createElement("div");
        acoes.classList.add("usuario-acoes");
        acoes.append(botaoReativar);

        item.append(dadosUsuario, acoes);
        listaInativos.append(item);
    });
}

async function reativarUsuario(usuario) {
    limparMensagem();

    try {
        const resposta = await fetch(`/usuarios/${usuario.id}/ativacao`, {
            method: "PATCH"
        });

        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        await carregarUsuarios();
        await carregarUsuariosInativos();
        mostrarMensagem("Usuário reativado.");
    } catch (erro) {
        mostrarMensagem(`Falha ao reativar: ${erro.message}`);
    }
}

function mostrarMensagemLivros(texto) {
    atualizarMensagemStatus(mensagemLivros, texto);
}

formLivro.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    mensagemLivros.hidden = true;

    const dados = Object.fromEntries(new FormData(formLivro));

    try {
        const resposta = await fetch("/livros", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(dados)
        });

        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        formLivro.reset();
        paginaLivros = Math.floor(totalLivrosAtivos / TAMANHO_PAGINA_LIVROS);
        await carregarLivros();
        mostrarMensagemLivros("Livro cadastrado com sucesso.");
    } catch (erro) {
        mostrarMensagemLivros(`Falha ao cadastrar livro: ${erro.message}`);
    }
});

async function carregarLivros() {
    listaLivros.replaceChildren();
    paginacaoLivros.hidden = true;
    paginaAnteriorLivros.disabled = true;
    proximaPaginaLivros.disabled = true;

    try {
        const parametros = new URLSearchParams({
            ativo: "true",
            page: String(paginaLivros),
            size: String(TAMANHO_PAGINA_LIVROS)
        });
        if (termoBuscaLivros) {
            parametros.set("q", termoBuscaLivros);
        }
        const resposta = await fetch(
            `/livros/pagina?${parametros}`
        );

        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const pagina = await resposta.json();
        if (pagina.totalPages > 0 && paginaLivros >= pagina.totalPages) {
            paginaLivros = pagina.totalPages - 1;
            return carregarLivros();
        }

        paginaLivros = pagina.totalPages === 0 ? 0 : pagina.number;
        totalPaginasLivros = pagina.totalPages;
        totalLivrosAtivos = pagina.totalElements;
        const livros = pagina.content;
        listaLivros.hidden = false;

        if (livros.length === 0) {
            adicionarMensagemListaVazia(listaLivros, "Nenhum livro cadastrado.");
            return true;
        }

        livros.forEach((livro) => {
            const item = document.createElement("li");
            const tituloLivro = document.createElement("h4");
            tituloLivro.textContent = `${livro.id} — ${livro.nome}`;
            const botaoDesativarLivro = document.createElement("button");
            botaoDesativarLivro.type = "button";
            botaoDesativarLivro.classList.add("botao-perigo");
            botaoDesativarLivro.textContent = "Desativar livro";
            botaoDesativarLivro.addEventListener("click", () => {
                alterarSituacaoLivro(livro, false);
            });

            const formularioExemplar = document.createElement("form");
            const rotulo = document.createElement("label");
            const campoCodigo = document.createElement("input");
            const botaoCadastrar = document.createElement("button");
            const listaExemplares = document.createElement("ul");
            const listaExemplaresInativos = document.createElement("ul");

            rotulo.textContent = "Código de patrimônio";
            campoCodigo.type = "text";
            campoCodigo.required = true;
            botaoCadastrar.type = "submit";
            botaoCadastrar.textContent = "Cadastrar exemplar";

            formularioExemplar.append(rotulo, campoCodigo, botaoCadastrar);
            formularioExemplar.addEventListener("submit", async (evento) => {
                evento.preventDefault();
                await cadastrarExemplar(livro.id, campoCodigo, listaExemplares);
            });

            const botaoVerExemplares = document.createElement("button");
            botaoVerExemplares.type = "button";
            botaoVerExemplares.textContent = "Ver exemplares ativos";
            botaoVerExemplares.addEventListener("click", () => {
                carregarExemplares(livro.id, listaExemplares);
            });

            const botaoVerInativos = document.createElement("button");
            botaoVerInativos.type = "button";
            botaoVerInativos.textContent = "Ver exemplares inativos";
            botaoVerInativos.addEventListener("click", async () => {
                listaExemplaresInativos.hidden = !listaExemplaresInativos.hidden;
                botaoVerInativos.textContent = listaExemplaresInativos.hidden
                    ? "Ver exemplares inativos"
                    : "Ocultar exemplares inativos";

                if (!listaExemplaresInativos.hidden) {
                    await carregarExemplaresInativos(
                        livro.id,
                        listaExemplaresInativos,
                        listaExemplares
                    );
                }
            });
            listaExemplaresInativos.hidden = true;

            item.append(
                tituloLivro,
                botaoDesativarLivro,
                formularioExemplar,
                botaoVerExemplares,
                listaExemplares,
                botaoVerInativos,
                listaExemplaresInativos
            );
            listaLivros.append(item);
        });
        atualizarControlesPaginacao(
            paginacaoLivros,
            paginaAnteriorLivros,
            proximaPaginaLivros,
            paginaAtualLivros,
            pagina,
            true
        );
        return true;
    } catch (erro) {
        mostrarMensagemLivros(`Falha ao carregar livros: ${erro.message}`);
        return false;
    }
}

paginaAnteriorLivros.addEventListener("click", async () => {
    if (paginaLivros > 0) {
        paginaLivros--;
        await carregarLivros();
    }
});

proximaPaginaLivros.addEventListener("click", async () => {
    if (paginaLivros + 1 < totalPaginasLivros) {
        paginaLivros++;
        await carregarLivros();
    }
});

formBuscarLivros.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    termoBuscaLivros = campoBuscaLivros.value.trim();
    paginaLivros = 0;
    paginaLivrosInativos = 0;
    await carregarLivros();
    if (!listaLivrosInativos.hidden) {
        await carregarLivrosInativos();
    }
});

botaoLimparBuscaLivros.addEventListener("click", async () => {
    campoBuscaLivros.value = "";
    termoBuscaLivros = "";
    paginaLivros = 0;
    paginaLivrosInativos = 0;
    await carregarLivros();
    if (!listaLivrosInativos.hidden) {
        await carregarLivrosInativos();
    }
});

botaoLivrosInativos.addEventListener("click", async () => {
    listaLivrosInativos.hidden = !listaLivrosInativos.hidden;
    botaoLivrosInativos.textContent = listaLivrosInativos.hidden
        ? "Ver livros inativos"
        : "Ocultar livros inativos";

    if (!listaLivrosInativos.hidden) {
        await carregarLivrosInativos();
    } else {
        paginacaoLivrosInativos.hidden = true;
    }
});

async function carregarLivrosInativos() {
    listaLivrosInativos.replaceChildren();
    paginacaoLivrosInativos.hidden = true;
    paginaAnteriorLivrosInativos.disabled = true;
    proximaPaginaLivrosInativos.disabled = true;

    try {
        const parametros = new URLSearchParams({
            ativo: "false",
            page: String(paginaLivrosInativos),
            size: String(TAMANHO_PAGINA_LIVROS)
        });
        if (termoBuscaLivros) {
            parametros.set("q", termoBuscaLivros);
        }
        const resposta = await fetch(
            `/livros/pagina?${parametros}`
        );
        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const pagina = await resposta.json();
        if (pagina.totalPages > 0 && paginaLivrosInativos >= pagina.totalPages) {
            paginaLivrosInativos = pagina.totalPages - 1;
            return carregarLivrosInativos();
        }

        paginaLivrosInativos = pagina.totalPages === 0 ? 0 : pagina.number;
        totalPaginasLivrosInativos = pagina.totalPages;
        const livros = pagina.content;
        if (livros.length === 0) {
            adicionarMensagemListaVazia(listaLivrosInativos, "Nenhum livro inativo.");
            return true;
        }

        livros.forEach((livro) => {
            const item = document.createElement("li");
            item.append(document.createTextNode(`${livro.id} — ${livro.nome} `));

            const botaoReativar = document.createElement("button");
            botaoReativar.type = "button";
            botaoReativar.textContent = "Reativar livro";
            botaoReativar.addEventListener("click", () => {
                alterarSituacaoLivro(livro, true);
            });
            item.append(botaoReativar);
            listaLivrosInativos.append(item);
        });
        atualizarControlesPaginacao(
            paginacaoLivrosInativos,
            paginaAnteriorLivrosInativos,
            proximaPaginaLivrosInativos,
            paginaAtualLivrosInativos,
            pagina,
            !listaLivrosInativos.hidden
        );
        return true;
    } catch (erro) {
        mostrarMensagemLivros(`Falha ao carregar livros inativos: ${erro.message}`);
        return false;
    }
}

paginaAnteriorLivrosInativos.addEventListener("click", async () => {
    if (paginaLivrosInativos > 0) {
        paginaLivrosInativos--;
        await carregarLivrosInativos();
    }
});

proximaPaginaLivrosInativos.addEventListener("click", async () => {
    if (paginaLivrosInativos + 1 < totalPaginasLivrosInativos) {
        paginaLivrosInativos++;
        await carregarLivrosInativos();
    }
});

async function alterarSituacaoLivro(livro, ativar) {
    const acao = ativar ? "reativar" : "desativar";
    const participio = ativar ? "reativado" : "desativado";

    if (!window.confirm(`${ativar ? "Reativar" : "Desativar"} o livro "${livro.nome}"?`)) {
        return;
    }

    try {
        const operacao = ativar ? "ativacao" : "desativacao";
        const resposta = await fetch(`/livros/${livro.id}/${operacao}`, {
            method: "PATCH"
        });
        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const livrosAtivosCarregados = await carregarLivros();
        const inativosCarregados = listaLivrosInativos.hidden
            ? true
            : await carregarLivrosInativos();

        if (livrosAtivosCarregados && inativosCarregados) {
            mostrarMensagemLivros(`Livro ${participio} com sucesso.`);
        }
    } catch (erro) {
        mostrarMensagemLivros(`Falha ao ${acao} livro: ${erro.message}`);
    }
}

async function cadastrarExemplar(livroId, campoCodigo, listaExemplares) {
    const codigo = campoCodigo.value.trim();

    try {
        const url = `/livros/${livroId}/exemplares?codigoPatrimonio=${encodeURIComponent(codigo)}`;
        const resposta = await fetch(url, { method: "POST" });

        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        campoCodigo.value = "";
        await carregarExemplares(livroId, listaExemplares);
        mostrarMensagemLivros("Exemplar cadastrado com sucesso.");
    } catch (erro) {
        mostrarMensagemLivros(`Falha ao cadastrar exemplar: ${erro.message}`);
    }
}

async function carregarExemplares(livroId, lista) {
    lista.replaceChildren();

    try {
        const paginaSolicitada = paginasExemplaresAtivos.get(lista) ?? 0;
        const parametros = new URLSearchParams({
            page: String(paginaSolicitada),
            size: String(TAMANHO_PAGINA_EXEMPLARES)
        });
        const termo = termosExemplaresAtivos.get(lista) ?? "";
        if (termo) {
            parametros.set("q", termo);
        }
        const resposta = await fetch(
            `/livros/${livroId}/exemplares/resumo/pagina?${parametros}`
        );
        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const pagina = await resposta.json();
        if (pagina.totalPages > 0 && paginaSolicitada >= pagina.totalPages) {
            paginasExemplaresAtivos.set(lista, pagina.totalPages - 1);
            return carregarExemplares(livroId, lista);
        }
        paginasExemplaresAtivos.set(lista, pagina.totalPages === 0 ? 0 : pagina.number);
        const exemplares = pagina.content;

        adicionarBuscaExemplares(
            lista,
            termosExemplaresAtivos,
            paginasExemplaresAtivos,
            () => carregarExemplares(livroId, lista)
        );

        if (exemplares.length === 0) {
            adicionarMensagemListaVazia(lista, "Este livro não possui exemplares ativos.");
            return;
        }

        exemplares.forEach((exemplar) => {
            const item = document.createElement("li");
            const disponivel = exemplar.disponivel;
            item.append(document.createTextNode(
                `Exemplar ${exemplar.id} — patrimônio: ${exemplar.codigoPatrimonio} `
            ));
            const etiquetaDisponibilidade = document.createElement("span");
            etiquetaDisponibilidade.classList.add(
                "etiqueta-status",
                disponivel ? "etiqueta-disponivel" : "etiqueta-emprestado"
            );
            etiquetaDisponibilidade.textContent = disponivel
                ? "Disponível para empréstimo"
                : "Emprestado";

            const botaoDesativar = document.createElement("button");
            botaoDesativar.type = "button";
            botaoDesativar.classList.add("botao-perigo");
            botaoDesativar.textContent = "Desativar exemplar";
            botaoDesativar.disabled = !disponivel;
            if (!disponivel) {
                botaoDesativar.title =
                    "Não é possível desativar um exemplar emprestado.";
            } else {
                botaoDesativar.addEventListener("click", () => {
                    alterarSituacaoExemplar(
                        livroId,
                        exemplar.id,
                        false,
                        lista
                    );
                });
            }
            item.append(etiquetaDisponibilidade, botaoDesativar);
            lista.append(item);
        });
        adicionarControlesPaginacaoExemplares(
            lista,
            pagina,
            () => carregarExemplares(livroId, lista),
            paginasExemplaresAtivos
        );
    } catch (erro) {
        mostrarMensagemLivros(`Falha ao carregar exemplares: ${erro.message}`);
    }
}

async function carregarExemplaresInativos(livroId, listaInativos, listaAtivos) {
    listaInativos.replaceChildren();

    try {
        const paginaSolicitada = paginasExemplaresInativos.get(listaInativos) ?? 0;
        const parametros = new URLSearchParams({
            page: String(paginaSolicitada),
            size: String(TAMANHO_PAGINA_EXEMPLARES)
        });
        const termo = termosExemplaresInativos.get(listaInativos) ?? "";
        if (termo) {
            parametros.set("q", termo);
        }
        const resposta = await fetch(
            `/livros/${livroId}/exemplares/inativos/pagina?${parametros}`
        );
        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const pagina = await resposta.json();
        if (pagina.totalPages > 0 && paginaSolicitada >= pagina.totalPages) {
            paginasExemplaresInativos.set(listaInativos, pagina.totalPages - 1);
            return carregarExemplaresInativos(
                livroId,
                listaInativos,
                listaAtivos
            );
        }
        paginasExemplaresInativos.set(
            listaInativos,
            pagina.totalPages === 0 ? 0 : pagina.number
        );
        const exemplares = pagina.content;

        adicionarBuscaExemplares(
            listaInativos,
            termosExemplaresInativos,
            paginasExemplaresInativos,
            () => carregarExemplaresInativos(
                livroId,
                listaInativos,
                listaAtivos
            )
        );

        if (exemplares.length === 0) {
            adicionarMensagemListaVazia(listaInativos, "Nenhum exemplar inativo.");
            return;
        }

        exemplares.forEach((exemplar) => {
            const item = document.createElement("li");
            item.append(document.createTextNode(
                `Exemplar ${exemplar.id} — patrimônio: ${exemplar.codigoPatrimonio} `
            ));

            const botaoReativar = document.createElement("button");
            botaoReativar.type = "button";
            botaoReativar.textContent = "Reativar exemplar";
            botaoReativar.addEventListener("click", () => {
                alterarSituacaoExemplar(
                    livroId,
                    exemplar.id,
                    true,
                    listaAtivos,
                    listaInativos
                );
            });
            item.append(botaoReativar);
            listaInativos.append(item);
        });
        adicionarControlesPaginacaoExemplares(
            listaInativos,
            pagina,
            () => carregarExemplaresInativos(
                livroId,
                listaInativos,
                listaAtivos
            ),
            paginasExemplaresInativos
        );
    } catch (erro) {
        mostrarMensagemLivros(
            `Falha ao carregar exemplares inativos: ${erro.message}`
        );
    }
}

async function alterarSituacaoExemplar(
    livroId,
    exemplarId,
    ativar,
    listaAtivos,
    listaInativos
) {
    const acao = ativar ? "reativar" : "desativar";
    const acaoConcluida = ativar ? "reativado" : "desativado";
    if (!window.confirm(
        `${ativar ? "Reativar" : "Desativar"} o exemplar ${exemplarId}?`
    )) {
        return;
    }

    try {
        const operacao = ativar ? "ativacao" : "desativacao";
        const resposta = await fetch(
            `/livros/${livroId}/exemplares/${exemplarId}/${operacao}`,
            { method: "PATCH" }
        );
        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        await carregarExemplares(livroId, listaAtivos);
        if (listaInativos && !listaInativos.hidden) {
            await carregarExemplaresInativos(
                livroId,
                listaInativos,
                listaAtivos
            );
        }
        mostrarMensagemLivros(`Exemplar ${acaoConcluida} com sucesso.`);
    } catch (erro) {
        mostrarMensagemLivros(`Falha ao ${acao} exemplar: ${erro.message}`);
    }
}

function mostrarMensagemEmprestimos(texto) {
    atualizarMensagemStatus(mensagemEmprestimos, texto);
}

async function carregarExemplaresDisponiveisParaEmprestimo() {
    paginacaoExemplaresDisponiveis.hidden = true;
    paginaAnteriorExemplaresDisponiveis.disabled = true;
    proximaPaginaExemplaresDisponiveis.disabled = true;
    campoExemplarEmprestimo.replaceChildren();
    campoExemplarEmprestimo.add(
        new Option("Selecione um exemplar disponível", "")
    );

    try {
        const parametros = new URLSearchParams({
            page: String(paginaExemplaresDisponiveis),
            size: String(TAMANHO_PAGINA_EXEMPLARES_DISPONIVEIS)
        });
        if (termoBuscaExemplaresDisponiveis) {
            parametros.set("q", termoBuscaExemplaresDisponiveis);
        }
        const resposta = await fetch(
            `/livros/exemplares/disponiveis/pagina?${parametros}`
        );
        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const pagina = await resposta.json();
        if (pagina.totalPages > 0 &&
            paginaExemplaresDisponiveis >= pagina.totalPages) {
            paginaExemplaresDisponiveis = pagina.totalPages - 1;
            return carregarExemplaresDisponiveisParaEmprestimo();
        }

        paginaExemplaresDisponiveis =
            pagina.totalPages === 0 ? 0 : pagina.number;
        totalPaginasExemplaresDisponiveis = pagina.totalPages;
        pagina.content.forEach((exemplar) => {
            campoExemplarEmprestimo.add(new Option(
                `${exemplar.livroNome} — patrimônio ${exemplar.codigoPatrimonio}`,
                exemplar.id
            ));
        });

        atualizarControlesPaginacao(
            paginacaoExemplaresDisponiveis,
            paginaAnteriorExemplaresDisponiveis,
            proximaPaginaExemplaresDisponiveis,
            paginaAtualExemplaresDisponiveis,
            pagina,
            true
        );
        return true;
    } catch (erro) {
        mostrarMensagemEmprestimos(
            `Falha ao carregar exemplares disponíveis: ${erro.message}`
        );
        return false;
    }
}

paginaAnteriorExemplaresDisponiveis.addEventListener("click", async () => {
    if (paginaExemplaresDisponiveis > 0) {
        paginaExemplaresDisponiveis--;
        await carregarExemplaresDisponiveisParaEmprestimo();
    }
});

proximaPaginaExemplaresDisponiveis.addEventListener("click", async () => {
    if (paginaExemplaresDisponiveis + 1 <
        totalPaginasExemplaresDisponiveis) {
        paginaExemplaresDisponiveis++;
        await carregarExemplaresDisponiveisParaEmprestimo();
    }
});

formBuscarExemplaresDisponiveis.addEventListener("submit", (evento) => {
    evento.preventDefault();
    termoBuscaExemplaresDisponiveis =
        campoBuscaExemplaresDisponiveis.value.trim();
    paginaExemplaresDisponiveis = 0;
    carregarExemplaresDisponiveisParaEmprestimo();
});

botaoLimparBuscaExemplaresDisponiveis.addEventListener("click", () => {
    campoBuscaExemplaresDisponiveis.value = "";
    termoBuscaExemplaresDisponiveis = "";
    paginaExemplaresDisponiveis = 0;
    carregarExemplaresDisponiveisParaEmprestimo();
});

async function carregarEmprestimos(numeroPagina = 0, carregarOpcoes = true) {
    mensagemEmprestimos.hidden = true;
    listaEmprestimos.replaceChildren();

    try {
        const parametros = new URLSearchParams({
            page: String(numeroPagina),
            size: String(TAMANHO_PAGINA_EMPRESTIMOS_ATIVOS)
        });
        if (termoBuscaEmprestimosAtivos) {
            parametros.set("q", termoBuscaEmprestimosAtivos);
        }
        if (campoDataInicioAtivos.value) {
            parametros.set("dataInicio", campoDataInicioAtivos.value);
        }
        if (campoDataFimAtivos.value) {
            parametros.set("dataFim", campoDataFimAtivos.value);
        }
        const requisicoes = [
            fetch(`/emprestimos/ativos/pagina?${parametros}`)
        ];
        if (carregarOpcoes) {
            requisicoes.push(fetch("/usuarios"));
        }

        const respostas = await Promise.all(requisicoes);
        for (const resposta of respostas) {
            if (!resposta.ok) {
                throw new Error(await mensagemDeErroDaResposta(resposta));
            }
        }

        const [paginaEmprestimos, usuarios] = await Promise.all([
            respostas[0].json(),
            carregarOpcoes ? respostas[1].json() : Promise.resolve(null)
        ]);
        if (carregarOpcoes) {
            campoUsuarioEmprestimo.replaceChildren();
            campoUsuarioEmprestimo.add(new Option("Selecione um usuário", ""));
            usuarios.forEach((usuario) => {
                campoUsuarioEmprestimo.add(
                    new Option(`${usuario.nome} (ID ${usuario.id})`, usuario.id)
                );
            });
            await carregarExemplaresDisponiveisParaEmprestimo();
        }

        paginaEmprestimosAtivos = paginaEmprestimos.number;
        totalPaginasEmprestimosAtivos = paginaEmprestimos.totalPages;
        paginaAnteriorEmprestimosAtivos.disabled = paginaEmprestimos.first;
        proximaPaginaEmprestimosAtivos.disabled = paginaEmprestimos.last;
        paginacaoEmprestimosAtivos.hidden = paginaEmprestimos.totalPages <= 1;
        paginaAtualEmprestimosAtivos.textContent = paginaEmprestimos.totalPages === 0
            ? "Nenhuma página"
            : `Página ${paginaEmprestimos.number + 1} de ${paginaEmprestimos.totalPages} ` +
                `(${paginaEmprestimos.totalElements} empréstimos)`;
        const emprestimos = paginaEmprestimos.content;

        if (emprestimos.length === 0) {
            const texto = paginaEmprestimos.totalElements === 0
                ? "Nenhum empréstimo ativo."
                : "Não há mais empréstimos ativos nesta página.";
            adicionarMensagemListaVazia(listaEmprestimos, texto);
            return true;
        }

        emprestimos.forEach((emprestimo) => {
            const item = document.createElement("li");
            item.classList.add("emprestimo-lista-item");
            const diasAtraso = Number(emprestimo.diasDeAtraso) || 0;
            const situacaoPrazo = diasAtraso > 0
                ? `Atrasado há ${diasAtraso} dia(s)`
                : `Devolução prevista: ${emprestimo.dataPrevistaDevolucao}`;
            const dados = document.createElement("div");
            dados.classList.add("emprestimo-dados");
            dados.append(document.createTextNode(
                `Empréstimo ${emprestimo.id} — ${emprestimo.exemplar.livro.nome}, ` +
                `patrimônio ${emprestimo.exemplar.codigoPatrimonio}; ` +
                `${emprestimo.usuario.nome}; `
            ));
            const etiquetaPrazo = document.createElement("span");
            etiquetaPrazo.classList.add(
                "etiqueta-status",
                diasAtraso > 0 ? "etiqueta-atrasado" : "etiqueta-no-prazo"
            );
            etiquetaPrazo.textContent = situacaoPrazo;
            dados.append(etiquetaPrazo);

            const acoes = document.createElement("div");
            acoes.classList.add("emprestimo-acoes");

            const botaoDevolver = document.createElement("button");
            botaoDevolver.type = "button";
            botaoDevolver.textContent = "Registrar devolução";
            botaoDevolver.addEventListener("click", () => {
                abrirConfirmacaoEmprestimo(
                    "devolucao",
                    emprestimo.id,
                    `${emprestimo.exemplar.livro.nome} — patrimônio ` +
                    `${emprestimo.exemplar.codigoPatrimonio}`
                );
            });

            const botaoRenovar = document.createElement("button");
            botaoRenovar.type = "button";
            botaoRenovar.textContent = "Renovar empréstimo";
            const [diaPrevisto, mesPrevisto, anoPrevisto] =
                emprestimo.dataPrevistaDevolucao.split("/");
            const hoje = new Date();
            const dataPrevista = new Date(
                Number(anoPrevisto),
                Number(mesPrevisto) - 1,
                Number(diaPrevisto)
            );
            const venceHoje =
                dataPrevista.getFullYear() === hoje.getFullYear() &&
                dataPrevista.getMonth() === hoje.getMonth() &&
                dataPrevista.getDate() === hoje.getDate();
            botaoRenovar.disabled = !venceHoje;
            if (venceHoje) {
                botaoRenovar.addEventListener("click", () => {
                    abrirConfirmacaoEmprestimo(
                        "renovacao",
                        emprestimo.id,
                        `${emprestimo.exemplar.livro.nome} — patrimônio ` +
                        `${emprestimo.exemplar.codigoPatrimonio}`
                    );
                });
            } else {
                botaoRenovar.title =
                    "A renovação só pode ser feita na data prevista para devolução.";
            }

            acoes.append(botaoDevolver, botaoRenovar);
            item.append(dados, acoes);
            listaEmprestimos.append(item);
        });
        return true;
    } catch (erro) {
        mostrarMensagemEmprestimos(
            `Falha ao carregar empréstimos: ${erro.message}`
        );
        return false;
    }
}

paginaAnteriorEmprestimosAtivos.addEventListener("click", () => {
    if (paginaEmprestimosAtivos > 0) {
        carregarEmprestimos(paginaEmprestimosAtivos - 1, false);
    }
});

proximaPaginaEmprestimosAtivos.addEventListener("click", () => {
    if (paginaEmprestimosAtivos + 1 < totalPaginasEmprestimosAtivos) {
        carregarEmprestimos(paginaEmprestimosAtivos + 1, false);
    }
});

formBuscarEmprestimosAtivos.addEventListener("submit", (evento) => {
    evento.preventDefault();
    termoBuscaEmprestimosAtivos =
        campoBuscaEmprestimosAtivos.value.trim();
    paginaEmprestimosAtivos = 0;
    if (validarPeriodoEmprestimosAtivos()) {
        carregarEmprestimos(0, false);
    }
});

botaoLimparBuscaEmprestimosAtivos.addEventListener("click", () => {
    campoBuscaEmprestimosAtivos.value = "";
    termoBuscaEmprestimosAtivos = "";
    campoDataInicioAtivos.value = "";
    campoDataFimAtivos.value = "";
    paginaEmprestimosAtivos = 0;
    carregarEmprestimos(0, false);
});

function validarPeriodoEmprestimosAtivos() {
    const inicio = campoDataInicioAtivos.value;
    const fim = campoDataFimAtivos.value;
    if (inicio && fim && inicio > fim) {
        mostrarMensagemEmprestimos(
            "A data inicial não pode ser posterior à data final."
        );
        return false;
    }
    return true;
}

campoDataInicioAtivos.addEventListener("change", () => {
    paginaEmprestimosAtivos = 0;
    if (validarPeriodoEmprestimosAtivos()) {
        carregarEmprestimos(0, false);
    }
});

campoDataFimAtivos.addEventListener("change", () => {
    paginaEmprestimosAtivos = 0;
    if (validarPeriodoEmprestimosAtivos()) {
        carregarEmprestimos(0, false);
    }
});

formEmprestimo.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    mensagemEmprestimos.hidden = true;

    const parametros = new URLSearchParams({
        usuarioId: campoUsuarioEmprestimo.value,
        exemplarId: campoExemplarEmprestimo.value
    });

    try {
        const resposta = await fetch(`/emprestimos?${parametros}`, {
            method: "POST"
        });

        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        formEmprestimo.reset();
        if (await carregarEmprestimos()) {
            mostrarMensagemEmprestimos("Empréstimo registrado com sucesso.");
        }
    } catch (erro) {
        mostrarMensagemEmprestimos(
            `Falha ao registrar empréstimo: ${erro.message}`
        );
    }
});

async function devolverEmprestimo(emprestimoId) {
    try {
        const resposta = await fetch(
            `/emprestimos/${emprestimoId}/devolucao`,
            { method: "POST" }
        );

        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        if (await carregarEmprestimos()) {
            mostrarMensagemEmprestimos("Devolução registrada com sucesso.");
        }
    } catch (erro) {
        mostrarMensagemEmprestimos(
            `Falha ao registrar devolução: ${erro.message}`
        );
    }
}

async function renovarEmprestimo(emprestimoId) {
    try {
        const resposta = await fetch(
            `/emprestimos/${emprestimoId}/renovacao`,
            { method: "POST" }
        );

        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        if (await carregarEmprestimos()) {
            mostrarMensagemEmprestimos("Empréstimo renovado com sucesso.");
        }
    } catch (erro) {
        mostrarMensagemEmprestimos(
            `Falha ao renovar empréstimo: ${erro.message}`
        );
    }
}

function abrirConfirmacaoEmprestimo(tipo, emprestimoId, descricao) {
    acaoEmprestimoPendente = { tipo, emprestimoId };
    const devolucao = tipo === "devolucao";

    tituloConfirmacaoEmprestimo.textContent = devolucao
        ? "Registrar devolução"
        : "Renovar empréstimo";
    descricaoConfirmacaoEmprestimo.textContent =
        `${descricao}. Deseja confirmar esta ação?`;
    iconeConfirmacaoEmprestimo.textContent = devolucao ? "↓" : "↻";
    iconeConfirmacaoEmprestimo.classList.toggle("perigo", devolucao);
    botaoExecutarConfirmacaoEmprestimo.textContent = devolucao
        ? "Confirmar devolução"
        : "Confirmar renovação";

    dialogoConfirmacaoEmprestimo.showModal();
}

botaoCancelarConfirmacaoEmprestimo.addEventListener("click", () => {
    acaoEmprestimoPendente = null;
    dialogoConfirmacaoEmprestimo.close();
});

botaoExecutarConfirmacaoEmprestimo.addEventListener("click", async () => {
    if (!acaoEmprestimoPendente) {
        return;
    }

    const acao = acaoEmprestimoPendente;
    acaoEmprestimoPendente = null;
    botaoExecutarConfirmacaoEmprestimo.disabled = true;
    dialogoConfirmacaoEmprestimo.close();

    if (acao.tipo === "devolucao-atrasado") {
        await devolverEmprestimoAtrasado(acao.emprestimo);
    } else if (acao.tipo === "devolucao") {
        await devolverEmprestimo(acao.emprestimoId);
    } else {
        await renovarEmprestimo(acao.emprestimoId);
    }

    botaoExecutarConfirmacaoEmprestimo.disabled = false;
});

dialogoConfirmacaoEmprestimo.addEventListener("close", () => {
    acaoEmprestimoPendente = null;
    botaoExecutarConfirmacaoEmprestimo.disabled = false;
});

botaoHistoricoEmprestimos.addEventListener("click", async () => {
    listaHistoricoEmprestimos.hidden = !listaHistoricoEmprestimos.hidden;
    controlesPaginacaoHistorico.hidden = listaHistoricoEmprestimos.hidden;
    botaoHistoricoEmprestimos.textContent = listaHistoricoEmprestimos.hidden
        ? "Consultar histórico"
        : "Ocultar histórico";

    if (!listaHistoricoEmprestimos.hidden) {
        await carregarHistoricoEmprestimos();
    }
});

filtroHistoricoEmprestimos.addEventListener("change", () => {
    paginaHistorico = 0;
    carregarHistoricoEmprestimos();
});
filtroSituacaoEmprestimos.addEventListener("change", () => {
    paginaHistorico = 0;
    carregarHistoricoEmprestimos();
});
campoDataInicioHistorico.addEventListener("change", () => {
    paginaHistorico = 0;
    if (validarPeriodoHistorico()) {
        carregarHistoricoEmprestimos();
    }
});
campoDataFimHistorico.addEventListener("change", () => {
    paginaHistorico = 0;
    if (validarPeriodoHistorico()) {
        carregarHistoricoEmprestimos();
    }
});
function validarPeriodoHistorico() {
    const inicio = campoDataInicioHistorico.value;
    const fim = campoDataFimHistorico.value;
    if (inicio && fim && inicio > fim) {
        atualizarMensagemStatus(
            mensagemEmprestimos,
            "A data inicial não pode ser posterior à data final."
        );
        return false;
    }
    atualizarMensagemStatus(mensagemEmprestimos, "");
    return true;
}
formBuscarHistoricoEmprestimos.addEventListener("submit", (evento) => {
    evento.preventDefault();
    termoBuscaHistoricoEmprestimos =
        campoBuscaHistoricoEmprestimos.value.trim();
    paginaHistorico = 0;
    if (validarPeriodoHistorico()) {
        carregarHistoricoEmprestimos();
    }
});
botaoLimparBuscaHistoricoEmprestimos.addEventListener("click", () => {
    campoBuscaHistoricoEmprestimos.value = "";
    termoBuscaHistoricoEmprestimos = "";
    campoDataInicioHistorico.value = "";
    campoDataFimHistorico.value = "";
    paginaHistorico = 0;
    carregarHistoricoEmprestimos();
});
botaoPaginaAnteriorHistorico.addEventListener("click", () => {
    if (paginaHistorico > 0) {
        paginaHistorico -= 1;
        carregarHistoricoEmprestimos();
    }
});
botaoProximaPaginaHistorico.addEventListener("click", () => {
    if (paginaHistorico + 1 < totalPaginasHistorico) {
        paginaHistorico += 1;
        carregarHistoricoEmprestimos();
    }
});

async function carregarHistoricoEmprestimos() {
    listaHistoricoEmprestimos.replaceChildren();

    try {
        if (!filtrosHistoricoCarregados) {
            const [respostaUsuarios, respostaUsuariosInativos] = await Promise.all([
                fetch("/usuarios"),
                fetch("/usuarios/inativos")
            ]);
            for (const resposta of [respostaUsuarios, respostaUsuariosInativos]) {
                if (!resposta.ok) {
                    throw new Error(await mensagemDeErroDaResposta(resposta));
                }
            }

            const [usuarios, usuariosInativos] = await Promise.all([
                respostaUsuarios.json(),
                respostaUsuariosInativos.json()
            ]);
            [...usuarios, ...usuariosInativos]
                .sort((usuarioA, usuarioB) =>
                    usuarioA.nome.localeCompare(usuarioB.nome, "pt-BR")
                )
                .forEach((usuario) => {
                    filtroHistoricoEmprestimos.add(new Option(
                        `${usuario.nome} (ID ${usuario.id})`,
                        usuario.id
                    ));
                });
            filtroHistoricoEmprestimos.disabled = usuarios.length +
                usuariosInativos.length === 0;
            filtroSituacaoEmprestimos.disabled = false;
            filtrosHistoricoCarregados = true;
        }

        const parametros = new URLSearchParams({
            page: String(paginaHistorico),
            size: String(TAMANHO_PAGINA_HISTORICO)
        });
        if (filtroHistoricoEmprestimos.value) {
            parametros.set("usuarioId", filtroHistoricoEmprestimos.value);
        }
        if (filtroSituacaoEmprestimos.value) {
            parametros.set("situacao", filtroSituacaoEmprestimos.value);
        }
        if (termoBuscaHistoricoEmprestimos) {
            parametros.set("q", termoBuscaHistoricoEmprestimos);
        }
        if (campoDataInicioHistorico.value) {
            parametros.set("dataInicio", campoDataInicioHistorico.value);
        }
        if (campoDataFimHistorico.value) {
            parametros.set("dataFim", campoDataFimHistorico.value);
        }
        const resposta = await fetch(`/emprestimos/historico?${parametros}`);
        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const pagina = await resposta.json();
        historicoEmprestimos = pagina.content;
        paginaHistorico = pagina.number;
        totalPaginasHistorico = pagina.totalPages;
        totalEmprestimosHistorico = pagina.totalElements;
        botaoPaginaAnteriorHistorico.disabled = pagina.first;
        botaoProximaPaginaHistorico.disabled = pagina.last;
        paginaAtualHistorico.textContent = totalPaginasHistorico === 0
            ? "Nenhuma página"
            : `Página ${pagina.number + 1} de ${totalPaginasHistorico} ` +
                `(${totalEmprestimosHistorico} empréstimos)`;
        renderizarHistoricoEmprestimos();
    } catch (erro) {
        mostrarMensagemEmprestimos(
            `Falha ao carregar histórico de empréstimos: ${erro.message}`
        );
    }
}

function renderizarHistoricoEmprestimos() {
    listaHistoricoEmprestimos.replaceChildren();

    if (historicoEmprestimos.length === 0) {
        const texto = totalEmprestimosHistorico === 0 &&
            !filtroHistoricoEmprestimos.value &&
            !filtroSituacaoEmprestimos.value &&
            !termoBuscaHistoricoEmprestimos
            ? "Nenhum empréstimo registrado."
            : "Nenhum empréstimo corresponde aos filtros selecionados.";
        adicionarMensagemListaVazia(listaHistoricoEmprestimos, texto);
        return;
    }

    const situacoes = {
        ATIVO: "Ativo",
        DEVOLVIDO: "Devolvido",
        RENOVADO: "Renovado"
    };

    historicoEmprestimos.forEach((emprestimo) => {
        const item = document.createElement("li");
        const situacao = situacoes[emprestimo.situacao] ||
            emprestimo.situacao;
        const dataDevolucao = emprestimo.dataDevolucao || "Não devolvido";
        item.textContent =
            `Empréstimo ${emprestimo.id} — ${emprestimo.usuario.nome}; ` +
            `${emprestimo.exemplar.livro.nome} (patrimônio ` +
            `${emprestimo.exemplar.codigoPatrimonio}); situação: ${situacao}; ` +
            `emprestado em ${emprestimo.dataEmprestimo}; devolução prevista ` +
            `${emprestimo.dataPrevistaDevolucao}; devolvido em ${dataDevolucao}; ` +
            `multa atual: ${formatarMoeda(emprestimo.multa)}`;
        listaHistoricoEmprestimos.append(item);
    });
}

function mostrarMensagemMultas(texto) {
    atualizarMensagemStatus(mensagemMultas, texto);
}

function formatarMoeda(valor) {
    return new Intl.NumberFormat("pt-BR", {
        style: "currency",
        currency: "BRL"
    }).format(Number(valor));
}

async function carregarUsuariosParaMultas() {
    mensagemMultas.hidden = true;
    await carregarEmprestimosAtrasados();

    try {
        const resposta = await fetch("/usuarios");
        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const usuarios = await resposta.json();
        campoUsuarioMultas.replaceChildren();
        campoUsuarioMultas.add(new Option("Selecione um usuário", ""));
        usuarios.forEach((usuario) => {
            campoUsuarioMultas.add(
                new Option(`${usuario.nome} (ID ${usuario.id})`, usuario.id)
            );
        });

        if (usuarios.length === 0) {
            saldoMultas.textContent = "Não há usuários ativos cadastrados.";
            listaMultas.replaceChildren();
            listaPagamentos.replaceChildren();
        }
    } catch (erro) {
        mostrarMensagemMultas(`Falha ao carregar usuários: ${erro.message}`);
    }
}

paginaAnteriorAtrasados.addEventListener("click", () => {
    if (paginaAtrasados > 0) {
        carregarEmprestimosAtrasados(paginaAtrasados - 1);
    }
});

proximaPaginaAtrasados.addEventListener("click", () => {
    if (paginaAtrasados + 1 < totalPaginasAtrasados) {
        carregarEmprestimosAtrasados(paginaAtrasados + 1);
    }
});

formBuscarAtrasados.addEventListener("submit", (evento) => {
    evento.preventDefault();
    termoBuscaAtrasados = campoBuscaAtrasados.value.trim();
    paginaAtrasados = 0;
    if (validarPeriodoAtrasados()) {
        carregarEmprestimosAtrasados(0);
    }
});

botaoLimparBuscaAtrasados.addEventListener("click", () => {
    campoBuscaAtrasados.value = "";
    termoBuscaAtrasados = "";
    campoDataPrevistaInicioAtrasados.value = "";
    campoDataPrevistaFimAtrasados.value = "";
    paginaAtrasados = 0;
    carregarEmprestimosAtrasados(0);
});

function validarPeriodoAtrasados() {
    const inicio = campoDataPrevistaInicioAtrasados.value;
    const fim = campoDataPrevistaFimAtrasados.value;
    if (inicio && fim && inicio > fim) {
        mostrarMensagemMultas(
            "A data inicial não pode ser posterior à data final."
        );
        return false;
    }
    return true;
}

campoDataPrevistaInicioAtrasados.addEventListener("change", () => {
    paginaAtrasados = 0;
    if (validarPeriodoAtrasados()) {
        carregarEmprestimosAtrasados(0);
    }
});

campoDataPrevistaFimAtrasados.addEventListener("change", () => {
    paginaAtrasados = 0;
    if (validarPeriodoAtrasados()) {
        carregarEmprestimosAtrasados(0);
    }
});

async function carregarEmprestimosAtrasados(numeroPagina = 0) {
    listaEmprestimosAtrasados.replaceChildren();

    try {
        const parametros = new URLSearchParams({
            page: String(numeroPagina),
            size: String(TAMANHO_PAGINA_ATRASADOS)
        });
        if (termoBuscaAtrasados) {
            parametros.set("q", termoBuscaAtrasados);
        }
        if (campoDataPrevistaInicioAtrasados.value) {
            parametros.set(
                "dataPrevistaInicio",
                campoDataPrevistaInicioAtrasados.value
            );
        }
        if (campoDataPrevistaFimAtrasados.value) {
            parametros.set(
                "dataPrevistaFim",
                campoDataPrevistaFimAtrasados.value
            );
        }
        const resposta = await fetch(`/emprestimos/atrasados/pagina?${parametros}`);
        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const pagina = await resposta.json();
        paginaAtrasados = pagina.number;
        totalPaginasAtrasados = pagina.totalPages;
        paginaAnteriorAtrasados.disabled = pagina.first;
        proximaPaginaAtrasados.disabled = pagina.last;
        paginacaoAtrasados.hidden = pagina.totalPages <= 1;
        paginaAtualAtrasados.textContent = pagina.totalPages === 0
            ? "Nenhuma página"
            : `Página ${pagina.number + 1} de ${pagina.totalPages} ` +
                `(${pagina.totalElements} empréstimos)`;

        const emprestimos = pagina.content;
        if (emprestimos.length === 0) {
            adicionarMensagemListaVazia(
                listaEmprestimosAtrasados,
                "Nenhum empréstimo atrasado."
            );
            return true;
        }

        emprestimos.forEach((emprestimo) => {
            const item = document.createElement("li");
            item.append(document.createTextNode(
                `${emprestimo.usuario.nome} — ${emprestimo.exemplar.livro.nome} ` +
                `(patrimônio ${emprestimo.exemplar.codigoPatrimonio}); ` +
                `devolução prevista: ${emprestimo.dataPrevistaDevolucao}; ` +
                `multa atual: ` +
                `${formatarMoeda(emprestimo.multa)} `
            ));
            const etiquetaAtraso = document.createElement("span");
            etiquetaAtraso.classList.add("etiqueta-status", "etiqueta-atrasado");
            etiquetaAtraso.textContent =
                `${emprestimo.diasDeAtraso} dia(s) de atraso`;

            const botaoDevolver = document.createElement("button");
            botaoDevolver.type = "button";
            botaoDevolver.textContent = "Registrar devolução";
            botaoDevolver.addEventListener("click", () => {
                abrirConfirmacaoDevolucaoAtrasado(emprestimo);
            });
            item.append(etiquetaAtraso, " ", botaoDevolver);
            listaEmprestimosAtrasados.append(item);
        });
        return true;
    } catch (erro) {
        mostrarMensagemMultas(
            `Falha ao carregar empréstimos atrasados: ${erro.message}`
        );
        return false;
    }
}

function abrirConfirmacaoDevolucaoAtrasado(emprestimo) {
    acaoEmprestimoPendente = {
        tipo: "devolucao-atrasado",
        emprestimo
    };

    tituloConfirmacaoEmprestimo.textContent = "Registrar devolução";
    descricaoConfirmacaoEmprestimo.textContent =
        `O empréstimo ${emprestimo.id} de ${emprestimo.usuario.nome} — ` +
        `${emprestimo.exemplar.livro.nome}, patrimônio ` +
        `${emprestimo.exemplar.codigoPatrimonio} — está atrasado há ` +
        `${emprestimo.diasDeAtraso} dia(s). Deseja confirmar a devolução?`;
    iconeConfirmacaoEmprestimo.textContent = "↓";
    iconeConfirmacaoEmprestimo.classList.add("perigo");
    botaoExecutarConfirmacaoEmprestimo.textContent = "Confirmar devolução";
    dialogoConfirmacaoEmprestimo.showModal();
}

async function devolverEmprestimoAtrasado(emprestimo) {
    mensagemMultas.hidden = true;

    try {
        const resposta = await fetch(
            `/emprestimos/${emprestimo.id}/devolucao`,
            { method: "POST" }
        );
        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const [atrasosAtualizados, emprestimosAtualizados, multasAtualizadas] =
            await Promise.all([
                carregarEmprestimosAtrasados(),
                carregarEmprestimos(),
                carregarMultasDoUsuario()
            ]);
        if (atrasosAtualizados && emprestimosAtualizados && multasAtualizadas) {
            mostrarMensagemMultas("Devolução registrada com sucesso.");
        }
    } catch (erro) {
        mostrarMensagemMultas(
            `Falha ao registrar devolução: ${erro.message}`
        );
    }
}

campoUsuarioMultas.addEventListener("change", () => {
    paginaPagamentos = 0;
    termoBuscaPagamentos = "";
    campoBuscaPagamentos.value = "";
    campoDataInicioPagamentos.value = "";
    campoDataFimPagamentos.value = "";
    carregarMultasDoUsuario();
});

formBuscarPagamentos.addEventListener("submit", (evento) => {
    evento.preventDefault();
    termoBuscaPagamentos = campoBuscaPagamentos.value.trim();
    paginaPagamentos = 0;
    carregarPaginaPagamentos(0).catch((erro) => {
        mostrarMensagemMultas(
            `Falha ao consultar pagamentos: ${erro.message}`
        );
    });
});

botaoLimparBuscaPagamentos.addEventListener("click", () => {
    campoBuscaPagamentos.value = "";
    termoBuscaPagamentos = "";
    campoDataInicioPagamentos.value = "";
    campoDataFimPagamentos.value = "";
    paginaPagamentos = 0;
    carregarPaginaPagamentos(0).catch((erro) => {
        mostrarMensagemMultas(
            `Falha ao consultar pagamentos: ${erro.message}`
        );
    });
});

function validarPeriodoPagamentos() {
    const inicio = campoDataInicioPagamentos.value;
    const fim = campoDataFimPagamentos.value;
    if (inicio && fim && inicio > fim) {
        mostrarMensagemMultas(
            "A data inicial não pode ser posterior à data final."
        );
        return false;
    }
    return true;
}

campoDataInicioPagamentos.addEventListener("change", () => {
    paginaPagamentos = 0;
    if (validarPeriodoPagamentos()) {
        carregarPaginaPagamentos(0).catch((erro) => {
            mostrarMensagemMultas(
                `Falha ao consultar pagamentos: ${erro.message}`
            );
        });
    }
});

campoDataFimPagamentos.addEventListener("change", () => {
    paginaPagamentos = 0;
    if (validarPeriodoPagamentos()) {
        carregarPaginaPagamentos(0).catch((erro) => {
            mostrarMensagemMultas(
                `Falha ao consultar pagamentos: ${erro.message}`
            );
        });
    }
});

paginaAnteriorPagamentos.addEventListener("click", () => {
    if (paginaPagamentos > 0) {
        carregarPaginaPagamentos(paginaPagamentos - 1).catch((erro) => {
            mostrarMensagemMultas(
                `Falha ao consultar pagamentos: ${erro.message}`
            );
        });
    }
});

proximaPaginaPagamentos.addEventListener("click", () => {
    if (paginaPagamentos + 1 < totalPaginasPagamentos) {
        carregarPaginaPagamentos(paginaPagamentos + 1).catch((erro) => {
            mostrarMensagemMultas(
                `Falha ao consultar pagamentos: ${erro.message}`
            );
        });
    }
});

async function carregarMultasDoUsuario() {
    const usuarioId = campoUsuarioMultas.value;
    listaMultas.replaceChildren();
    listaPagamentos.replaceChildren();
    paginacaoPagamentos.hidden = true;
    saldoMultas.textContent = "";
    mensagemMultas.hidden = true;

    if (!usuarioId) {
        return true;
    }

    try {
        const [respostaResumo, pagamentosCarregados] =
            await Promise.all([
                fetch(`/usuarios/${usuarioId}/multas/resumo`),
                carregarPaginaPagamentos(0)
            ]);

        if (!respostaResumo.ok) {
            throw new Error(await mensagemDeErroDaResposta(respostaResumo));
        }

        if (!pagamentosCarregados) {
            return false;
        }

        const resumo = await respostaResumo.json();
        saldoMultas.textContent =
            `Saldo total de multas pendentes: ${formatarMoeda(resumo.saldoTotal)}`;
        const multasPendentes = resumo.saldosPorEmprestimo.filter(
            ({ saldo }) => Number(saldo) > 0
        );
        if (multasPendentes.length === 0) {
            adicionarMensagemListaVazia(
                listaMultas,
                "Este usuário não possui multas pendentes."
            );
        }

        multasPendentes.forEach((multa) => {
            const item = document.createElement("li");
            item.append(document.createTextNode(
                `Empréstimo ${multa.emprestimoId} — ${multa.livroNome}; ` +
                `patrimônio ${multa.codigoPatrimonio}; ` +
                `multa pendente: ${formatarMoeda(multa.saldo)} `
            ));

            const formulario = document.createElement("form");
            const rotuloValor = document.createElement("label");
            const campoValor = document.createElement("input");
            const rotuloData = document.createElement("label");
            const campoData = document.createElement("input");
            const botaoPagar = document.createElement("button");

            rotuloValor.textContent = "Valor do pagamento";
            campoValor.type = "number";
            campoValor.min = "0.01";
            campoValor.max = Number(multa.saldo).toFixed(2);
            campoValor.step = "0.01";
            campoValor.required = true;

            rotuloData.textContent = "Data do pagamento";
            campoData.type = "date";
            campoData.max = new Date(
                Date.now() - new Date().getTimezoneOffset() * 60000
            ).toISOString().slice(0, 10);
            campoData.value = campoData.max;
            campoData.required = true;

            botaoPagar.type = "submit";
            botaoPagar.textContent = "Registrar pagamento";
            formulario.append(
                rotuloValor,
                campoValor,
                rotuloData,
                campoData,
                botaoPagar
            );
            formulario.addEventListener("submit", (evento) => {
                evento.preventDefault();
                registrarPagamentoMulta(
                    multa.emprestimoId,
                    campoValor.value,
                    campoData.value
                );
            });

            const botaoHistoricoPagamento = document.createElement("button");
            botaoHistoricoPagamento.type = "button";
            botaoHistoricoPagamento.textContent =
                "Ver pagamentos deste empréstimo";

            const listaHistoricoPagamento =
                document.createElement("ul");
            const paginacaoHistoricoPagamento =
                document.createElement("div");
            paginacaoHistoricoPagamento.classList.add(
                "paginacao-pagamentos-emprestimo"
            );
            paginacaoHistoricoPagamento.hidden = true;

            botaoHistoricoPagamento.addEventListener("click", () => {
                if (listaHistoricoPagamento.hidden) {
                    listaHistoricoPagamento.hidden = false;
                    paginacaoHistoricoPagamento.hidden = false;
                    botaoHistoricoPagamento.textContent =
                        "Ocultar pagamentos deste empréstimo";
                    historicosPagamentosAbertos.add(multa.emprestimoId);
                    carregarPagamentosPorEmprestimo(
                        multa.emprestimoId,
                        listaHistoricoPagamento,
                        paginacaoHistoricoPagamento
                    );
                } else {
                    listaHistoricoPagamento.hidden = true;
                    paginacaoHistoricoPagamento.hidden = true;
                    botaoHistoricoPagamento.textContent =
                        "Ver pagamentos deste empréstimo";
                    historicosPagamentosAbertos.delete(multa.emprestimoId);
                }
            });

            listaHistoricoPagamento.hidden = true;
            item.append(
                formulario,
                botaoHistoricoPagamento,
                listaHistoricoPagamento,
                paginacaoHistoricoPagamento
            );
            listaMultas.append(item);

            if (historicosPagamentosAbertos.has(multa.emprestimoId)) {
                listaHistoricoPagamento.hidden = false;
                paginacaoHistoricoPagamento.hidden = false;
                botaoHistoricoPagamento.textContent =
                    "Ocultar pagamentos deste empréstimo";
                carregarPagamentosPorEmprestimo(
                    multa.emprestimoId,
                    listaHistoricoPagamento,
                    paginacaoHistoricoPagamento
                );
            }
        });

        return true;
    } catch (erro) {
        mostrarMensagemMultas(`Falha ao consultar multas: ${erro.message}`);
        return false;
    }
}

async function carregarPagamentosPorEmprestimo(
    emprestimoId,
    lista,
    paginacao
) {
    lista.replaceChildren();
    paginacao.replaceChildren();
    const numeroPagina =
        paginasPagamentosPorEmprestimo.get(emprestimoId) ?? 0;
    const periodo =
        periodosPagamentosPorEmprestimo.get(emprestimoId) ?? {
            dataInicio: "",
            dataFim: ""
        };

    try {
        const parametros = new URLSearchParams({
            page: String(numeroPagina),
            size: "5"
        });
        if (periodo.dataInicio) {
            parametros.set("dataInicio", periodo.dataInicio);
        }
        if (periodo.dataFim) {
            parametros.set("dataFim", periodo.dataFim);
        }
        const resposta = await fetch(
            `/emprestimos/${emprestimoId}/pagamentos/pagina?${parametros}`
        );
        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const pagina = await resposta.json();
        if (pagina.totalPages > 0 && numeroPagina >= pagina.totalPages) {
            paginasPagamentosPorEmprestimo.set(
                emprestimoId,
                pagina.totalPages - 1
            );
            return carregarPagamentosPorEmprestimo(
                emprestimoId,
                lista,
                paginacao
            );
        }

        paginasPagamentosPorEmprestimo.set(
            emprestimoId,
            pagina.totalPages === 0 ? 0 : pagina.number
        );

        const formularioPeriodo = document.createElement("form");
        formularioPeriodo.classList.add("periodo-pagamentos-emprestimo");

        const rotuloInicio = document.createElement("label");
        rotuloInicio.textContent = "Pago de";
        const campoInicio = document.createElement("input");
        campoInicio.type = "date";
        campoInicio.value = periodo.dataInicio;

        const rotuloFim = document.createElement("label");
        rotuloFim.textContent = "Pago até";
        const campoFim = document.createElement("input");
        campoFim.type = "date";
        campoFim.value = periodo.dataFim;

        const aplicar = document.createElement("button");
        aplicar.type = "submit";
        aplicar.textContent = "Aplicar período";

        const limpar = document.createElement("button");
        limpar.type = "button";
        limpar.textContent = "Limpar período";

        formularioPeriodo.append(
            rotuloInicio,
            campoInicio,
            rotuloFim,
            campoFim,
            aplicar,
            limpar
        );
        paginacao.append(formularioPeriodo);

        formularioPeriodo.addEventListener("submit", (evento) => {
            evento.preventDefault();
            if (campoInicio.value && campoFim.value &&
                campoInicio.value > campoFim.value) {
                mostrarMensagemMultas(
                    "A data inicial não pode ser posterior à data final."
                );
                return;
            }
            periodosPagamentosPorEmprestimo.set(emprestimoId, {
                dataInicio: campoInicio.value,
                dataFim: campoFim.value
            });
            paginasPagamentosPorEmprestimo.set(emprestimoId, 0);
            carregarPagamentosPorEmprestimo(
                emprestimoId,
                lista,
                paginacao
            );
        });

        limpar.addEventListener("click", () => {
            campoInicio.value = "";
            campoFim.value = "";
            periodosPagamentosPorEmprestimo.set(emprestimoId, {
                dataInicio: "",
                dataFim: ""
            });
            paginasPagamentosPorEmprestimo.set(emprestimoId, 0);
            carregarPagamentosPorEmprestimo(
                emprestimoId,
                lista,
                paginacao
            );
        });

        if (pagina.content.length === 0) {
            adicionarMensagemListaVazia(
                lista,
                "Nenhum pagamento registrado neste empréstimo."
            );
            paginacao.hidden = false;
            return true;
        }

        pagina.content.forEach((pagamento) => {
            const item = document.createElement("li");
            item.textContent =
                `${pagamento.dataPagamento} — ` +
                `${formatarMoeda(pagamento.valor)} — ` +
                `${pagamento.livroNome}; patrimônio ` +
                `${pagamento.codigoPatrimonio}`;
            lista.append(item);
        });

        paginacao.hidden = false;

        const anterior = document.createElement("button");
        anterior.type = "button";
        anterior.textContent = "Anterior";
        anterior.disabled = pagina.first;
        anterior.addEventListener("click", () => {
            const atual =
                paginasPagamentosPorEmprestimo.get(emprestimoId) ?? 0;
            if (atual > 0) {
                paginasPagamentosPorEmprestimo.set(
                    emprestimoId,
                    atual - 1
                );
                carregarPagamentosPorEmprestimo(
                    emprestimoId,
                    lista,
                    paginacao
                );
            }
        });

        const indicador = document.createElement("span");
        indicador.textContent =
            `Página ${pagina.number + 1} de ${pagina.totalPages}`;

        const proxima = document.createElement("button");
        proxima.type = "button";
        proxima.textContent = "Próxima";
        proxima.disabled = pagina.last;
        proxima.addEventListener("click", () => {
            const atual =
                paginasPagamentosPorEmprestimo.get(emprestimoId) ?? 0;
            if (atual + 1 < pagina.totalPages) {
                paginasPagamentosPorEmprestimo.set(
                    emprestimoId,
                    atual + 1
                );
                carregarPagamentosPorEmprestimo(
                    emprestimoId,
                    lista,
                    paginacao
                );
            }
        });

        paginacao.append(anterior, indicador, proxima);
        return true;
    } catch (erro) {
        mostrarMensagemMultas(
            `Falha ao carregar pagamentos do empréstimo: ${erro.message}`
        );
        return false;
    }
}

async function carregarPaginaPagamentos(numeroPagina) {
    const usuarioId = campoUsuarioMultas.value;
    const parametros = new URLSearchParams({
        page: String(numeroPagina),
        size: String(TAMANHO_PAGINA_PAGAMENTOS)
    });
    if (termoBuscaPagamentos) {
        parametros.set("q", termoBuscaPagamentos);
    }
    if (campoDataInicioPagamentos.value) {
        parametros.set("dataInicio", campoDataInicioPagamentos.value);
    }
    if (campoDataFimPagamentos.value) {
        parametros.set("dataFim", campoDataFimPagamentos.value);
    }
    const resposta = await fetch(
        `/usuarios/${usuarioId}/pagamentos/historico?${parametros}`
    );
    if (!resposta.ok) {
        throw new Error(await mensagemDeErroDaResposta(resposta));
    }

    const pagina = await resposta.json();
    paginaPagamentos = pagina.number;
    totalPaginasPagamentos = pagina.totalPages;
    listaPagamentos.replaceChildren();
    paginaAnteriorPagamentos.disabled = pagina.first;
    proximaPaginaPagamentos.disabled = pagina.last;
    paginacaoPagamentos.hidden = pagina.totalPages <= 1;
    paginaAtualPagamentos.textContent = pagina.totalPages === 0
        ? "Nenhuma página"
        : `Página ${pagina.number + 1} de ${pagina.totalPages} ` +
            `(${pagina.totalElements} pagamentos)`;

    if (pagina.content.length === 0) {
        adicionarMensagemListaVazia(listaPagamentos, "Nenhum pagamento registrado.");
        return true;
    }

    pagina.content.forEach((pagamento) => {
        const item = document.createElement("li");
        item.textContent =
            `${pagamento.dataPagamento} — ${formatarMoeda(pagamento.valor)} ` +
            `(empréstimo ${pagamento.emprestimoId} — ` +
            `${pagamento.livroNome}; patrimônio ${pagamento.codigoPatrimonio})`;
        listaPagamentos.append(item);
    });
    return true;
}

async function registrarPagamentoMulta(emprestimoId, valorPago, dataDePagamento) {
    const parametros = new URLSearchParams({ valorPago, dataDePagamento });

    try {
        const resposta = await fetch(
            `/emprestimos/${emprestimoId}/pagamentos?${parametros}`,
            { method: "POST" }
        );
        if (!resposta.ok) {
            throw new Error(await mensagemDeErroDaResposta(resposta));
        }

        const [multasAtualizadas, atrasosAtualizados] = await Promise.all([
            carregarMultasDoUsuario(),
            carregarEmprestimosAtrasados()
        ]);
        if (multasAtualizadas && atrasosAtualizados) {
            mostrarMensagemMultas("Pagamento registrado com sucesso.");
        }
    } catch (erro) {
        mostrarMensagemMultas(`Falha ao registrar pagamento: ${erro.message}`);
    }
}

carregarVisaoGeral();