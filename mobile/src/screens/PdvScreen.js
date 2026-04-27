import React, { useCallback, useState, useMemo } from 'react';
import {
  View, Text, FlatList, TouchableOpacity, TextInput,
  StyleSheet, ActivityIndicator, Alert, StatusBar, ScrollView, Modal,
} from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import { C } from '../config/colors';
import { api } from '../config/api';

const fmt = (v) => `R$ ${Number(v).toFixed(2).replace('.', ',')}`;

const PAGAMENTOS = ['Dinheiro', 'Cartão Débito', 'Cartão Crédito', 'PIX'];

export default function PdvScreen({ route }) {
  const operador = route.params?.funcionario?.nome ?? '';

  const [produtos,    setProdutos]    = useState([]);
  const [busca,       setBusca]       = useState('');
  const [selecionado, setSelecionado] = useState(null); // produto selecionado
  const [qtdInput,    setQtdInput]    = useState('1');
  const [carrinho,    setCarrinho]    = useState([]);
  const [tab,         setTab]         = useState('produtos');

  // Clientes
  const [clientes,          setClientes]          = useState([]);
  const [clienteSelecionado,setClienteSelecionado] = useState(null);
  const [modalCliente,      setModalCliente]       = useState(false);
  const [buscaCliente,      setBuscaCliente]       = useState('');

  // Totais / pagamento
  const [desconto,   setDesconto]   = useState('0');
  const [pagamento,  setPagamento]  = useState('Dinheiro');
  const [recebido,   setRecebido]   = useState('');
  const [observacao, setObservacao] = useState('');

  const [loading,     setLoading]     = useState(true);
  const [finalizando, setFinalizando] = useState(false);

  // ── Carregar produtos e clientes ─────────────────────────────────────────────
  const carregar = useCallback(() => {
    setLoading(true);
    Promise.all([api.getProdutos(), api.getClientes()])
      .then(([prods, clis]) => {
        setProdutos(prods.filter((p) => p.status === 'Ativo'));
        setClientes(clis.filter((c) => c.status === 'Ativo'));
      })
      .catch((e) => Alert.alert('Erro', e.message))
      .finally(() => setLoading(false));
  }, []);

  useFocusEffect(carregar);

  const produtosFiltrados = useMemo(() => {
    const q = busca.toLowerCase().trim();
    if (!q) return produtos;
    return produtos.filter(
      (p) =>
        p.nome.toLowerCase().includes(q) ||
        (p.codigo && p.codigo.toLowerCase().includes(q)),
    );
  }, [produtos, busca]);

  const clientesFiltrados = useMemo(() => {
    const q = buscaCliente.toLowerCase().trim();
    if (!q) return clientes;
    return clientes.filter((c) => c.nome.toLowerCase().includes(q) ||
      (c.documento && c.documento.includes(q)));
  }, [clientes, buscaCliente]);

  // ── Carrinho ─────────────────────────────────────────────────────────────────
  function adicionarAoCarrinho() {
    if (!selecionado) {
      Alert.alert('Atenção', 'Selecione um produto na lista.');
      return;
    }
    const qtd = parseFloat(qtdInput.replace(',', '.')) || 1;
    if (qtd <= 0) { Alert.alert('Atenção', 'Quantidade inválida.'); return; }

    const estoque = Number(selecionado.estoque_atual);
    if (estoque <= 0) { Alert.alert('Sem estoque', 'Produto sem estoque disponível.'); return; }

    setCarrinho((prev) => {
      const idx = prev.findIndex((i) => i.produtoId === selecionado.id);
      if (idx >= 0) {
        const novaQtd = prev[idx].quantidade + qtd;
        if (novaQtd > estoque) {
          Alert.alert('Estoque insuficiente', `Máximo disponível: ${estoque.toFixed(0)}`);
          return prev;
        }
        const updated = [...prev];
        updated[idx] = { ...updated[idx], quantidade: novaQtd };
        return updated;
      }
      if (qtd > estoque) {
        Alert.alert('Estoque insuficiente', `Máximo disponível: ${estoque.toFixed(0)}`);
        return prev;
      }
      return [
        ...prev,
        {
          produtoId:   selecionado.id,
          nome:        selecionado.nome,
          precoUnit:   Number(selecionado.preco_venda),
          quantidade:  qtd,
          estoqueDisp: estoque,
        },
      ];
    });
    setQtdInput('1');
  }

  function alterarQtd(produtoId, delta) {
    setCarrinho((prev) =>
      prev
        .map((item) => {
          if (item.produtoId !== produtoId) return item;
          const novaQtd = item.quantidade + delta;
          if (novaQtd <= 0) return null;
          if (novaQtd > item.estoqueDisp) {
            Alert.alert('Estoque insuficiente', `Máximo: ${item.estoqueDisp.toFixed(0)}`);
            return item;
          }
          return { ...item, quantidade: novaQtd };
        })
        .filter(Boolean),
    );
  }

  function removerItem(produtoId) {
    setCarrinho((prev) => prev.filter((i) => i.produtoId !== produtoId));
  }

  function limparCarrinho() {
    Alert.alert('Limpar carrinho', 'Deseja remover todos os itens?', [
      { text: 'Cancelar', style: 'cancel' },
      {
        text: 'Limpar', style: 'destructive',
        onPress: () => {
          setCarrinho([]);
          setDesconto('0');
          setRecebido('');
          setObservacao('');
          setClienteSelecionado(null);
          setPagamento('Dinheiro');
        },
      },
    ]);
  }

  // ── Cálculos ─────────────────────────────────────────────────────────────────
  const subtotal = useMemo(
    () => carrinho.reduce((acc, i) => acc + i.precoUnit * i.quantidade, 0),
    [carrinho],
  );

  const descontoVal = useMemo(() => {
    const pct = parseFloat(desconto) || 0;
    return subtotal * pct / 100;
  }, [subtotal, desconto]);

  const total = subtotal - descontoVal;

  const troco = useMemo(() => {
    if (pagamento !== 'Dinheiro') return null;
    const rec = parseFloat(recebido.replace(',', '.')) || 0;
    return rec > 0 ? rec - total : null;
  }, [pagamento, recebido, total]);

  // ── Finalizar ────────────────────────────────────────────────────────────────
  async function finalizarVenda() {
    if (carrinho.length === 0) {
      Alert.alert('Carrinho vazio', 'Adicione produtos antes de finalizar.');
      return;
    }
    if (pagamento === 'Dinheiro' && recebido) {
      const rec = parseFloat(recebido.replace(',', '.')) || 0;
      if (rec > 0 && rec < total) {
        Alert.alert('Atenção', 'Valor recebido menor que o total da venda.');
        return;
      }
    }

    Alert.alert(
      'Confirmar venda',
      `Total: ${fmt(total)}\nPagamento: ${pagamento}${troco != null && troco > 0 ? `\nTroco: ${fmt(troco)}` : ''}`,
      [
        { text: 'Cancelar', style: 'cancel' },
        { text: 'Confirmar', onPress: executarVenda },
      ],
    );
  }

  async function executarVenda() {
    setFinalizando(true);
    try {
      const dados = {
        itens: carrinho.map((i) => ({
          produto_id: i.produtoId,
          nome:       i.nome,
          preco_unit: i.precoUnit,
          quantidade: i.quantidade,
          estoque:    i.estoqueDisp,
        })),
        desconto_pct: parseFloat(desconto) || 0,
        pagamento,
        operador,
        cliente_id:   clienteSelecionado?.id ?? 0,
        cliente_nome: clienteSelecionado?.nome ?? '',
        observacao,
      };
      const res = await api.finalizarVenda(dados);
      const totalFmt = fmt(res.total ?? total);
      setCarrinho([]);
      setDesconto('0');
      setRecebido('');
      setObservacao('');
      setClienteSelecionado(null);
      setPagamento('Dinheiro');
      setSelecionado(null);
      setTab('produtos');
      carregar();
      Alert.alert('Venda finalizada!', `Total: ${totalFmt}\nPagamento: ${pagamento}`);
    } catch (e) {
      Alert.alert('Erro', e.message);
    } finally {
      setFinalizando(false);
    }
  }

  // ── Render ────────────────────────────────────────────────────────────────────
  return (
    <View style={s.container}>
      <StatusBar barStyle="dark-content" backgroundColor="#f0f2fa" />

      {/* ── Abas ── */}
      <View style={s.tabs}>
        <TouchableOpacity
          style={[s.tab, tab === 'produtos' && s.tabAtiva]}
          onPress={() => setTab('produtos')}>
          <Text style={[s.tabTxt, tab === 'produtos' && s.tabTxtAtiva]}>Produtos</Text>
        </TouchableOpacity>
        <TouchableOpacity
          style={[s.tab, tab === 'carrinho' && s.tabAtiva]}
          onPress={() => setTab('carrinho')}>
          <View style={s.tabRow}>
            <Text style={[s.tabTxt, tab === 'carrinho' && s.tabTxtAtiva]}>
              Carrinho
            </Text>
            {carrinho.length > 0 && (
              <View style={s.badge}>
                <Text style={s.badgeTxt}>{carrinho.length}</Text>
              </View>
            )}
          </View>
        </TouchableOpacity>
      </View>

      {/* ══════════════════════════════════ ABA PRODUTOS ══════════════════════════════════ */}
      {tab === 'produtos' && (
        <View style={{ flex: 1 }}>
          {/* Busca */}
          <View style={s.buscaWrap}>
            <TextInput
              style={s.buscaInput}
              placeholder="Buscar por código ou nome…"
              placeholderTextColor="#94a3b8"
              value={busca}
              onChangeText={(v) => { setBusca(v); setSelecionado(null); }}
              clearButtonMode="while-editing"
            />
          </View>

          {/* Cabeçalho de colunas */}
          <View style={s.colHeader}>
            <Text style={[s.colHdrTxt, { width: 60 }]}>Código</Text>
            <Text style={[s.colHdrTxt, { flex: 1 }]}>Nome</Text>
            <Text style={[s.colHdrTxt, { width: 80, textAlign: 'right' }]}>Preço</Text>
            <Text style={[s.colHdrTxt, { width: 64, textAlign: 'center' }]}>Estoque</Text>
          </View>

          {loading ? (
            <ActivityIndicator style={{ flex: 1 }} color={C.PRIMARIA} size="large" />
          ) : (
            <FlatList
              data={produtosFiltrados}
              keyExtractor={(p) => String(p.id)}
              contentContainerStyle={{ paddingBottom: 8 }}
              ListEmptyComponent={
                <Text style={s.vazio}>Nenhum produto ativo encontrado.</Text>
              }
              renderItem={({ item, index }) => {
                const emEstoque = Number(item.estoque_atual) > 0;
                const isSel = selecionado?.id === item.id;
                return (
                  <TouchableOpacity
                    onPress={() => { if (emEstoque) setSelecionado(item); }}
                    activeOpacity={0.7}
                    style={[
                      s.prodRow,
                      index % 2 === 0 ? s.rowPar : s.rowImpar,
                      isSel && s.rowSelecionado,
                      !emEstoque && { opacity: 0.45 },
                    ]}>
                    <Text style={[s.prodCelTxt, { width: 60 }]} numberOfLines={1}>
                      {item.codigo || '—'}
                    </Text>
                    <Text style={[s.prodNome, { flex: 1 }]} numberOfLines={1}>
                      {item.nome}
                    </Text>
                    <Text style={[s.prodCelTxt, { width: 80, textAlign: 'right' }]}>
                      {fmt(item.preco_venda)}
                    </Text>
                    <Text style={[s.prodCelTxt, { width: 64, textAlign: 'center' }]}>
                      {Number(item.estoque_atual).toFixed(0)} {item.unidade}
                    </Text>
                  </TouchableOpacity>
                );
              }}
            />
          )}

          {/* Barra inferior: Qtd + Adicionar */}
          <View style={s.addBar}>
            {selecionado && (
              <Text style={s.addBarNome} numberOfLines={1}>
                {selecionado.nome}
              </Text>
            )}
            <View style={s.addBarControls}>
              <Text style={s.addBarLabel}>Qtd:</Text>
              <TextInput
                style={s.qtdInputField}
                keyboardType="decimal-pad"
                value={qtdInput}
                onChangeText={setQtdInput}
                selectTextOnFocus
              />
              <TouchableOpacity
                style={[s.btnAdd, !selecionado && s.btnAddDisabled]}
                onPress={adicionarAoCarrinho}
                disabled={!selecionado}>
                <Text style={s.btnAddTxt}>+ Adicionar</Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      )}

      {/* ══════════════════════════════════ ABA CARRINHO ══════════════════════════════════ */}
      {tab === 'carrinho' && (
        <ScrollView contentContainerStyle={{ paddingBottom: 16 }}>

          {/* Cliente */}
          <View style={s.clienteBar}>
            <Text style={s.clienteLabel}>Cliente:</Text>
            <TouchableOpacity
              style={s.clienteSelector}
              onPress={() => { setBuscaCliente(''); setModalCliente(true); }}
              activeOpacity={0.7}>
              <Text style={clienteSelecionado ? s.clienteSelecionadoTxt : s.clientePlaceholder}
                numberOfLines={1}>
                {clienteSelecionado ? clienteSelecionado.nome : '(sem cliente)'}
              </Text>
              <Text style={s.clienteChevron}>▼</Text>
            </TouchableOpacity>
          </View>

          {/* Cabeçalho do carrinho */}
          <View style={s.colHeader}>
            <Text style={[s.colHdrTxt, { flex: 1 }]}>Produto</Text>
            <Text style={[s.colHdrTxt, { width: 80, textAlign: 'center' }]}>Qtd</Text>
            <Text style={[s.colHdrTxt, { width: 72, textAlign: 'right' }]}>Unit.</Text>
            <Text style={[s.colHdrTxt, { width: 72, textAlign: 'right' }]}>Subtotal</Text>
            <View style={{ width: 32 }} />
          </View>

          {carrinho.length === 0 ? (
            <Text style={s.vazio}>Carrinho vazio.{'\n'}Adicione produtos na aba Produtos.</Text>
          ) : (
            carrinho.map((item, index) => (
              <View
                key={item.produtoId}
                style={[s.cartRow, index % 2 === 0 ? s.rowPar : s.rowImpar]}>
                <Text style={[s.cartNome, { flex: 1 }]} numberOfLines={2}>
                  {item.nome}
                </Text>
                {/* Qtd com +/- */}
                <View style={[s.qtdRow, { width: 80 }]}>
                  <TouchableOpacity
                    style={s.qtdBtn}
                    onPress={() => alterarQtd(item.produtoId, -1)}>
                    <Text style={s.qtdBtnTxt}>−</Text>
                  </TouchableOpacity>
                  <Text style={s.qtdVal}>{item.quantidade % 1 === 0
                    ? item.quantidade.toFixed(0)
                    : item.quantidade.toFixed(1)}
                  </Text>
                  <TouchableOpacity
                    style={s.qtdBtn}
                    onPress={() => alterarQtd(item.produtoId, +1)}>
                    <Text style={s.qtdBtnTxt}>+</Text>
                  </TouchableOpacity>
                </View>
                <Text style={[s.cartCelTxt, { width: 72, textAlign: 'right' }]}>
                  {fmt(item.precoUnit)}
                </Text>
                <Text style={[s.cartCelTxt, { width: 72, textAlign: 'right', fontWeight: '600' }]}>
                  {fmt(item.precoUnit * item.quantidade)}
                </Text>
                <TouchableOpacity
                  style={s.remBtn}
                  onPress={() => removerItem(item.produtoId)}>
                  <Text style={s.remTxt}>×</Text>
                </TouchableOpacity>
              </View>
            ))
          )}

          {/* ── Painel de totais ── */}
          <View style={s.totaisCard}>
            {/* Subtotal */}
            <View style={s.totaisRow}>
              <Text style={s.totaisLabel}>Subtotal:</Text>
              <Text style={s.totaisVal}>{fmt(subtotal)}</Text>
            </View>

            {/* Desconto */}
            <View style={[s.totaisRow, { alignItems: 'center' }]}>
              <Text style={s.totaisLabel}>Desconto:</Text>
              <View style={s.descontoRow}>
                <TextInput
                  style={s.descontoInput}
                  keyboardType="decimal-pad"
                  value={desconto}
                  onChangeText={setDesconto}
                  selectTextOnFocus
                />
                <Text style={s.descontoPct}>%  =  </Text>
                <Text style={s.descontoVal}>{fmt(descontoVal)}</Text>
              </View>
            </View>

            <View style={s.separador} />

            {/* Total */}
            <View style={s.totaisRow}>
              <Text style={s.totalLabel}>TOTAL:</Text>
              <Text style={s.totalVal}>{fmt(total)}</Text>
            </View>

            <View style={s.separador} />

            {/* Pagamento */}
            <Text style={s.secaoTitulo}>Pagamento:</Text>
            <View style={s.pagGrid}>
              {PAGAMENTOS.map((p) => (
                <TouchableOpacity
                  key={p}
                  style={s.pagOpcao}
                  onPress={() => { setPagamento(p); setRecebido(''); }}
                  activeOpacity={0.7}>
                  <View style={s.radio}>
                    {pagamento === p && <View style={s.radioDot} />}
                  </View>
                  <Text style={[s.pagTxt, pagamento === p && s.pagTxtAtiva]}>{p}</Text>
                </TouchableOpacity>
              ))}
            </View>

            {/* Troco (só Dinheiro) */}
            {pagamento === 'Dinheiro' && (
              <View style={s.trocoCard}>
                <View style={[s.totaisRow, { alignItems: 'center' }]}>
                  <Text style={s.totaisLabel}>Valor recebido:</Text>
                  <TextInput
                    style={s.recebidoInput}
                    keyboardType="decimal-pad"
                    placeholder="0,00"
                    placeholderTextColor="#aaa"
                    value={recebido}
                    onChangeText={setRecebido}
                  />
                </View>
                <View style={s.totaisRow}>
                  <Text style={s.totaisLabel}>Troco:</Text>
                  <Text style={[s.totaisVal, {
                    color: troco == null ? '#94a3b8'
                      : troco >= 0 ? '#22c55e' : '#ef4444',
                    fontWeight: 'bold',
                  }]}>
                    {troco == null ? '---' : fmt(Math.max(troco, 0))}
                  </Text>
                </View>
              </View>
            )}

            <View style={s.separador} />

            {/* Observação */}
            <Text style={s.secaoTitulo}>Observação:</Text>
            <TextInput
              style={s.obsInput}
              placeholder="Opcional"
              placeholderTextColor="#aaa"
              value={observacao}
              onChangeText={setObservacao}
              multiline
            />

            {/* Botões */}
            <View style={s.botoesRow}>
              <TouchableOpacity style={s.btnLimpar} onPress={limparCarrinho}>
                <Text style={s.btnLimparTxt}>Limpar</Text>
              </TouchableOpacity>
              <TouchableOpacity
                style={[s.btnFinalizar, finalizando && { opacity: 0.7 }]}
                onPress={finalizarVenda}
                disabled={finalizando}>
                {finalizando
                  ? <ActivityIndicator color="#fff" />
                  : <Text style={s.btnFinalizarTxt}>Finalizar Venda</Text>}
              </TouchableOpacity>
            </View>
          </View>
        </ScrollView>
      )}

      {/* ── Modal seleção de cliente ── */}
      <Modal visible={modalCliente} animationType="slide" transparent>
        <View style={s.modalOverlay}>
          <View style={s.modalCard}>
            <Text style={s.modalTitulo}>Selecionar Cliente</Text>
            <TextInput
              style={s.modalBusca}
              placeholder="Buscar por nome ou documento..."
              placeholderTextColor="#94a3b8"
              value={buscaCliente}
              onChangeText={setBuscaCliente}
              autoFocus
            />
            <FlatList
              data={[null, ...clientesFiltrados]}
              keyExtractor={(c) => c ? String(c.id) : 'sem'}
              style={{ maxHeight: 320 }}
              keyboardShouldPersistTaps="handled"
              renderItem={({ item, index }) => (
                <TouchableOpacity
                  style={[
                    s.clienteOpcao,
                    index % 2 === 0 ? s.rowPar : s.rowImpar,
                    (item === null ? !clienteSelecionado : clienteSelecionado?.id === item?.id)
                      && s.clienteOpcaoAtiva,
                  ]}
                  onPress={() => {
                    setClienteSelecionado(item);
                    setModalCliente(false);
                    setBuscaCliente('');
                  }}>
                  <Text style={s.clienteOpcaoTxt}>
                    {item ? item.nome : '(Sem cliente)'}
                  </Text>
                  {item?.documento ? (
                    <Text style={s.clienteOpcaoDoc}>{item.documento}</Text>
                  ) : null}
                </TouchableOpacity>
              )}
            />
            <TouchableOpacity
              style={s.modalBtnFechar}
              onPress={() => { setModalCliente(false); setBuscaCliente(''); }}>
              <Text style={s.modalBtnFecharTxt}>Cancelar</Text>
            </TouchableOpacity>
          </View>
        </View>
      </Modal>
    </View>
  );
}

