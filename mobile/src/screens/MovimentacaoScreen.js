import React, { useState, useCallback } from 'react';
import {
  View, Text, FlatList, TouchableOpacity, TextInput,
  StyleSheet, Modal, ActivityIndicator, Alert, ScrollView, StatusBar,
} from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import { C } from '../config/colors';
import { api } from '../config/api';

const MOTIVOS_ENTRADA = ['Compra', 'Devolução de venda', 'Ajuste de estoque', 'Outros'];
const MOTIVOS_SAIDA   = ['Venda', 'Perda/Avaria', 'Transferência', 'Ajuste de estoque', 'Outros'];

export default function MovimentacaoScreen({ route }) {
  const { funcionario } = route.params ?? {};
  const [tab,           setTab]           = useState('registrar');
  const [produtos,      setProdutos]      = useState([]);
  const [movs,          setMovs]          = useState([]);
  const [loading,       setLoading]       = useState(false);
  const [modalProd,     setModalProd]     = useState(false);
  const [buscaProd,     setBuscaProd]     = useState('');
  const [prodSel,       setProdSel]       = useState(null);
  const [tipo,          setTipo]          = useState('Entrada');
  const [motivo,        setMotivo]        = useState('');
  const [quantidade,    setQuantidade]    = useState('');
  const [observacao,    setObservacao]    = useState('');
  const [salvando,      setSalvando]      = useState(false);
  const [buscaHist,     setBuscaHist]     = useState('');

  useFocusEffect(useCallback(() => {
    setLoading(true);
    Promise.all([api.getProdutos(), api.getMovimentacoes()])
      .then(([prods, ms]) => { setProdutos(prods); setMovs(ms); })
      .catch((e) => Alert.alert('Erro', e.message))
      .finally(() => setLoading(false));
  }, []));

  const motivosAtuais = tipo === 'Entrada' ? MOTIVOS_ENTRADA : MOTIVOS_SAIDA;
  const prodsFiltrados = buscaProd.trim()
    ? produtos.filter((p) =>
        p.nome.toLowerCase().includes(buscaProd.toLowerCase()) ||
        (p.codigo && p.codigo.toLowerCase().includes(buscaProd.toLowerCase())))
    : produtos;

  const movsFiltradas = buscaHist.trim()
    ? movs.filter((m) =>
        m.produto_nome.toLowerCase().includes(buscaHist.toLowerCase()) ||
        m.tipo.toLowerCase().includes(buscaHist.toLowerCase()) ||
        m.operador.toLowerCase().includes(buscaHist.toLowerCase()))
    : movs;

  function limparForm() {
    setProdSel(null); setTipo('Entrada'); setMotivo('');
    setQuantidade(''); setObservacao('');
  }

  async function registrar() {
    if (!prodSel)          { Alert.alert('Aviso', 'Selecione um produto.');     return; }
    if (!motivo)           { Alert.alert('Aviso', 'Selecione o motivo.');       return; }
    const qtd = parseFloat(quantidade.replace(',', '.'));
    if (isNaN(qtd) || qtd <= 0) { Alert.alert('Aviso', 'Quantidade inválida.'); return; }

    setSalvando(true);
    try {
      await api.registrarMovimentacao({
        produto_id: prodSel.id,
        tipo,
        quantidade: qtd,
        motivo,
        observacao: observacao.trim(),
        operador: funcionario?.nome ?? '',
      });
      Alert.alert('Sucesso', 'Movimentação registrada!');
      limparForm();
      api.getMovimentacoes()
        .then(setMovs)
        .catch(() => {});
    } catch (e) {
      Alert.alert('Erro', e.message);
    } finally {
      setSalvando(false);
    }
  }

  function fmtQ(v) {
    return Number(v) % 1 === 0 ? Number(v).toFixed(0) : Number(v).toFixed(2);
  }

  return (
    <View style={s.container}>
      <StatusBar barStyle="dark-content" backgroundColor="#f0f2fa" />

      {/* Tabs */}
      <View style={s.tabs}>
        {['registrar', 'historico'].map((t) => (
          <TouchableOpacity
            key={t}
            style={[s.tab, tab === t && s.tabSel]}
            onPress={() => setTab(t)}>
            <Text style={[s.tabTxt, tab === t && s.tabTxtSel]}>
              {t === 'registrar' ? 'Registrar' : 'Histórico'}
            </Text>
          </TouchableOpacity>
        ))}
      </View>

      {tab === 'registrar' ? (
        <ScrollView contentContainerStyle={s.form} keyboardShouldPersistTaps="handled">
          {/* Produto */}
          <Text style={s.label}>Produto *</Text>
          <TouchableOpacity style={s.selector} onPress={() => setModalProd(true)} activeOpacity={0.7}>
            <Text style={prodSel ? s.selectorVal : s.selectorPh}>
              {prodSel ? `${prodSel.codigo ? prodSel.codigo + ' — ' : ''}${prodSel.nome}` : 'Toque para selecionar...'}
            </Text>
            <Text style={s.selectorArrow}>▼</Text>
          </TouchableOpacity>
          {prodSel && (
            <Text style={s.estoqueInfo}>Estoque atual: {fmtQ(prodSel.estoque_atual)} {prodSel.unidade}</Text>
          )}

          {/* Tipo */}
          <Text style={s.label}>Tipo *</Text>
          <View style={s.radioRow}>
            {['Entrada', 'Saida'].map((t) => (
              <TouchableOpacity
                key={t}
                style={[s.radioBtn, tipo === t && s.radioBtnSel]}
                onPress={() => { setTipo(t); setMotivo(''); }}
                activeOpacity={0.7}>
                <Text style={[s.radioTxt, tipo === t && s.radioTxtSel]}>
                  {t === 'Entrada' ? '↑ Entrada' : '↓ Saída'}
                </Text>
              </TouchableOpacity>
            ))}
          </View>

          {/* Motivo */}
          <Text style={s.label}>Motivo *</Text>
          <View style={s.radioRow}>
            {motivosAtuais.map((m) => (
              <TouchableOpacity
                key={m}
                style={[s.radioBtn, motivo === m && s.radioBtnSel]}
                onPress={() => setMotivo(m)}
                activeOpacity={0.7}>
                <Text style={[s.radioTxt, motivo === m && s.radioTxtSel]}>{m}</Text>
              </TouchableOpacity>
            ))}
          </View>

          {/* Quantidade */}
          <Text style={s.label}>Quantidade *</Text>
          <TextInput
            style={s.input}
            value={quantidade}
            onChangeText={setQuantidade}
            keyboardType="decimal-pad"
            placeholder="0"
            placeholderTextColor="#94a3b8"
          />

          {/* Observação */}
          <Text style={s.label}>Observação</Text>
          <TextInput
            style={[s.input, s.inputMulti]}
            value={observacao}
            onChangeText={setObservacao}
            multiline
            numberOfLines={3}
            placeholder="Opcional..."
            placeholderTextColor="#94a3b8"
          />

          <TouchableOpacity
            style={[s.btnReg, salvando && { opacity: 0.6 }]}
            onPress={registrar}
            disabled={salvando}
            activeOpacity={0.8}>
            {salvando
              ? <ActivityIndicator color="#fff" />
              : <Text style={s.btnRegTxt}>Registrar Movimentação</Text>}
          </TouchableOpacity>
        </ScrollView>
      ) : (
        <View style={{ flex: 1 }}>
          <View style={s.histTopBar}>
            <TextInput
              style={s.histBusca}
              placeholder="Filtrar por produto, tipo, operador..."
              placeholderTextColor="#94a3b8"
              value={buscaHist}
              onChangeText={setBuscaHist}
            />
          </View>
          {/* Cabeçalho */}
          <View style={s.thead}>
            <Text style={[s.th, { flex: 1 }]}>Produto</Text>
            <Text style={[s.th, { width: 52, textAlign: 'center' }]}>Tipo</Text>
            <Text style={[s.th, { width: 52, textAlign: 'right' }]}>Qtd</Text>
          </View>
          {loading
            ? <ActivityIndicator color={C.PRIMARIA} style={{ marginTop: 40 }} size="large" />
            : <FlatList
                data={movsFiltradas}
                keyExtractor={(item) => String(item.id)}
                renderItem={({ item, index }) => (
                  <View style={[s.row, index % 2 === 0 ? s.rowPar : s.rowImpar]}>
                    <View style={{ flex: 1 }}>
                      <Text style={s.prodNome} numberOfLines={1}>{item.produto_nome}</Text>
                      <Text style={s.meta}>{item.data} · {item.operador || '—'}</Text>
                      <Text style={s.meta}>{item.motivo}</Text>
                    </View>
                    <Text style={[s.tipoBadge, { backgroundColor: item.tipo === 'Entrada' ? '#22c55e' : '#ef4444' }]}>
                      {item.tipo === 'Entrada' ? '↑' : '↓'}
                    </Text>
                    <Text style={s.qtdTxt}>{fmtQ(item.quantidade)}</Text>
                  </View>
                )}
                ListEmptyComponent={<Text style={s.vazio}>Nenhuma movimentação.</Text>}
              />}
        </View>
      )}

      {/* Modal seleção de produto */}
      <Modal visible={modalProd} transparent animationType="slide">
        <View style={s.overlay}>
          <View style={s.modal}>
            <Text style={s.modalTitulo}>Selecionar Produto</Text>
            <TextInput
              style={s.modalBusca}
              placeholder="Buscar por nome ou código..."
              placeholderTextColor="#94a3b8"
              value={buscaProd}
              onChangeText={setBuscaProd}
              autoFocus
            />
            <FlatList
              data={prodsFiltrados}
              keyExtractor={(item) => String(item.id)}
              renderItem={({ item }) => (
                <TouchableOpacity
                  style={s.modalItem}
                  onPress={() => { setProdSel(item); setModalProd(false); setBuscaProd(''); }}
                  activeOpacity={0.7}>
                  <Text style={s.modalItemNome}>{item.nome}</Text>
                  <Text style={s.modalItemSub}>
                    {item.codigo ? item.codigo + ' · ' : ''}Estoque: {fmtQ(item.estoque_atual)}
                  </Text>
                </TouchableOpacity>
              )}
              style={{ maxHeight: 380 }}
            />
            <TouchableOpacity style={s.modalCancelar} onPress={() => { setModalProd(false); setBuscaProd(''); }}>
              <Text style={s.modalCancelarTxt}>Cancelar</Text>
            </TouchableOpacity>
          </View>
        </View>
      </Modal>
    </View>
  );
}

