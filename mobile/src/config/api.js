export const API_URL = 'http://10.0.2.2:8080'; // emulador Android Studio → localhost da máquina

async function req(path, options = {}) {
  const res = await fetch(`${API_URL}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  const data = await res.json();
  if (!res.ok) throw new Error(data.erro || 'Erro desconhecido');
  return data;
}

export const api = {
  login: (usuario, senha) =>
    req('/api/login', { method: 'POST', body: JSON.stringify({ usuario, senha }) }),

  getClientes: () => req('/api/clientes'),

  criarCliente: (cliente) =>
    req('/api/clientes', { method: 'POST', body: JSON.stringify(cliente) }),

  editarCliente: (id, cliente) =>
    req(`/api/clientes/${id}`, { method: 'PUT', body: JSON.stringify(cliente) }),

  getProdutos: () => req('/api/produtos'),

  criarProduto: (produto) =>
    req('/api/produtos', { method: 'POST', body: JSON.stringify(produto) }),

  editarProduto: (id, produto) =>
    req(`/api/produtos/${id}`, { method: 'PUT', body: JSON.stringify(produto) }),

  getFornecedores: () => req('/api/fornecedores'),

  criarFornecedor: (fornecedor) =>
    req('/api/fornecedores', { method: 'POST', body: JSON.stringify(fornecedor) }),

  editarFornecedor: (id, fornecedor) =>
    req(`/api/fornecedores/${id}`, { method: 'PUT', body: JSON.stringify(fornecedor) }),

  getVendas: () => req('/api/vendas'),

  getVenda: (id) => req(`/api/vendas/${id}`),

  finalizarVenda: (dados) =>
    req('/api/vendas', { method: 'POST', body: JSON.stringify(dados) }),

  cancelarVenda: (id) =>
    req(`/api/vendas/${id}/cancelar`, { method: 'POST' }),

  getFuncionarios: () => req('/api/funcionarios'),

  criarFuncionario: (f) =>
    req('/api/funcionarios', { method: 'POST', body: JSON.stringify(f) }),

  editarFuncionario: (id, f) =>
    req(`/api/funcionarios/${id}`, { method: 'PUT', body: JSON.stringify(f) }),

  getMovimentacoes: (params = '') => req(`/api/movimentacoes${params ? '?' + params : ''}`),

  registrarMovimentacao: (dados) =>
    req('/api/movimentacoes', { method: 'POST', body: JSON.stringify(dados) }),

  getRelatorioEstoque: (abaixo = false) =>
    req(`/api/relatorios/estoque${abaixo ? '?abaixo=true' : ''}`),

  getRelatorioFinanceiro: (periodo = 'mes', dataIni = '', dataFim = '') => {
    let qs = `periodo=${periodo}`;
    if (dataIni) qs += `&data_ini=${dataIni}`;
    if (dataFim) qs += `&data_fim=${dataFim}`;
    return req(`/api/relatorios/financeiro?${qs}`);
  },

  resetSolicitar: (login) =>
    req('/api/reset/solicitar', { method: 'POST', body: JSON.stringify({ login }) }),

  resetVerificar: (id, codigo) =>
    req('/api/reset/verificar', { method: 'POST', body: JSON.stringify({ id, codigo }) }),

  resetConfirmar: (id, nova_senha) =>
    req('/api/reset/confirmar', { method: 'POST', body: JSON.stringify({ id, nova_senha }) }),
};