const s = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#f0f2fa' },

  // ── Abas ──────────────────────────────────────────────────────────────────
  tabs: {
    flexDirection: 'row', backgroundColor: '#fff',
    borderBottomWidth: 1, borderBottomColor: '#e2e8f0',
  },
  tab:         { flex: 1, paddingVertical: 13, alignItems: 'center' },
  tabAtiva:    { borderBottomWidth: 3, borderBottomColor: C.PRIMARIA },
  tabRow:      { flexDirection: 'row', alignItems: 'center', gap: 6 },
  tabTxt:      { fontSize: 14, fontWeight: '600', color: '#94a3b8' },
  tabTxtAtiva: { color: C.PRIMARIA },
  badge: {
    backgroundColor: C.PRIMARIA, borderRadius: 10,
    paddingHorizontal: 6, paddingVertical: 1,
  },
  badgeTxt: { color: '#fff', fontSize: 11, fontWeight: 'bold' },

  // ── Busca ──────────────────────────────────────────────────────────────────
  buscaWrap: {
    backgroundColor: '#fff', paddingHorizontal: 12, paddingVertical: 8,
    borderBottomWidth: 1, borderBottomColor: '#e2e8f0',
  },
  buscaInput: {
    backgroundColor: '#f0f2fa', borderRadius: 8,
    borderWidth: 1, borderColor: '#dde1f0',
    paddingHorizontal: 12, paddingVertical: 8,
    fontSize: 14, color: '#1e1e3c',
  },

  // ── Cabeçalho de colunas ───────────────────────────────────────────────────
  colHeader: {
    flexDirection: 'row', alignItems: 'center',
    backgroundColor: C.PRIMARIA,
    paddingHorizontal: 12, paddingVertical: 10,
  },
  colHdrTxt: { color: '#fff', fontWeight: 'bold', fontSize: 12 },

  // ── Linhas de produto ──────────────────────────────────────────────────────
  prodRow: {
    flexDirection: 'row', alignItems: 'center',
    paddingHorizontal: 12, paddingVertical: 11,
    borderBottomWidth: 1, borderBottomColor: '#e8eaf0',
  },
  rowPar:         { backgroundColor: '#f8f9ff' },
  rowImpar:       { backgroundColor: '#ffffff' },
  rowSelecionado: { backgroundColor: C.PRIMARIA + '22', borderLeftWidth: 3, borderLeftColor: C.PRIMARIA },
  prodNome:       { fontSize: 13, fontWeight: '600', color: '#1e1e3c' },
  prodCelTxt:     { fontSize: 12, color: '#1e1e3c' },

  // ── Barra de adição ────────────────────────────────────────────────────────
  addBar: {
    backgroundColor: '#fff',
    borderTopWidth: 1, borderTopColor: '#e2e8f0',
    paddingHorizontal: 12, paddingTop: 8, paddingBottom: 10,
  },
  addBarNome: {
    fontSize: 12, color: C.PRIMARIA, fontWeight: '600',
    marginBottom: 6,
  },
  addBarControls: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  addBarLabel:    { fontSize: 13, fontWeight: '600', color: '#1e1e3c' },
  qtdInputField: {
    backgroundColor: '#f0f2fa', borderRadius: 8,
    borderWidth: 1, borderColor: '#dde1f0',
    paddingHorizontal: 10, paddingVertical: 7,
    fontSize: 14, color: '#1e1e3c',
    width: 70, textAlign: 'center',
  },
  btnAdd: {
    flex: 1, backgroundColor: C.PRIMARIA,
    borderRadius: 8, paddingVertical: 10,
    alignItems: 'center',
  },
  btnAddDisabled: { backgroundColor: '#94a3b8' },
  btnAddTxt: { color: '#fff', fontWeight: 'bold', fontSize: 14 },

  // ── Cliente bar ────────────────────────────────────────────────────────────
  clienteBar: {
    flexDirection: 'row', alignItems: 'center', gap: 8,
    backgroundColor: '#fff', paddingHorizontal: 12, paddingVertical: 8,
    borderBottomWidth: 1, borderBottomColor: '#e2e8f0',
  },
  clienteLabel: { fontSize: 14, fontWeight: '600', color: '#1e1e3c' },
  clienteSelector: {
    flex: 1, flexDirection: 'row', alignItems: 'center',
    backgroundColor: '#f0f2fa', borderRadius: 8,
    borderWidth: 1, borderColor: '#dde1f0',
    paddingHorizontal: 10, paddingVertical: 9,
  },
  clienteSelecionadoTxt: { flex: 1, fontSize: 13, color: '#1e1e3c', fontWeight: '500' },
  clientePlaceholder:    { flex: 1, fontSize: 13, color: '#94a3b8' },
  clienteChevron:        { fontSize: 10, color: '#94a3b8', marginLeft: 4 },

  // ── Modal cliente ──────────────────────────────────────────────────────────
  modalOverlay: { flex: 1, backgroundColor: '#00000066', justifyContent: 'flex-end' },
  modalCard: {
    backgroundColor: '#fff',
    borderTopLeftRadius: 20, borderTopRightRadius: 20,
    padding: 16, paddingBottom: 24,
  },
  modalTitulo: { fontSize: 16, fontWeight: 'bold', color: '#1e1e3c', marginBottom: 10 },
  modalBusca: {
    backgroundColor: '#f0f2fa', borderRadius: 8,
    borderWidth: 1, borderColor: '#dde1f0',
    paddingHorizontal: 12, paddingVertical: 9,
    fontSize: 14, color: '#1e1e3c', marginBottom: 8,
  },
  clienteOpcao: {
    paddingHorizontal: 14, paddingVertical: 12,
    borderBottomWidth: 1, borderBottomColor: '#e8eaf0',
  },
  clienteOpcaoAtiva: { backgroundColor: C.PRIMARIA + '18' },
  clienteOpcaoTxt:   { fontSize: 14, fontWeight: '500', color: '#1e1e3c' },
  clienteOpcaoDoc:   { fontSize: 12, color: '#64748b', marginTop: 2 },
  modalBtnFechar: {
    marginTop: 12, backgroundColor: '#f0f2fa',
    borderRadius: 10, paddingVertical: 13, alignItems: 'center',
  },
  modalBtnFecharTxt: { color: '#64748b', fontWeight: 'bold', fontSize: 14 },

  // ── Linhas do carrinho ─────────────────────────────────────────────────────
  cartRow: {
    flexDirection: 'row', alignItems: 'center',
    paddingHorizontal: 12, paddingVertical: 10,
    borderBottomWidth: 1, borderBottomColor: '#e8eaf0',
  },
  cartNome:   { fontSize: 12, fontWeight: '600', color: '#1e1e3c' },
  cartCelTxt: { fontSize: 12, color: '#1e1e3c' },
  qtdRow:     { flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 4 },
  qtdBtn: {
    width: 24, height: 24, borderRadius: 5,
    backgroundColor: C.PRIMARIA + '22',
    alignItems: 'center', justifyContent: 'center',
  },
  qtdBtnTxt: { fontSize: 16, fontWeight: 'bold', color: C.PRIMARIA, lineHeight: 20 },
  qtdVal:    { fontSize: 13, fontWeight: 'bold', color: '#1e1e3c', minWidth: 20, textAlign: 'center' },
  remBtn: {
    width: 28, height: 28, borderRadius: 6,
    backgroundColor: '#ef444422',
    alignItems: 'center', justifyContent: 'center', marginLeft: 4,
  },
  remTxt: { fontSize: 16, fontWeight: 'bold', color: '#ef4444' },

  // ── Painel de totais ───────────────────────────────────────────────────────
  totaisCard: {
    backgroundColor: '#fff', margin: 12, borderRadius: 12,
    padding: 16, borderWidth: 1, borderColor: '#e2e8f0',
  },
  totaisRow:  { flexDirection: 'row', justifyContent: 'space-between', paddingVertical: 5 },
  totaisLabel:{ fontSize: 14, color: '#1e1e3c' },
  totaisVal:  { fontSize: 14, fontWeight: '600', color: '#1e1e3c' },

  descontoRow:  { flexDirection: 'row', alignItems: 'center' },
  descontoInput: {
    backgroundColor: '#f0f2fa', borderRadius: 6,
    borderWidth: 1, borderColor: '#dde1f0',
    paddingHorizontal: 8, paddingVertical: 3,
    fontSize: 13, color: '#1e1e3c',
    width: 52, textAlign: 'center',
  },
  descontoPct: { fontSize: 13, color: '#64748b', marginHorizontal: 4 },
  descontoVal: { fontSize: 13, color: '#64748b' },

  separador: { height: 1, backgroundColor: '#e2e8f0', marginVertical: 8 },

  totalLabel: { fontSize: 16, fontWeight: 'bold', color: '#1e1e3c' },
  totalVal:   { fontSize: 20, fontWeight: 'bold', color: C.PRIMARIA },

  secaoTitulo: { fontSize: 13, fontWeight: '600', color: '#1e1e3c', marginBottom: 8, marginTop: 2 },

  pagGrid: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  pagOpcao: { flexDirection: 'row', alignItems: 'center', gap: 6, width: '48%' },
  radio: {
    width: 16, height: 16, borderRadius: 8,
    borderWidth: 2, borderColor: C.PRIMARIA,
    alignItems: 'center', justifyContent: 'center',
  },
  radioDot:    { width: 8, height: 8, borderRadius: 4, backgroundColor: C.PRIMARIA },
  pagTxt:      { fontSize: 13, color: '#64748b' },
  pagTxtAtiva: { color: C.PRIMARIA, fontWeight: '600' },

  trocoCard: {
    backgroundColor: '#f0fdf4', borderRadius: 8,
    borderWidth: 1, borderColor: '#bbf7d0',
    padding: 10, marginTop: 8,
  },
  recebidoInput: {
    backgroundColor: '#fff', borderRadius: 6,
    borderWidth: 1, borderColor: '#dde1f0',
    paddingHorizontal: 10, paddingVertical: 4,
    fontSize: 14, color: '#1e1e3c',
    width: 100, textAlign: 'right',
  },

  obsInput: {
    backgroundColor: '#f0f2fa', borderRadius: 8,
    borderWidth: 1, borderColor: '#dde1f0',
    paddingHorizontal: 12, paddingVertical: 8,
    fontSize: 13, color: '#1e1e3c',
    height: 56, textAlignVertical: 'top',
    marginBottom: 12,
  },

  botoesRow: { flexDirection: 'row', gap: 10 },
  btnLimpar: {
    flex: 1, backgroundColor: '#64748b',
    borderRadius: 10, paddingVertical: 13, alignItems: 'center',
  },
  btnLimparTxt: { color: '#fff', fontWeight: 'bold', fontSize: 14 },
  btnFinalizar: {
    flex: 2, backgroundColor: '#22c55e',
    borderRadius: 10, paddingVertical: 13, alignItems: 'center',
  },
  btnFinalizarTxt: { color: '#fff', fontWeight: 'bold', fontSize: 15 },

  vazio: {
    color: '#64748b', textAlign: 'center',
    marginTop: 40, fontSize: 14, lineHeight: 22,
    paddingHorizontal: 20,
  },
});
