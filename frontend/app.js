const API = 'http://localhost:8081';

const URGENCIAS = ['BAIXA', 'MEDIA', 'ALTA', 'CRITICA'];

const cache = { solicitantes: [], tecnicos: [], equipamentos: [], pecas: [] };

let sessao = lerSessaoSalva();
let secaoAtual = null;

function lerSessaoSalva() {
    try {
        return JSON.parse(sessionStorage.getItem('sessao'));
    } catch {
        return null;
    }
}

function salvarSessao(valor) {
    sessao = valor;
    try {
        if (valor) sessionStorage.setItem('sessao', JSON.stringify(valor));
        else sessionStorage.removeItem('sessao');
    } catch {
        // Sem sessionStorage a sessão vale só enquanto a página estiver aberta
    }
}

const ehTecnico = () => sessao?.perfil === 'TECNICO';
const ehSolicitante = () => sessao?.perfil === 'SOLICITANTE';

async function api(caminho, metodo = 'GET', corpo) {
    const opcoes = { method: metodo, headers: {} };
    if (sessao) opcoes.headers['Authorization'] = 'Bearer ' + sessao.token;
    if (corpo !== undefined) {
        opcoes.headers['Content-Type'] = 'application/json';
        opcoes.body = JSON.stringify(corpo);
    }

    let resposta;
    try {
        resposta = await fetch(API + caminho, opcoes);
    } catch {
        throw new Error('Não foi possível conectar à API em ' + API);
    }

    if (resposta.status === 204) return null;
    const dados = await resposta.json().catch(() => null);

    // Sessão expirada ou inválida: volta para o login
    if (resposta.status === 401 && caminho !== '/usuarios/login') {
        salvarSessao(null);
        atualizarTela();
    }
    if (!resposta.ok) throw new Error(dados?.message || `Erro ${resposta.status}`);
    return dados;
}

function mostrarMensagem(texto, erro = false) {
    const caixa = document.getElementById('mensagem');
    caixa.textContent = texto;
    caixa.className = erro ? 'erro' : '';
    caixa.hidden = false;
    clearTimeout(mostrarMensagem.timer);
    mostrarMensagem.timer = setTimeout(() => (caixa.hidden = true), 4000);
}

// Executa a ação, mostra o resultado e recarrega a tela atual
async function executar(acao, sucesso) {
    try {
        await acao();
        if (sucesso) mostrarMensagem(sucesso);
        await recarregar();
    } catch (e) {
        mostrarMensagem(e.message, true);
    }
}

function esc(valor) {
    return String(valor ?? '').replace(/[&<>"']/g, c => (
        { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]
    ));
}

