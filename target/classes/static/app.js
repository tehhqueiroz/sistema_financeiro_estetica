/* =============================================================
   Esteticash — app.js
   Frontend integrado com Spring Boot via fetch API
   ============================================================= */

// ── Utilitários de data ───────────────────────────────────────
const hoje       = () => new Date().toISOString().split('T')[0];
const primeiroDia = () => new Date(new Date().getFullYear(), new Date().getMonth(), 1).toISOString().split('T')[0];

function brl(valor) {
  if (valor == null) return '—';
  return Number(valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

function fmtData(str) {
  if (!str) return '';
  const [y, m, d] = str.split('-');
  return `${d}/${m}/${y}`;
}

// ── Wrapper de fetch com credenciais ─────────────────────────
async function api(url, method = 'GET', body = null) {
  const opts = {
    method,
    credentials: 'same-origin',
    headers: { 'Content-Type': 'application/json' }
  };
  if (body) opts.body = JSON.stringify(body);
  const res = await fetch(url, opts);
  if (res.status === 401) { irPara('pagina-login'); return null; }
  return res;
}

// ── CSV download helper ───────────────────────────────────────
function baixarCSV(nomeArquivo, cabecalho, linhas) {
  const rows = [cabecalho, ...linhas].map(r => r.map(c => `"${String(c ?? '').replace(/"/g, '""')}"`).join(';')).join('\n');
  const blob = new Blob(['\uFEFF' + rows], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url; a.download = nomeArquivo + '.csv';
  document.body.appendChild(a); a.click(); a.remove();
  URL.revokeObjectURL(url);
}

// ── Navegação SPA ─────────────────────────────────────────────
const paginas = document.querySelectorAll('.pagina');

function irPara(id) {
  paginas.forEach(p => p.classList.remove('visivel'));
  const alvo = document.getElementById(id);
  if (alvo) { alvo.classList.add('visivel'); window.scrollTo({ top: 0, behavior: 'smooth' }); }
  document.querySelectorAll('.item-menu').forEach(b =>
    b.classList.toggle('ativo', b.dataset.pagina === id));
  document.body.classList.toggle('modo-login', id === 'pagina-login');
  fecharMenu();

  // Carregar dados ao entrar na página
  const loaders = {
    'pagina-dashboard': carregarDashboard,
    'pagina-clientes': carregarClientes,
    'pagina-servicos': carregarServicos,
    'pagina-formas-lista': carregarFormas,
    'pagina-sessoes-pendentes': carregarSessoesPendentes,
    'pagina-extrato-entradas': () => carregarEntradas(),
    'pagina-extrato-saidas': () => carregarSaidas(),
    'pagina-extrato-transferencias': () => carregarTransferencias(),
    'pagina-extrato-geral': () => carregarExtratoGeral(),
    'pagina-registro-presenca': preencherSelectsPresenca,
    'pagina-registro-entrada': preencherSelectsEntrada,
    'pagina-registro-saida': preencherSelectsSaida,
  };
  loaders[id]?.();
}

document.addEventListener('click', e => {
  const btn = e.target.closest('[data-pagina]');
  if (btn) { e.preventDefault(); irPara(btn.dataset.pagina); }
  const ir = e.target.closest('[data-ir]');
  if (ir) { e.preventDefault(); irPara(ir.dataset.ir); }
});

// ── Menu colapsável ───────────────────────────────────────────
document.querySelectorAll('.item-menu.colapsar').forEach(botao => {
  botao.addEventListener('click', () => {
    const id = botao.getAttribute('aria-controls');
    const alvo = document.getElementById(id);
    const aberto = botao.getAttribute('aria-expanded') === 'true';
    botao.setAttribute('aria-expanded', String(!aberto));
    alvo.classList.toggle('aberto');
  });
});

// ── Drawer mobile ─────────────────────────────────────────────
const btnMenu  = document.querySelector('.btn-menu');
const maskMenu = document.querySelector('.mask-menu');

function fecharMenu() {
  document.body.classList.remove('menu-aberto');
  btnMenu?.setAttribute('aria-expanded', 'false');
  maskMenu?.setAttribute('hidden', '');
}

btnMenu?.addEventListener('click', () => {
  const aberto = !document.body.classList.contains('menu-aberto');
  document.body.classList.toggle('menu-aberto', aberto);
  btnMenu.setAttribute('aria-expanded', String(aberto));
  if (aberto) maskMenu?.removeAttribute('hidden');
  else maskMenu?.setAttribute('hidden', '');
});
maskMenu?.addEventListener('click', fecharMenu);

// ── Dropdown perfil / Sair ────────────────────────────────────
const btnPerfil  = document.getElementById('btnPerfil');
const menuUser   = document.getElementById('menuUsuario');
const btnSair    = document.getElementById('btn-sair');

btnPerfil?.addEventListener('click', e => {
  e.stopPropagation();
  const hidden = menuUser.hasAttribute('hidden');
  if (hidden) { menuUser.removeAttribute('hidden'); btnPerfil.setAttribute('aria-expanded', 'true'); }
  else        { menuUser.setAttribute('hidden', ''); btnPerfil.setAttribute('aria-expanded', 'false'); }
});
document.addEventListener('click', e => {
  if (!menuUser?.contains(e.target) && !btnPerfil?.contains(e.target)) {
    menuUser?.setAttribute('hidden', '');
    btnPerfil?.setAttribute('aria-expanded', 'false');
  }
});
document.addEventListener('keydown', e => { if (e.key === 'Escape') menuUser?.setAttribute('hidden', ''); });

btnSair?.addEventListener('click', async () => {
  await api('/api/auth/logout', 'POST');
  sessionStorage.clear();
  irPara('pagina-login');
});

// ── AUTH ──────────────────────────────────────────────────────
document.getElementById('form-entrar')?.addEventListener('submit', async e => {
  e.preventDefault();
  const email = document.getElementById('login-email').value;
  const senha = document.getElementById('login-senha').value;
  const errEl = document.getElementById('erro-login');

  const res = await api('/api/auth/login', 'POST', { email, senha });
  if (!res) return;
  if (!res.ok) {
    const err = await res.json();
    errEl.textContent = err.erro || 'Erro ao entrar';
    errEl.classList.remove('oculto');
    return;
  }
  errEl.classList.add('oculto');
  const user = await res.json();
  sessionStorage.setItem('ec_usuario', JSON.stringify(user));
  document.getElementById('nome-usuario-display').textContent = user.nome;
  irPara('pagina-dashboard');
});

document.getElementById('form-cadastrar')?.addEventListener('submit', async e => {
  e.preventDefault();
  const nome  = document.getElementById('cad-nome').value;
  const email = document.getElementById('cad-email').value;
  const senha = document.getElementById('cad-senha').value;
  const errEl = document.getElementById('erro-cad');

  const res = await api('/api/auth/cadastrar', 'POST', { nome, email, senha });
  if (!res) return;
  if (!res.ok) {
    const err = await res.json();
    errEl.textContent = err.erro || 'Erro ao cadastrar';
    errEl.classList.remove('oculto');
    return;
  }
  // Após cadastrar, já loga
  const loginRes = await api('/api/auth/login', 'POST', { email, senha });
  if (loginRes?.ok) {
    const user = await loginRes.json();
    sessionStorage.setItem('ec_usuario', JSON.stringify(user));
    document.getElementById('nome-usuario-display').textContent = user.nome;
  }
  irPara('pagina-dashboard');
});

// Abas de login
document.getElementById('aba-entrar')?.addEventListener('click', () => {
  document.getElementById('aba-entrar').classList.add('ativa');
  document.getElementById('aba-cadastrar').classList.remove('ativa');
  document.getElementById('form-entrar').classList.add('visivel');
  document.getElementById('form-cadastrar').classList.remove('visivel');
});
document.getElementById('aba-cadastrar')?.addEventListener('click', () => {
  document.getElementById('aba-cadastrar').classList.add('ativa');
  document.getElementById('aba-entrar').classList.remove('ativa');
  document.getElementById('form-cadastrar').classList.add('visivel');
  document.getElementById('form-entrar').classList.remove('visivel');
});

// ── DASHBOARD ─────────────────────────────────────────────────
let graficoChart = null;

async function carregarDashboard() {
  const ini = document.getElementById('dashboard-data-ini')?.value || primeiroDia();
  const fim = document.getElementById('dashboard-data-fim')?.value || hoje();

  const [resResumo, resGrafico] = await Promise.all([
    api(`/api/dashboard/resumo?inicio=${ini}&fim=${fim}`),
    api(`/api/dashboard/grafico`)
  ]);
  if (!resResumo || !resGrafico) return;

  const r = await resResumo.json();
  document.getElementById('kpi-entradas').textContent  = brl(r.totalEntradas);
  document.getElementById('kpi-saidas').textContent    = brl(r.totalSaidas);
  document.getElementById('kpi-lucro').textContent     = brl(r.lucroTotal);
  document.getElementById('kpi-nfe-emit').textContent  = brl(r.nfeEmitida);
  document.getElementById('kpi-nfe-pend').textContent  = brl(r.nfePendente);
  document.getElementById('kpi-pf').textContent        = brl(r.totalPF);
  document.getElementById('kpi-pj').textContent        = brl(r.totalPJ);
  document.getElementById('kpi-taxas').textContent     = brl(r.taxasCartao);
  document.getElementById('kpi-retiradas').textContent = brl(r.retiradas);

  // Gráfico
  const dados = await resGrafico.json();
  const labels   = dados.map(d => d.label);
  const entradas = dados.map(d => Number(d.entradas));
  const saidas   = dados.map(d => Number(d.saidas));

  const ctx = document.getElementById('grafico-dashboard');
  if (!ctx) return;
  if (graficoChart) graficoChart.destroy();

  graficoChart = new Chart(ctx, {
    type: 'bar',
    data: {
      labels,
      datasets: [
        {
          label: 'Entradas',
          data: entradas,
          backgroundColor: 'rgba(141,193,178,0.85)',
          borderColor: '#5a9e8a',
          borderWidth: 1.5,
          borderRadius: 6
        },
        {
          label: 'Saídas',
          data: saidas,
          backgroundColor: 'rgba(224,180,172,0.85)',
          borderColor: '#c47068',
          borderWidth: 1.5,
          borderRadius: 6
        }
      ]
    },
    options: {
      responsive: true,
      plugins: {
        legend: { position: 'top', labels: { font: { size: 12 }, color: '#16222e' } },
        tooltip: {
          callbacks: {
            label: ctx => brl(ctx.raw)
          }
        }
      },
      scales: {
        y: {
          ticks: { callback: v => brl(v), font: { size: 11 } },
          grid: { color: 'rgba(0,0,0,0.05)' }
        },
        x: { ticks: { font: { size: 11 } }, grid: { display: false } }
      }
    }
  });
}

// Filtros do dashboard
document.querySelectorAll('.botao-filtro[data-range]').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.botao-filtro').forEach(b => b.classList.remove('ativo'));
    btn.classList.add('ativo');
    const now = new Date();
    let ini, fim = hoje();
    if (btn.dataset.range === 'mes-atual') {
      ini = primeiroDia();
    } else if (btn.dataset.range === 'mes-anterior') {
      const d = new Date(now.getFullYear(), now.getMonth() - 1, 1);
      ini = d.toISOString().split('T')[0];
      fim = new Date(now.getFullYear(), now.getMonth(), 0).toISOString().split('T')[0];
    } else if (btn.dataset.range === '7d') {
      const d = new Date(); d.setDate(d.getDate() - 7);
      ini = d.toISOString().split('T')[0];
    } else if (btn.dataset.range === '30d') {
      const d = new Date(); d.setDate(d.getDate() - 30);
      ini = d.toISOString().split('T')[0];
    }
    document.getElementById('dashboard-data-ini').value = ini;
    document.getElementById('dashboard-data-fim').value = fim;
    carregarDashboard();
  });
});