const s = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#f0f2fa' },
  tabs: { flexDirection: 'row', backgroundColor: '#fff', borderBottomWidth: 1, borderBottomColor: '#e2e8f0' },
  tab: { flex: 1, paddingVertical: 12, alignItems: 'center' },
  tabSel: { borderBottomWidth: 3, borderBottomColor: C.PRIMARIA },
  tabTxt: { fontSize: 14, color: '#94a3b8', fontWeight: '500' },
  tabTxtSel: { color: C.PRIMARIA, fontWeight: 'bold' },
  form: { padding: 16, paddingBottom: 32 },
  label: { fontSize: 13, color: '#64748b', marginBottom: 6, fontWeight: '500' },
  selector: {
    backgroundColor: '#fff', borderRadius: 8,
    borderWidth: 1, borderColor: '#e2e8f0',
    paddingHorizontal: 12, paddingVertical: 12,
    flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center',
    marginBottom: 4,
  },
  selectorVal: { fontSize: 14, color: '#1e1e3c', flex: 1 },
  selectorPh:  { fontSize: 14, color: '#94a3b8', flex: 1 },
  selectorArrow: { fontSize: 12, color: '#94a3b8', marginLeft: 8 },
  estoqueInfo: { fontSize: 12, color: '#64748b', marginBottom: 14 },
  radioRow: { flexDirection: 'row', flexWrap: 'wrap', gap: 8, marginBottom: 14 },
  radioBtn: {
    paddingHorizontal: 14, paddingVertical: 8,
    borderRadius: 8, borderWidth: 1.5, borderColor: '#cbd5e1',
    backgroundColor: '#fff',
  },
  radioBtnSel: { borderColor: C.PRIMARIA, backgroundColor: C.PRIMARIA + '18' },
  radioTxt:    { fontSize: 13, color: '#64748b' },
  radioTxtSel: { color: C.PRIMARIA, fontWeight: 'bold' },
  input: {
    backgroundColor: '#fff', borderRadius: 8,
    borderWidth: 1, borderColor: '#e2e8f0',
    paddingHorizontal: 12, paddingVertical: 10,
    fontSize: 14, color: '#1e1e3c', marginBottom: 14,
  },
  inputMulti: { minHeight: 80, textAlignVertical: 'top' },
  btnReg: {
    backgroundColor: C.PRIMARIA, borderRadius: 10,
    paddingVertical: 14, alignItems: 'center', marginTop: 4,
  },
  btnRegTxt: { color: '#fff', fontWeight: 'bold', fontSize: 15 },
  histTopBar: {
    paddingHorizontal: 14, paddingVertical: 10,
    backgroundColor: '#fff', borderBottomWidth: 1, borderBottomColor: '#e2e8f0',
  },
  histBusca: {
    height: 40, borderRadius: 8, backgroundColor: '#f1f5f9',
    paddingHorizontal: 12, fontSize: 14, color: '#1e1e3c',
  },
  thead: {
    flexDirection: 'row', alignItems: 'center',
    backgroundColor: C.PRIMARIA, paddingHorizontal: 14, paddingVertical: 10,
  },
  th: { color: '#fff', fontWeight: 'bold', fontSize: 12 },
  row: {
    flexDirection: 'row', alignItems: 'center',
    paddingHorizontal: 14, paddingVertical: 10,
    borderBottomWidth: 1, borderBottomColor: '#f0f2fa',
  },
  rowPar:   { backgroundColor: '#f8f9ff' },
  rowImpar: { backgroundColor: '#fff' },
  prodNome: { fontSize: 13, fontWeight: '600', color: '#1e1e3c' },
  meta:     { fontSize: 11, color: '#94a3b8', marginTop: 1 },
  tipoBadge:{
    width: 28, height: 28, borderRadius: 14,
    alignItems: 'center', justifyContent: 'center',
    marginLeft: 8,
  },
  qtdTxt:   { width: 44, textAlign: 'right', fontSize: 13, fontWeight: '600', color: '#1e1e3c' },
  vazio:    { color: '#64748b', textAlign: 'center', padding: 32, fontSize: 14 },
  overlay:  { flex: 1, backgroundColor: '#0008', justifyContent: 'flex-end' },
  modal: {
    backgroundColor: '#fff', borderTopLeftRadius: 18, borderTopRightRadius: 18,
    padding: 16, paddingBottom: 32,
  },
  modalTitulo: { fontSize: 16, fontWeight: 'bold', color: '#1e1e3c', marginBottom: 12, textAlign: 'center' },
  modalBusca: {
    backgroundColor: '#f1f5f9', borderRadius: 8,
    paddingHorizontal: 12, paddingVertical: 10,
    fontSize: 14, color: '#1e1e3c', marginBottom: 10,
  },
  modalItem:     { paddingVertical: 12, borderBottomWidth: 1, borderBottomColor: '#f0f2fa' },
  modalItemNome: { fontSize: 14, fontWeight: '600', color: '#1e1e3c' },
  modalItemSub:  { fontSize: 12, color: '#64748b', marginTop: 2 },
  modalCancelar: {
    marginTop: 12, paddingVertical: 12, borderRadius: 10,
    backgroundColor: '#f1f5f9', alignItems: 'center',
  },
  modalCancelarTxt: { color: '#64748b', fontWeight: 'bold', fontSize: 14 },
});