function moeda(valor) {
    return Number(valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

function lerFormulario(form) {
    const dados = {};
    for (const campo of form.elements) {
        if (!campo.name) continue;
        if (campo.type === 'checkbox') dados[campo.name] = campo.checked;
        else if (campo.type === 'number') dados[campo.name] = campo.value === '' ? null : Number(campo.value);
        else dados[campo.name] = campo.value.trim() === '' ? null : campo.value.trim();
    }
    return dados;
}

function opcoes(lista, valor, texto, vazio = 'Selecione...') {
    return `<option value="">${vazio}</option>` +
        lista.map(item => `<option value="${esc(valor(item))}">${esc(texto(item))}</option>`).join('');
}

// navegação e sessão

function atualizarTela() {
    const logado = Boolean(sessao);
    document.getElementById('sessao').hidden = !logado;
    document.getElementById('menu').hidden = !logado;

    if (!logado) {
        secaoAtual = null;
        mostrarSecao('login');
        return;
    }

    document.getElementById('usuario-logado').textContent = `${sessao.nome} (${sessao.perfil})`;
    document.querySelectorAll('#menu button').forEach(botao => {
        botao.hidden = !botao.dataset.perfis.split(',').includes(sessao.perfil);
    });
    abrirSecao(secaoAtual && secaoAtual !== 'login' ? secaoAtual : 'chamados');
}

function mostrarSecao(id) {
    document.querySelectorAll('.secao').forEach(s => s.classList.toggle('ativa', s.id === id));
    document.querySelectorAll('#menu button').forEach(b => b.classList.toggle('ativo', b.dataset.secao === id));
}

function abrirSecao(id) {
    secaoAtual = id;
    mostrarSecao(id);
    recarregar().catch(e => mostrarMensagem(e.message, true));
}

document.querySelectorAll('#menu button').forEach(botao => {
    botao.addEventListener('click', () => abrirSecao(botao.dataset.secao));
});

async function recarregar() {
    const telas = {
        chamados: carregarChamados,
        ordens: carregarOrdens,
        solicitantes: carregarSolicitantes,
        tecnicos: carregarTecnicos,
        equipamentos: carregarEquipamentos,
        pecas: carregarPecas,
        'meus-dados': carregarMeusDados,
    };
    if (sessao && telas[secaoAtual]) await telas[secaoAtual]();
}

document.getElementById('form-login').addEventListener('submit', async evento => {
    evento.preventDefault();
    const form = evento.target;
    try {
        salvarSessao(await api('/usuarios/login', 'POST', lerFormulario(form)));
        form.reset();
        atualizarTela();
    } catch (e) {
        mostrarMensagem(e.message, true);
    }
});

document.getElementById('botao-sair').addEventListener('click', async () => {
    await api('/usuarios/logout', 'POST').catch(() => null);
    salvarSessao(null);
    atualizarTela();
});

// formulários de cadastro e edição

function configurarFormulario(id, { criar, sucessoCriar, sucessoEditar, chave, removerNaEdicao = [] }) {
    const form = document.getElementById(id);
    const botaoEnviar = form.querySelector('button[type=submit]');
    const textoOriginal = botaoEnviar.textContent;
    const cancelar = form.querySelector('.cancelar-edicao');

    const sairDaEdicao = () => {
        delete form.dataset.editando;
        form.reset();
        form.elements[chave].disabled = false;
        if (form.elements.senha) {
            form.elements.senha.required = true;
            form.elements.senha.placeholder = '';
        }
        botaoEnviar.textContent = textoOriginal;
        if (cancelar) cancelar.hidden = true;
    };

    form.addEventListener('submit', evento => {
        evento.preventDefault();
        const dados = lerFormulario(form);
        const urlEdicao = form.dataset.editando;

        if (urlEdicao) {
            removerNaEdicao.forEach(campo => delete dados[campo]);
            executar(async () => {
                await api(urlEdicao, 'PUT', dados);
                sairDaEdicao();
            }, sucessoEditar);
        } else {
            executar(async () => {
                await criar(dados);
                form.reset();
            }, sucessoCriar);
        }
    });
    cancelar?.addEventListener('click', sairDaEdicao);

    form.iniciarEdicao = (registro, urlEdicao) => {
        form.dataset.editando = urlEdicao;
        for (const campo of form.elements) {
            if (!campo.name || !(campo.name in registro)) continue;
            if (campo.type === 'checkbox') campo.checked = Boolean(registro[campo.name]);
            else campo.value = registro[campo.name] ?? '';
        }
        form.elements[chave].disabled = true;
        if (form.elements.senha) {
            form.elements.senha.value = '';
            form.elements.senha.required = false;
            form.elements.senha.placeholder = 'Em branco mantém a atual';
        }
        botaoEnviar.textContent = 'Salvar alterações';
        if (cancelar) cancelar.hidden = false;
        form.scrollIntoView({ behavior: 'smooth', block: 'center' });
    };
}

function botoesLinha(formId, chave, urlRemover) {
    return `<div class="acoes">
        <button class="secundario pequeno" data-editar="${formId}" data-chave="${esc(chave)}">Editar</button>
        <button class="perigo pequeno" data-remover="${esc(urlRemover)}">Excluir</button>
    </div>`;
}

// solicitantes

async function carregarSolicitantes() {
    cache.solicitantes = await api('/solicitantes');
    document.getElementById('tabela-solicitantes').innerHTML = cache.solicitantes.map(s => `
        <tr>
            <td>${esc(s.matricula)}</td>
            <td>${esc(s.nome)}</td>
            <td>${esc(s.setor)}</td>
            <td>${esc(s.ramal)}</td>
            <td>${botoesLinha('form-solicitante', s.matricula, '/solicitantes/' + encodeURIComponent(s.matricula))}</td>
        </tr>`).join('');
}

configurarFormulario('form-solicitante', {
    criar: dados => api('/solicitantes', 'POST', dados),
    sucessoCriar: 'Solicitante cadastrado.',
    sucessoEditar: 'Solicitante atualizado.',
    chave: 'matricula',
    removerNaEdicao: ['matricula'],
});

// técnicos

async function carregarTecnicos() {
    cache.tecnicos = await api('/tecnicos');
    document.getElementById('tabela-tecnicos').innerHTML = cache.tecnicos.map(t => `
        <tr>
            <td>${esc(t.matricula)}</td>
            <td>${esc(t.nome)}</td>
            <td>${esc(t.especialidade)}</td>
            <td>${t.chamadosAtivos}</td>
            <td>${botoesLinha('form-tecnico', t.matricula, '/tecnicos/' + encodeURIComponent(t.matricula))}</td>
        </tr>`).join('');
}

configurarFormulario('form-tecnico', {
    criar: dados => api('/tecnicos', 'POST', dados),
    sucessoCriar: 'Técnico cadastrado.',
    sucessoEditar: 'Técnico atualizado.',
    chave: 'matricula',
    removerNaEdicao: ['matricula'],
});

// equipamentos

async function carregarEquipamentos() {
    cache.equipamentos = await api('/equipamentos');
    document.getElementById('tabela-equipamentos').innerHTML = cache.equipamentos.map(e => {
        const computador = e.tipo === 'COMPUTADOR';
        const detalhes = computador
            ? `${e.processador}, ${e.memoriaRamGb} GB, ${e.sistemaOperacional}`
            : `Toner ${e.tipoToner}${e.conexaoRede ? ', em rede' : ''}`;
        return `
        <tr>
            <td>${esc(e.patrimonio)}</td>
            <td>${esc(e.tipo)}</td>
            <td>${esc(e.modelo)}</td>
            <td>${esc(e.setorLocalizacao)}</td>
            <td>${e.emGarantia ? 'Sim' : 'Não'}</td>
            <td>${esc(detalhes)}</td>
            <td>${botoesLinha(computador ? 'form-computador' : 'form-impressora', e.patrimonio,
                '/equipamentos/' + encodeURIComponent(e.patrimonio))}</td>
        </tr>`;
    }).join('');
}

configurarFormulario('form-computador', {
    criar: dados => api('/equipamentos/computadores', 'POST', dados),
    sucessoCriar: 'Computador cadastrado.',
    sucessoEditar: 'Computador atualizado.',
    chave: 'patrimonio',
});

configurarFormulario('form-impressora', {
    criar: dados => api('/equipamentos/impressoras', 'POST', dados),
    sucessoCriar: 'Impressora cadastrada.',
    sucessoEditar: 'Impressora atualizada.',
    chave: 'patrimonio',
});

// peças

async function carregarPecas() {
    cache.pecas = await api('/pecas');
    document.getElementById('tabela-pecas').innerHTML = cache.pecas.map(p => `
        <tr>
            <td>${esc(p.codigo)}</td>
            <td>${esc(p.nome)}</td>
            <td>${moeda(p.precoUnitario)}</td>
            <td>${p.quantidadeEstoque}</td>
            <td>
                <div class="acoes">
                    <input type="number" min="1" value="1" id="qtd-${esc(p.codigo)}">
                    <button class="secundario pequeno" data-estoque="repor" data-codigo="${esc(p.codigo)}">Repor</button>
                    <button class="secundario pequeno" data-estoque="baixar" data-codigo="${esc(p.codigo)}">Baixar</button>
                </div>
            </td>
            <td>${botoesLinha('form-peca', p.codigo, '/pecas/' + encodeURIComponent(p.codigo))}</td>
        </tr>`).join('');
}

configurarFormulario('form-peca', {
    criar: dados => api('/pecas', 'POST', dados),
    sucessoCriar: 'Peça cadastrada.',
    sucessoEditar: 'Peça atualizada.',
    chave: 'codigo',
});

document.getElementById('tabela-pecas').addEventListener('click', evento => {
    const botao = evento.target.closest('[data-estoque]');
    if (!botao) return;
    const codigo = botao.dataset.codigo;
    const quantidade = Number(document.getElementById('qtd-' + codigo).value);
    executar(
        () => api(`/pecas/${encodeURIComponent(codigo)}/${botao.dataset.estoque}-estoque`, 'PATCH', { quantidade }),
        'Estoque atualizado.'
    );
});

// meus dados (solicitante)

async function carregarMeusDados() {
    const dados = await api('/solicitantes/' + encodeURIComponent(sessao.matricula));
    const form = document.getElementById('form-meus-dados');
    form.reset();
    for (const campo of ['matricula', 'nome', 'setor', 'ramal']) form.elements[campo].value = dados[campo] ?? '';
}

document.getElementById('form-meus-dados').addEventListener('submit', evento => {
    evento.preventDefault();
    const dados = lerFormulario(evento.target);
    delete dados.matricula;
    executar(() => api('/solicitantes/' + encodeURIComponent(sessao.matricula), 'PUT', dados), 'Dados atualizados.');
});

// chamados

async function carregarChamados() {
    const status = document.getElementById('filtro-status').value;
    const [chamados, equipamentos, solicitantes] = await Promise.all([
        api('/chamados' + (status ? `?status=${status}` : '')),
        api('/equipamentos'),
        ehTecnico() ? api('/solicitantes') : Promise.resolve([{ matricula: sessao.matricula, nome: sessao.nome }]),
    ]);
    Object.assign(cache, { equipamentos, solicitantes });

    document.querySelectorAll('.sel-urgencia').forEach(sel =>
        sel.innerHTML = URGENCIAS.map(u => `<option>${u}</option>`).join(''));
    document.querySelectorAll('.sel-solicitante').forEach(sel => {
        sel.innerHTML = opcoes(solicitantes, s => s.matricula, s => `${s.matricula} - ${s.nome}`);
        // Solicitante só abre chamado em seu próprio nome
        if (ehSolicitante()) sel.value = sessao.matricula;
        sel.disabled = ehSolicitante();
    });
    document.querySelectorAll('.sel-equipamento').forEach(sel =>
        sel.innerHTML = opcoes(equipamentos, e => e.patrimonio, e => `${e.patrimonio} - ${e.modelo}`));

    document.getElementById('tabela-chamados').innerHTML = chamados.map(c => `
        <tr>
            <td>${c.id}</td>
            <td>${esc(c.tipo)}</td>
            <td>${esc(c.titulo)}</td>
            <td><span class="status ${c.status}">${c.status}</span></td>
            <td>${c.urgencia}</td>
            <td>${c.prazoHoras}h<br><small>${esc(c.dataLimite)}</small></td>
            <td>${esc(c.nomeSolicitante)}</td>
            <td>${esc(c.nomeTecnico ?? '-')}</td>
            <td>${esc(c.patrimonioEquipamento)}</td>
            <td>${c.numeroOrdemServico ?? '-'}</td>
            <td><div class="acoes">${acoesChamado(c)}</div></td>
        </tr>`).join('');
}

function acoesChamado(c) {
    const botao = (acao, texto, classe = 'secundario') =>
        `<button class="${classe} pequeno" data-acao="${acao}" data-id="${c.id}">${texto}</button>`;
    const finalizado = ['CONCLUIDO', 'CANCELADO'].includes(c.status);
    const acoes = [];

    if (ehTecnico()) {
        const responsavel = c.matriculaTecnico === sessao.matricula;
        if (c.status === 'ABERTO') acoes.push(botao('assumir', 'Assumir'));
        if (responsavel && c.status === 'EM_ATENDIMENTO') {
            acoes.push(botao('aguardar-peca', 'Aguardar peça'));
            if (!c.numeroOrdemServico) acoes.push(botao('gerar-os', 'Gerar OS'));
            acoes.push(botao('concluir', 'Concluir'));
        }
        if (responsavel && c.status === 'AGUARDANDO_PECA') acoes.push(botao('retomar', 'Retomar'));
        if (!finalizado && !c.numeroOrdemServico && (c.status === 'ABERTO' || responsavel)) {
            acoes.push(botao('cancelar', 'Cancelar', 'perigo'));
        }
    } else {
        if (c.tipo === 'REQUISICAO' && c.aprovacaoCusto === false && !finalizado) {
            acoes.push(botao('aprovar-custo', 'Aprovar custo'));
        }
        if (c.status === 'ABERTO') acoes.push(botao('cancelar', 'Cancelar', 'perigo'));
    }
    return acoes.join('');
}

document.getElementById('tabela-chamados').addEventListener('click', evento => {
    const botao = evento.target.closest('[data-acao]');
    if (!botao) return;
    const { acao, id } = botao.dataset;

    if (acao === 'gerar-os') {
        return executar(() => api('/ordens-servico', 'POST', { chamadoId: Number(id) }), 'Ordem de serviço gerada.');
    }
    executar(() => api(`/chamados/${id}/${acao}`, 'PATCH'), 'Chamado atualizado.');
});

document.getElementById('filtro-status').addEventListener('change', () => executar(carregarChamados));

function configurarAberturaChamado(id, caminho, sucesso) {
    const form = document.getElementById(id);
    form.addEventListener('submit', evento => {
        evento.preventDefault();
        const dados = lerFormulario(form);
        executar(async () => {
            await api(caminho, 'POST', dados);
            form.reset();
        }, sucesso);
    });
}

configurarAberturaChamado('form-incidente', '/chamados/incidentes', 'Incidente aberto.');
configurarAberturaChamado('form-requisicao', '/chamados/requisicoes', 'Requisição aberta.');

// ordens de serviço

async function carregarOrdens() {
    const [ordens, pecas] = await Promise.all([api('/ordens-servico'), api('/pecas')]);
    cache.pecas = pecas;

    const lista = document.getElementById('lista-ordens');
    if (ordens.length === 0) {
        lista.innerHTML = '<p class="dica">Nenhuma ordem de serviço.</p>';
        return;
    }

    lista.innerHTML = ordens.map(os => {
        const podeAlterar = os.aberta && os.matriculaTecnico === sessao.matricula;
        return `
        <div class="cartao os">
            <h3>OS nº ${os.numeroOS} · Chamado ${os.chamadoId} · Técnico ${esc(os.matriculaTecnico)}
                · ${os.aberta ? 'Aberta' : 'Fechada em ' + esc(os.dataEncerramento)}</h3>
            <table>
                <thead><tr><th>Peça</th><th>Qtd</th><th>Preço unit.</th><th>Subtotal</th></tr></thead>
                <tbody>
                    ${os.pecasUtilizadas.map(i => `
                        <tr>
                            <td>${esc(i.codigoPeca)} - ${esc(i.nomePeca)}</td>
                            <td>${i.quantidade}</td>
                            <td>${moeda(i.precoUnitario)}</td>
                            <td>${moeda(i.subtotal)}</td>
                        </tr>`).join('') || '<tr><td colspan="4">Nenhuma peça.</td></tr>'}
                </tbody>
            </table>
            ${podeAlterar ? `
                <div class="acoes">
                    <select id="peca-${os.numeroOS}">
                        ${opcoes(pecas, p => p.codigo, p => `${p.codigo} - ${p.nome} (estoque ${p.quantidadeEstoque})`, 'Peça...')}
                    </select>
                    <input type="number" min="1" value="1" id="qtd-os-${os.numeroOS}">
                    <button class="secundario pequeno" data-os="adicionar" data-numero="${os.numeroOS}">Adicionar peça</button>
                </div>
                <div class="acoes">
                    <input id="laudo-${os.numeroOS}" placeholder="Laudo técnico" size="50">
                    <button class="pequeno" data-os="fechar" data-numero="${os.numeroOS}">Fechar OS</button>
                </div>` : ''}
            ${os.aberta ? '' : `<p><strong>Laudo:</strong> ${esc(os.laudoTecnico)}<br><strong>Valor total:</strong> ${moeda(os.valorTotal)}</p>`}
        </div>`;
    }).join('');
}

document.getElementById('lista-ordens').addEventListener('click', evento => {
    const botao = evento.target.closest('[data-os]');
    if (!botao) return;
    const numero = botao.dataset.numero;

    if (botao.dataset.os === 'adicionar') {
        const codigoPeca = document.getElementById('peca-' + numero).value;
        const quantidade = Number(document.getElementById('qtd-os-' + numero).value);
        if (!codigoPeca) return mostrarMensagem('Selecione uma peça.', true);
        return executar(() => api(`/ordens-servico/${numero}/pecas`, 'POST', { codigoPeca, quantidade }), 'Peça adicionada.');
    }

    const laudoTecnico = document.getElementById('laudo-' + numero).value;
    executar(() => api(`/ordens-servico/${numero}/fechar`, 'PATCH', { laudoTecnico }), 'Ordem de serviço fechada.');
});

// editar e excluir (todas as tabelas de cadastro)

document.querySelector('main').addEventListener('click', evento => {
    const editar = evento.target.closest('[data-editar]');
    if (editar) {
        const form = document.getElementById(editar.dataset.editar);
        const chave = editar.dataset.chave;
        const listas = {
            'form-solicitante': [cache.solicitantes, 'matricula', '/solicitantes/'],
            'form-tecnico': [cache.tecnicos, 'matricula', '/tecnicos/'],
            'form-computador': [cache.equipamentos, 'patrimonio', '/equipamentos/computadores/'],
            'form-impressora': [cache.equipamentos, 'patrimonio', '/equipamentos/impressoras/'],
            'form-peca': [cache.pecas, 'codigo', '/pecas/'],
        };
        const [lista, campo, base] = listas[form.id];
        const registro = lista.find(item => item[campo] === chave);
        if (registro) form.iniciarEdicao(registro, base + encodeURIComponent(chave));
        return;
    }

    const remover = evento.target.closest('[data-remover]');
    if (!remover) return;
    if (!confirm('Confirma a exclusão?')) return;
    executar(() => api(remover.dataset.remover, 'DELETE'), 'Registro excluído.');
});

atualizarTela();