// ── CLIENTES ──────────────────────────────────────────────────
async function carregarClientes(q = '') {
  const res = await api('/api/clientes' + (q ? `?q=${encodeURIComponent(q)}` : ''));
  if (!res) return;
  const lista = await res.json();
  const ul = document.getElementById('lista-clientes');
  if (!lista.length) { ul.innerHTML = '<li class="cartao-lista">Nenhum cliente cadastrado.</li>'; return; }
  ul.innerHTML = lista.map(c => `
    <li class="cartao-lista">
      <div>
        <strong>${c.nome}</strong>
        <div class="texto-menor">${c.celular || ''}</div>
        <div class="texto-menor">${c.tipoPessoa === 'PF' ? 'Pessoa Física' : c.tipoPessoa === 'PJ' ? 'Pessoa Jurídica' : ''}</div>
      </div>
      <div class="acoes-cartao">
        <button class="link-menor" onclick="editarCliente(${c.id})">editar</button>
        <button class="botao-icone" onclick="deletarCliente(${c.id})" aria-label="Excluir">🗑️</button>
      </div>
    </li>`).join('');
}

document.getElementById('busca-clientes')?.addEventListener('input', e => carregarClientes(e.target.value));

async function deletarCliente(id) {
  if (!confirm('Excluir este cliente?')) return;
  const res = await api(`/api/clientes/${id}`, 'DELETE');
  if (res?.ok) carregarClientes();
}

