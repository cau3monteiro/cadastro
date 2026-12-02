const formularioLogin = document.querySelector("form");
const campoTokenCsrf = document.querySelector("#csrf-token");
const mensagemLogin = document.querySelector("#mensagem-login");
const estadoCsrf = document.querySelector("#estado-csrf");

const parametros = new URLSearchParams(window.location.search);
mensagemLogin.hidden = !parametros.has("erro");
if (parametros.has("logout")) {
    mensagemLogin.textContent = "Sua sessão foi encerrada.";
    mensagemLogin.hidden = false;
    mensagemLogin.classList.add("mensagem-login-info");
}

fetch("/csrf")
    .then((resposta) => {
        if (!resposta.ok) {
            throw new Error(`Não foi possível preparar o login (HTTP ${resposta.status}).`);
        }
        return resposta.json();
    })
    .then((token) => {
        campoTokenCsrf.value = token.token;
    })
    .catch((erro) => {
        formularioLogin.querySelector("button").disabled = true;
        estadoCsrf.textContent = erro.message;
        estadoCsrf.hidden = false;
    });