async function editarCliente(id) {
  const res = await api(`/api/clientes/${id}`);
  if (!res) return;
  const c = await res.json();
  document.getElementById('cliente-id').value = id;
  document.getElementById('cli-nome').value   = c.nome || '';
  document.getElementById('cli-ddi').value    = c.ddi || '+55';
  document.getElementById('cli-cel').value    = c.celular || '';
  document.getElementById('cli-tipo').value   = c.tipoPessoa || '';
  document.getElementById('cli-cpf').value    = c.cpf || '';
  document.getElementById('cli-nasc').value   = c.dataNascimento || '';
  document.getElementById('cli-email').value  = c.email || '';
  document.getElementById('cli-cep').value    = c.cep || '';
  document.getElementById('cli-rua').value    = c.rua || '';
  document.getElementById('cli-num').value    = c.numero || '';
  document.getElementById('cli-comp').value   = c.complemento || '';
  document.getElementById('cli-bairro').value = c.bairro || '';
  document.getElementById('cli-uf').value     = c.estado || '';
  document.getElementById('cli-cidade').value = c.cidade || '';
  document.getElementById('cli-rede').value   = c.redeSocial || '';
  document.getElementById('cli-obs').value    = c.observacoesSaude || '';
  document.getElementById('btn-salvar-cliente').textContent = 'Salvar alterações';
  irPara('pagina-cadastro-cliente');
}

document.getElementById('btn-novo-cliente')?.addEventListener('click', () => {
  document.getElementById('form-cliente').reset();
  document.getElementById('cliente-id').value = '';
  document.getElementById('btn-salvar-cliente').textContent = 'Cadastrar';
});

document.getElementById('form-cliente')?.addEventListener('submit', async e => {
  e.preventDefault();
  const id = document.getElementById('cliente-id').value;
  const body = {
    nome: document.getElementById('cli-nome').value,
    ddi: document.getElementById('cli-ddi').value,
    celular: document.getElementById('cli-cel').value,
    tipoPessoa: document.getElementById('cli-tipo').value || null,
    cpf: document.getElementById('cli-cpf').value,
    dataNascimento: document.getElementById('cli-nasc').value || null,
    email: document.getElementById('cli-email').value,
    cep: document.getElementById('cli-cep').value,
    rua: document.getElementById('cli-rua').value,
    numero: document.getElementById('cli-num').value,
    complemento: document.getElementById('cli-comp').value,
    bairro: document.getElementById('cli-bairro').value,
    estado: document.getElementById('cli-uf').value,
    cidade: document.getElementById('cli-cidade').value,
    redeSocial: document.getElementById('cli-rede').value,
    observacoesSaude: document.getElementById('cli-obs').value
  };
  const url    = id ? `/api/clientes/${id}` : '/api/clientes';
  const method = id ? 'PUT' : 'POST';
  const res = await api(url, method, body);
  if (res?.ok) irPara('pagina-clientes');
});

// ── SERVIÇOS ──────────────────────────────────────────────────
async function carregarServicos(q = '') {
  const res = await api('/api/servicos' + (q ? `?q=${encodeURIComponent(q)}` : ''));
  if (!res) return;
  const lista = await res.json();
  const ul = document.getElementById('lista-servicos');
  if (!lista.length) { ul.innerHTML = '<li class="cartao-lista">Nenhum serviço cadastrado.</li>'; return; }
  ul.innerHTML = lista.map(s => `
    <li class="cartao-lista">
      <div>
        <strong>${s.nome}</strong>
        <div class="texto-menor">${s.valor != null ? brl(s.valor) : '—'} ${s.tempoMinutos ? '· ' + s.tempoMinutos + ' min' : ''}</div>
      </div>
      <div class="acoes-cartao">
        <button class="link-menor" onclick="editarServico(${s.id})">editar</button>
        <button class="botao-icone" onclick="deletarServico(${s.id})" aria-label="Excluir">🗑️</button>
      </div>
    </li>`).join('');
}

document.getElementById('busca-servicos')?.addEventListener('input', e => carregarServicos(e.target.value));

async function deletarServico(id) {
  if (!confirm('Excluir este serviço?')) return;
  await api(`/api/servicos/${id}`, 'DELETE');
  carregarServicos();
}

async function editarServico(id) {
  const res = await api(`/api/servicos/${id}`);
  if (!res) return;
  const s = await res.json();
  document.getElementById('servico-id').value  = id;
  document.getElementById('srv-nome').value    = s.nome || '';
  document.getElementById('srv-valor').value   = s.valor || '';
  document.getElementById('srv-tempo').value   = s.tempoMinutos || '';
  irPara('pagina-cadastrar-servico');
}

document.getElementById('form-servico')?.addEventListener('submit', async e => {
  e.preventDefault();
  const id = document.getElementById('servico-id').value;

  const valorRaw = document.getElementById('srv-valor').value.trim();
  const tempoRaw = document.getElementById('srv-tempo').value.trim();

  const qtds = [...document.querySelectorAll('[name="desc-qtd"]')].map(i => i.value.trim()).filter(Boolean);
  const pcts = [...document.querySelectorAll('[name="desc-pct"]')].map(i => i.value.trim()).filter(Boolean);
  const descontos = qtds
    .map((q, idx) => ({
      qtdSessoes: parseInt(q, 10),
      percentualDesconto: parseFloat((pcts[idx] || '0').replace(',', '.'))
    }))
    .filter(d => !isNaN(d.qtdSessoes));

  const body = {
    nome: document.getElementById('srv-nome').value.trim(),
    valor: valorRaw ? parseFloat(valorRaw.replace(',', '.')) : null,
    tempoMinutos: tempoRaw ? parseInt(tempoRaw, 10) : null,
    descontos
  };

  const url    = id ? `/api/servicos/${id}` : '/api/servicos';
  const method = id ? 'PUT' : 'POST';
  const res = await api(url, method, body);

  if (!res) return;
  if (res.ok) {
    irPara('pagina-servicos');
  } else {
    const err = await res.json().catch(() => ({}));
    alert('Erro ao salvar servico: ' + (err.message || err.erro || res.status));
  }
});

document.getElementById('adicionar-desconto')?.addEventListener('click', () => {
  const div = document.createElement('div');
  div.className = 'linha-desconto';
  div.innerHTML = `
    <div class="campo"><label>Qtd de sessões</label><input type="number" name="desc-qtd" placeholder="00" /></div>
    <div class="campo"><label>Desconto (%)</label><input type="text" name="desc-pct" placeholder="%" /></div>`;
  document.getElementById('container-descontos').appendChild(div);
});

// ── FORMAS DE PAGAMENTO ───────────────────────────────────────
async function carregarFormas() {
  const res = await api('/api/formas-pagamento');
  if (!res) return;
  const lista = await res.json();
  const ul = document.getElementById('lista-formas');
  if (!lista.length) { ul.innerHTML = '<li class="cartao-lista">Nenhuma forma cadastrada.</li>'; return; }
  ul.innerHTML = lista.map(f => `
    <li class="cartao-lista">
      <div>
        <strong>${f.nome}</strong>
        <div class="texto-menor">${f.possuiJuros ? (f.percentualJuros ? f.percentualJuros + '%' : '') + (f.custoTransacao ? ' + R$' + Number(f.custoTransacao).toFixed(2) : '') : 'Sem juros'}</div>
      </div>
      <div class="acoes-cartao">
        <button class="link-menor" onclick="editarForma(${f.id})">editar</button>
        <button class="botao-icone" onclick="deletarForma(${f.id})" aria-label="Excluir">🗑️</button>
      </div>
    </li>`).join('');
}

async function deletarForma(id) {
  if (!confirm('Excluir esta forma de pagamento?')) return;
  await api(`/api/formas-pagamento/${id}`, 'DELETE');
  carregarFormas();
}

async function editarForma(id) {
  const res = await api(`/api/formas-pagamento/${id}`);
  if (!res) return;
  // reutiliza a página de cadastro com dados preenchidos
  irPara('pagina-cadastrar-forma');
}

document.querySelectorAll('input[name="fp-juros"]').forEach(r => {
  r.addEventListener('change', () => {
    const bloco = document.querySelector('.bloco-juros');
    const sim   = document.querySelector('input[name="fp-juros"][value="sim"]')?.checked;
    bloco?.classList.toggle('oculto', !sim);
  });
});

document.getElementById('form-forma')?.addEventListener('submit', async e => {
  e.preventDefault();
  const id   = document.getElementById('forma-id').value;
  const juros = document.querySelector('input[name="fp-juros"]:checked')?.value === 'sim';
  const body = {
    nome: document.getElementById('fp-nome').value,
    possuiJuros: juros,
    percentualJuros: juros ? document.getElementById('fp-percentual').value || null : null,
    custoTransacao: juros ? document.getElementById('fp-custo').value || null : null
  };
  const url    = id ? `/api/formas-pagamento/${id}` : '/api/formas-pagamento';
  const method = id ? 'PUT' : 'POST';
  const res = await api(url, method, body);
  if (res?.ok) irPara('pagina-formas-lista');
});

// ── Helpers: preencher selects ────────────────────────────────
async function getServicos() {
  const res = await api('/api/servicos'); if (!res) return [];
  return res.json();
}
async function getFormas() {
  const res = await api('/api/formas-pagamento'); if (!res) return [];
  return res.json();
}
async function getClientes() {
  const res = await api('/api/clientes'); if (!res) return [];
  return res.json();
}

function popularSelect(selId, items, valorKey = 'id', labelKey = 'nome') {
  const sel = document.getElementById(selId);
  if (!sel) return;
  const val = sel.value;
  sel.innerHTML = `<option value="">Selecione</option>` +
    items.map(i => `<option value="${i[valorKey]}">${i[labelKey]}</option>`).join('');
  if (val) sel.value = val;
}

function popularDatalist(dlId, hiddenId, items) {
  const dl = document.getElementById(dlId);
  if (!dl) return;
  dl.innerHTML = items.map(c => `<option value="${c.nome}" data-id="${c.id}">`).join('');
  const input = dl.previousElementSibling;
  if (input && hiddenId) {
    input.addEventListener('change', () => {
      const opt = [...dl.options].find(o => o.value === input.value);
      const hid = document.getElementById(hiddenId);
      if (hid) hid.value = opt ? opt.dataset.id : '';
    });
  }
}

async function preencherSelectsPresenca() {
  const [servicos, clientes] = await Promise.all([getServicos(), getClientes()]);
  popularSelect('rp-servico', servicos);
  popularDatalist('lista-clientes-datalist', 'rp-cliente-id', clientes);
}

async function preencherSelectsEntrada() {
  const [servicos, formas, clientes] = await Promise.all([getServicos(), getFormas(), getClientes()]);
  popularSelect('re-servico', servicos);
  popularSelect('re-forma', formas);
  popularDatalist('datalist-clientes-entrada', 're-cliente-id', clientes);
  // Calcular valor ao mudar serviço/qtd/desconto
  ['re-servico', 're-qtd', 're-desc'].forEach(id => {
    document.getElementById(id)?.addEventListener('change', calcularEntrada);
  });
}

async function preencherSelectsSaida() {
  const formas = await getFormas();
  popularSelect('rs-forma', formas);
}

function calcularEntrada() {
  const selId = document.getElementById('re-servico')?.value;
  const qtd   = parseInt(document.getElementById('re-qtd')?.value) || 0;
  const desc  = parseFloat(document.getElementById('re-desc')?.value) || 0;
  // Busca valor do serviço nas options
  const opt = document.getElementById('re-servico')?.selectedOptions[0];
  // Para simplificar sem atributos extras, deixamos o usuário preencher manualmente
  const totalEl = document.getElementById('re-total');
  if (totalEl && totalEl.value === '' && qtd === 0) return;
}

// ── PRESENÇA ──────────────────────────────────────────────────
document.getElementById('form-presenca')?.addEventListener('submit', async e => {
  e.preventDefault();
  const body = {
    servicoId: document.getElementById('rp-servico').value || null,
    clienteId: document.getElementById('rp-cliente-id').value || null,
    data: document.getElementById('rp-data').value
  };
  const res = await api('/api/presencas', 'POST', body);
  if (res?.ok) { alert('Presença registrada!'); e.target.reset(); }
});

// ── SESSÕES PENDENTES ─────────────────────────────────────────
async function carregarSessoesPendentes(filtro = '') {
  const res = await api('/api/presencas/sessoes-pendentes' + (filtro ? `?cliente=${encodeURIComponent(filtro)}` : ''));
  if (!res) return;
  const lista = await res.json();
  const tbody = document.getElementById('tbody-sessoes');
  if (!lista.length) { tbody.innerHTML = '<tr><td colspan="6">Nenhuma sessão pendente.</td></tr>'; document.getElementById('total-pendentes').textContent = '0'; return; }
  tbody.innerHTML = lista.map((s, i) => `
    <tr class="${i % 2 === 1 ? 'linha-zebra' : ''}">
      <td>${fmtData(s.dataCompra)}</td>
      <td>${s.nomeServico}</td>
      <td>${s.nomeCliente}</td>
      <td>${s.sessoesPagas}</td>
      <td>${s.sessoesUtilizadas}</td>
      <td>${s.sessoesPendentes}</td>
    </tr>`).join('');
  const total = lista.reduce((acc, s) => acc + s.sessoesPendentes, 0);
  document.getElementById('total-pendentes').textContent = total;
}

document.getElementById('form-filtro-sessoes')?.addEventListener('submit', e => {
  e.preventDefault();
  carregarSessoesPendentes(document.getElementById('filtro-cliente-sessoes').value);
});

document.getElementById('baixar-csv-sessoes')?.addEventListener('click', async () => {
  const res = await api('/api/presencas/sessoes-pendentes'); if (!res) return;
  const lista = await res.json();
  baixarCSV('sessoes_pendentes',
    ['data_compra','servico','cliente','pagas','utilizadas','pendentes'],
    lista.map(s => [fmtData(s.dataCompra), s.nomeServico, s.nomeCliente, s.sessoesPagas, s.sessoesUtilizadas, s.sessoesPendentes]));
});

// ── ENTRADA ───────────────────────────────────────────────────
document.getElementById('form-entrada')?.addEventListener('submit', async e => {
  e.preventDefault();
  const body = {
    servicoId: document.getElementById('re-servico').value || null,
    clienteId: document.getElementById('re-cliente-id').value || null,
    formaPagamentoId: document.getElementById('re-forma').value || null,
    qtdSessoes: document.getElementById('re-qtd').value || null,
    percentualDesconto: document.getElementById('re-desc').value || null,
    valorTotal: document.getElementById('re-total').value || null,
    data: document.getElementById('re-data').value,
    notaFiscalEmitida: document.querySelector('input[name="re-nf"]:checked')?.value === 'sim',
    primeiraSessaoRealizada: document.querySelector('input[name="re-s1"]:checked')?.value === 'sim'
  };
  const res = await api('/api/entradas', 'POST', body);
  if (res?.ok) { alert('Entrada registrada!'); document.getElementById('form-entrada').reset(); irPara('pagina-extrato-entradas'); }
});

// ── SAÍDA ─────────────────────────────────────────────────────
document.getElementById('form-saida')?.addEventListener('submit', async e => {
  e.preventDefault();
  const body = {
    data: document.getElementById('rs-data').value,
    valor: document.getElementById('rs-valor').value,
    formaPagamentoId: document.getElementById('rs-forma').value || null,
    descricao: document.getElementById('rs-desc').value
  };
  const res = await api('/api/saidas', 'POST', body);
  if (res?.ok) { alert('Saída registrada!'); document.getElementById('form-saida').reset(); irPara('pagina-extrato-saidas'); }
});

// ── TRANSFERÊNCIA ─────────────────────────────────────────────
document.getElementById('form-transf')?.addEventListener('submit', async e => {
  e.preventDefault();
  const body = {
    data: document.getElementById('rt-data').value,
    valor: document.getElementById('rt-valor').value,
    observacao: document.getElementById('rt-obs').value
  };
  const res = await api('/api/transferencias', 'POST', body);
  if (res?.ok) { alert('Transferência registrada!'); document.getElementById('form-transf').reset(); irPara('pagina-extrato-transferencias'); }
});

// ── EXTRATO ENTRADAS ──────────────────────────────────────────
async function carregarEntradas(ini = '', fim = '') {
  let url = '/api/entradas';
  if (ini && fim) url += `?inicio=${ini}&fim=${fim}`;
  const res = await api(url); if (!res) return;
  const lista = await res.json();
  const tbody = document.getElementById('tbody-entradas');
  let total = 0;
  tbody.innerHTML = lista.map((e, i) => {
    total += Number(e.valorTotal || 0);
    return `<tr class="${i % 2 === 1 ? 'linha-zebra' : ''}">
      <td>${fmtData(e.data)}</td>
      <td>${e.servico?.nome || '—'}</td>
      <td>${e.cliente?.nome || '—'}</td>
      <td>${e.qtdSessoes || '—'}</td>
      <td>${e.formaPagamento?.nome || '—'}</td>
      <td class="alinha-direita">${brl(e.valorTotal)}</td>
      <td><button class="botao-icone" onclick="deletarEntrada(${e.id})" aria-label="Excluir">🗑️</button></td>
    </tr>`;
  }).join('') || '<tr><td colspan="7">Nenhum registro.</td></tr>';
  document.getElementById('total-entradas').textContent = brl(total);
}

async function deletarEntrada(id) {
  if (!confirm('Excluir esta entrada?')) return;
  await api(`/api/entradas/${id}`, 'DELETE');
  carregarEntradas();
}

document.getElementById('form-filtro-entradas')?.addEventListener('submit', e => {
  e.preventDefault();
  carregarEntradas(document.getElementById('ent-ini').value, document.getElementById('ent-fim').value);
});

document.getElementById('baixar-csv-entradas')?.addEventListener('click', async () => {
  const res = await api('/api/entradas'); if (!res) return;
  const lista = await res.json();
  baixarCSV('extrato_entradas',
    ['data','servico','cliente','sessoes','pagamento','valor'],
    lista.map(e => [fmtData(e.data), e.servico?.nome, e.cliente?.nome, e.qtdSessoes, e.formaPagamento?.nome, e.valorTotal]));
});

// ── EXTRATO SAÍDAS ────────────────────────────────────────────
async function carregarSaidas(ini = '', fim = '') {
  let url = '/api/saidas';
  if (ini && fim) url += `?inicio=${ini}&fim=${fim}`;
  const res = await api(url); if (!res) return;
  const lista = await res.json();
  const tbody = document.getElementById('tbody-saidas');
  let total = 0;
  tbody.innerHTML = lista.map((s, i) => {
    total += Number(s.valor || 0);
    return `<tr class="${i % 2 === 1 ? 'linha-zebra' : ''}">
      <td>${fmtData(s.data)}</td>
      <td>${s.descricao || '—'}</td>
      <td>${s.formaPagamento?.nome || '—'}</td>
      <td class="alinha-direita">${brl(s.valor)}</td>
      <td><button class="botao-icone" onclick="deletarSaida(${s.id})" aria-label="Excluir">🗑️</button></td>
    </tr>`;
  }).join('') || '<tr><td colspan="5">Nenhum registro.</td></tr>';
  document.getElementById('total-saidas').textContent = brl(total);
}

async function deletarSaida(id) {
  if (!confirm('Excluir esta saída?')) return;
  await api(`/api/saidas/${id}`, 'DELETE');
  carregarSaidas();
}

document.getElementById('form-filtro-saidas')?.addEventListener('submit', e => {
  e.preventDefault();
  carregarSaidas(document.getElementById('sai-ini').value, document.getElementById('sai-fim').value);
});

document.getElementById('baixar-csv-saidas')?.addEventListener('click', async () => {
  const res = await api('/api/saidas'); if (!res) return;
  const lista = await res.json();
  baixarCSV('extrato_saidas',
    ['data','descricao','pagamento','valor'],
    lista.map(s => [fmtData(s.data), s.descricao, s.formaPagamento?.nome, s.valor]));
});

// ── EXTRATO TRANSFERÊNCIAS ────────────────────────────────────
async function carregarTransferencias(ini = '', fim = '') {
  let url = '/api/transferencias';
  if (ini && fim) url += `?inicio=${ini}&fim=${fim}`;
  const res = await api(url); if (!res) return;
  const lista = await res.json();
  const tbody = document.getElementById('tbody-transf');
  let total = 0;
  tbody.innerHTML = lista.map((t, i) => {
    total += Number(t.valor || 0);
    return `<tr class="${i % 2 === 1 ? 'linha-zebra' : ''}">
      <td>${fmtData(t.data)}</td>
      <td>${t.observacao || '—'}</td>
      <td class="alinha-direita">${brl(t.valor)}</td>
      <td><button class="botao-icone" onclick="deletarTransf(${t.id})" aria-label="Excluir">🗑️</button></td>
    </tr>`;
  }).join('') || '<tr><td colspan="4">Nenhum registro.</td></tr>';
  document.getElementById('total-transf').textContent = brl(total);
}

async function deletarTransf(id) {
  if (!confirm('Excluir esta transferência?')) return;
  await api(`/api/transferencias/${id}`, 'DELETE');
  carregarTransferencias();
}

document.getElementById('form-filtro-transf')?.addEventListener('submit', e => {
  e.preventDefault();
  carregarTransferencias(document.getElementById('tr-ini').value, document.getElementById('tr-fim').value);
});

document.getElementById('baixar-csv-transferencias')?.addEventListener('click', async () => {
  const res = await api('/api/transferencias'); if (!res) return;
  const lista = await res.json();
  baixarCSV('extrato_transferencias',
    ['data','observacao','valor'],
    lista.map(t => [fmtData(t.data), t.observacao, t.valor]));
});

// ── EXTRATO GERAL ─────────────────────────────────────────────
async function carregarExtratoGeral(ini = '', fim = '') {
  const [resE, resS, resT] = await Promise.all([
    api('/api/entradas' + (ini && fim ? `?inicio=${ini}&fim=${fim}` : '')),
    api('/api/saidas' + (ini && fim ? `?inicio=${ini}&fim=${fim}` : '')),
    api('/api/transferencias' + (ini && fim ? `?inicio=${ini}&fim=${fim}` : ''))
  ]);
  if (!resE || !resS || !resT) return;
  const [entradas, saidas, transf] = await Promise.all([resE.json(), resS.json(), resT.json()]);

  const itens = [
    ...entradas.map(e => ({ data: e.data, tipo: 'Entrada', desc: e.servico?.nome || '—', parte: e.cliente?.nome || '—', pagto: e.formaPagamento?.nome || '—', valor: Number(e.valorTotal || 0) })),
    ...saidas.map(s => ({ data: s.data, tipo: 'Saída', desc: s.descricao || '—', parte: '—', pagto: s.formaPagamento?.nome || '—', valor: -Number(s.valor || 0) })),
    ...transf.map(t => ({ data: t.data, tipo: 'Transferência', desc: t.observacao || '—', parte: '—', pagto: '—', valor: -Number(t.valor || 0) }))
  ].sort((a, b) => (b.data || '').localeCompare(a.data || ''));

  const tbody = document.getElementById('tbody-geral');
  let saldo = 0;
  tbody.innerHTML = itens.map((item, i) => {
    saldo += item.valor;
    const cor = item.valor >= 0 ? 'color:#2a7a5a' : 'color:#c0392b';
    return `<tr class="${i % 2 === 1 ? 'linha-zebra' : ''}">
      <td>${fmtData(item.data)}</td>
      <td>${item.tipo}</td>
      <td>${item.desc}</td>
      <td>${item.parte}</td>
      <td>${item.pagto}</td>
      <td class="alinha-direita" style="${cor}">${item.valor >= 0 ? '+' : ''}${brl(item.valor)}</td>
    </tr>`;
  }).join('') || '<tr><td colspan="6">Nenhum registro.</td></tr>';
  const totalEl = document.getElementById('total-geral');
  totalEl.textContent = brl(saldo);
  totalEl.style.color = saldo >= 0 ? '#2a7a5a' : '#c0392b';
}

document.getElementById('form-filtro-geral')?.addEventListener('submit', e => {
  e.preventDefault();
  carregarExtratoGeral(document.getElementById('ger-ini').value, document.getElementById('ger-fim').value);
});

document.getElementById('baixar-csv-geral')?.addEventListener('click', async () => {
  const [resE, resS, resT] = await Promise.all([api('/api/entradas'), api('/api/saidas'), api('/api/transferencias')]);
  const [ent, sai, tr] = await Promise.all([resE.json(), resS.json(), resT.json()]);
  const linhas = [
    ...ent.map(e => [fmtData(e.data),'Entrada',e.servico?.nome,e.cliente?.nome,e.formaPagamento?.nome,'+'+e.valorTotal]),
    ...sai.map(s => [fmtData(s.data),'Saída',s.descricao,'—',s.formaPagamento?.nome,'-'+s.valor]),
    ...tr.map(t => [fmtData(t.data),'Transferência',t.observacao,'—','—','-'+t.valor])
  ].sort((a,b) => b[0].localeCompare(a[0]));
  baixarCSV('extrato_geral', ['data','tipo','descricao','cliente','pagamento','valor'], linhas);
});

// ── Inicialização ─────────────────────────────────────────────
(async function init() {
  // Inicializa datas do dashboard
  document.getElementById('dashboard-data-ini').value = primeiroDia();
  document.getElementById('dashboard-data-fim').value = hoje();

  // Restaura usuário do sessionStorage
  const userStr = sessionStorage.getItem('ec_usuario');
  if (userStr) {
    const user = JSON.parse(userStr);
    document.getElementById('nome-usuario-display').textContent = user.nome;
  }

  // Verifica sessão com o backend
  const res = await api('/api/auth/me');
  if (res?.ok) {
    const user = await res.json();
    sessionStorage.setItem('ec_usuario', JSON.stringify(user));
    document.getElementById('nome-usuario-display').textContent = user.nome;
    irPara('pagina-dashboard');
  } else {
    irPara('pagina-login');
  }
})();
