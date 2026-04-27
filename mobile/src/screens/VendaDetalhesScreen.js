import React, { useState, useEffect } from 'react';
import {
  View, Text, ScrollView, TouchableOpacity,
  StyleSheet, ActivityIndicator, Alert, StatusBar,
} from 'react-native';
import { C } from '../config/colors';
import { api } from '../config/api';

const fmt  = (v) => `R$ ${Number(v).toFixed(2).replace('.', ',')}`;
const fmtQ = (v) => (Number(v) % 1 === 0 ? Number(v).toFixed(0) : Number(v).toFixed(2));

export default function VendaDetalhesScreen({ route, navigation }) {
  const vendaResumo = route.params.venda;

  const [venda,      setVenda]      = useState(null);
  const [loading,    setLoading]    = useState(true);
  const [cancelando, setCancelando] = useState(false);

  useEffect(() => {
    api.getVenda(vendaResumo.id)
      .then((data) => setVenda(data))
      .catch((e) => { Alert.alert('Erro', e.message); navigation.goBack(); })
      .finally(() => setLoading(false));
  }, [vendaResumo.id]);

  function confirmarCancelamento() {
    Alert.alert(
      'Cancelar venda',
      `Deseja cancelar a venda #${venda.id}?\nO estoque será revertido automaticamente.`,
      [
        { text: 'Não', style: 'cancel' },
        { text: 'Sim, cancelar', style: 'destructive', onPress: executarCancelamento },
      ],
    );
  }

  async function executarCancelamento() {
    setCancelando(true);
    try {
      await api.cancelarVenda(venda.id);
      setVenda((v) => ({ ...v, status: 'Cancelada' }));
      Alert.alert('Venda cancelada', 'O estoque dos produtos foi revertido.');
    } catch (e) {
      Alert.alert('Erro', e.message);
    } finally {
      setCancelando(false);
    }
  }

  if (loading) {
    return (
      <View style={s.centered}>
        <ActivityIndicator color={C.PRIMARIA} size="large" />
      </View>
    );
  }

  if (!venda) return null;

  const concluida = venda.status === 'Concluída';
  const itens     = venda.itens ?? [];

  return (
    <ScrollView style={s.container} contentContainerStyle={{ padding: 16, paddingBottom: 32 }}>
      <StatusBar barStyle="dark-content" backgroundColor="#f0f2fa" />

      {/* ── Cabeçalho da venda ── */}
      <View style={s.card}>
        <View style={s.cardHeaderRow}>
          <Text style={s.cardTitulo}>Venda #{venda.id}</Text>
          <Text style={[s.statusBadge, { backgroundColor: concluida ? '#22c55e' : '#ef4444' }]}>
            {venda.status}
          </Text>
        </View>

        <View style={s.infoRow}>
          <Text style={s.infoLabel}>Data</Text>
          <Text style={s.infoVal}>{venda.data}</Text>
        </View>
        <View style={s.infoRow}>
          <Text style={s.infoLabel}>Operador</Text>
          <Text style={s.infoVal}>{venda.operador || '—'}</Text>
        </View>
        <View style={s.infoRow}>
          <Text style={s.infoLabel}>Cliente</Text>
          <Text style={s.infoVal}>{venda.cliente_nome || '—'}</Text>
        </View>
        <View style={s.infoRow}>
          <Text style={s.infoLabel}>Pagamento</Text>
          <Text style={s.infoVal}>{venda.pagamento}</Text>
        </View>
        {!!venda.observacao && (
          <View style={s.infoRow}>
            <Text style={s.infoLabel}>Observação</Text>
            <Text style={[s.infoVal, { flex: 1 }]}>{venda.observacao}</Text>
          </View>
        )}
      </View>

      {/* ── Itens ── */}
      <Text style={s.secao}>Itens</Text>
      <View style={s.card}>
        {/* Cabeçalho colunas */}
        <View style={[s.itemRow, s.itemHeader]}>
          <Text style={[s.itemHdrTxt, { flex: 1 }]}>Produto</Text>
          <Text style={[s.itemHdrTxt, { width: 42, textAlign: 'center' }]}>Qtd</Text>
          <Text style={[s.itemHdrTxt, { width: 72, textAlign: 'right' }]}>Unit.</Text>
          <Text style={[s.itemHdrTxt, { width: 78, textAlign: 'right' }]}>Subtotal</Text>
        </View>

        {itens.length === 0 ? (
          <Text style={s.vazio}>Nenhum item.</Text>
        ) : (
          itens.map((item, index) => (
            <View
              key={item.id}
              style={[s.itemRow, index % 2 === 0 ? s.rowPar : s.rowImpar]}>
              <Text style={[s.itemNome, { flex: 1 }]} numberOfLines={2}>
                {item.produto_nome}
              </Text>
              <Text style={[s.itemCel, { width: 42, textAlign: 'center' }]}>
                {fmtQ(item.quantidade)}
              </Text>
              <Text style={[s.itemCel, { width: 72, textAlign: 'right' }]}>
                {fmt(item.preco_unitario)}
              </Text>
              <Text style={[s.itemCel, { width: 78, textAlign: 'right', fontWeight: '600' }]}>
                {fmt(item.subtotal)}
              </Text>
            </View>
          ))
        )}
      </View>

      {/* ── Totais ── */}
      <View style={s.card}>
        <View style={s.totalRow}>
          <Text style={s.totalLabel}>Subtotal</Text>
          <Text style={s.totalVal}>{fmt(venda.subtotal)}</Text>
        </View>
        {venda.desconto > 0 && (
          <View style={s.totalRow}>
            <Text style={s.totalLabel}>Desconto</Text>
            <Text style={[s.totalVal, { color: '#ef4444' }]}>− {fmt(venda.desconto)}</Text>
          </View>
        )}
        <View style={s.separador} />
        <View style={s.totalRow}>
          <Text style={s.totalLabelGrande}>TOTAL</Text>
          <Text style={s.totalValGrande}>{fmt(venda.total)}</Text>
        </View>
      </View>

      {/* ── Cancelar ── */}
      {concluida && (
        <TouchableOpacity
          style={[s.btnCancelar, cancelando && { opacity: 0.6 }]}
          onPress={confirmarCancelamento}
          disabled={cancelando}
          activeOpacity={0.8}>
          {cancelando
            ? <ActivityIndicator color="#fff" />
            : <Text style={s.btnCancelarTxt}>Cancelar Venda</Text>}
        </TouchableOpacity>
      )}
    </ScrollView>
  );
}

const s = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#f0f2fa' },
  centered:  { flex: 1, alignItems: 'center', justifyContent: 'center' },

  card: {
    backgroundColor: '#fff', borderRadius: 12,
    borderWidth: 1, borderColor: '#e2e8f0',
    marginBottom: 12, overflow: 'hidden',
  },

  cardHeaderRow: {
    flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between',
    padding: 14, borderBottomWidth: 1, borderBottomColor: '#e2e8f0',
  },
  cardTitulo: { fontSize: 16, fontWeight: 'bold', color: '#1e1e3c' },
  statusBadge: {
    color: '#fff', fontSize: 12, fontWeight: 'bold',
    paddingHorizontal: 10, paddingVertical: 4, borderRadius: 20,
  },

  infoRow: {
    flexDirection: 'row', justifyContent: 'space-between',
    paddingHorizontal: 14, paddingVertical: 9,
    borderBottomWidth: 1, borderBottomColor: '#f0f2fa',
  },
  infoLabel: { fontSize: 13, color: '#64748b', fontWeight: '500' },
  infoVal:   { fontSize: 13, color: '#1e1e3c', fontWeight: '600', textAlign: 'right' },

  secao: {
    fontSize: 13, fontWeight: 'bold', color: C.PRIMARIA,
    marginBottom: 6, marginTop: 4,
  },

  itemRow: {
    flexDirection: 'row', alignItems: 'center',
    paddingHorizontal: 12, paddingVertical: 10,
  },
  itemHeader:  { backgroundColor: C.PRIMARIA },
  itemHdrTxt:  { color: '#fff', fontWeight: 'bold', fontSize: 12 },
  rowPar:      { backgroundColor: '#f8f9ff' },
  rowImpar:    { backgroundColor: '#fff' },
  itemNome:    { fontSize: 12, fontWeight: '600', color: '#1e1e3c' },
  itemCel:     { fontSize: 12, color: '#1e1e3c' },

  totalRow: {
    flexDirection: 'row', justifyContent: 'space-between',
    paddingHorizontal: 14, paddingVertical: 8,
  },
  totalLabel:      { fontSize: 14, color: '#64748b' },
  totalVal:        { fontSize: 14, fontWeight: '600', color: '#1e1e3c' },
  separador:       { height: 1, backgroundColor: '#e2e8f0', marginHorizontal: 14, marginVertical: 4 },
  totalLabelGrande:{ fontSize: 16, fontWeight: 'bold', color: '#1e1e3c' },
  totalValGrande:  { fontSize: 18, fontWeight: 'bold', color: C.PRIMARIA },

  btnCancelar: {
    backgroundColor: '#ef4444', borderRadius: 10,
    paddingVertical: 14, alignItems: 'center', marginTop: 4,
  },
  btnCancelarTxt: { color: '#fff', fontWeight: 'bold', fontSize: 15 },

  vazio: { color: '#64748b', textAlign: 'center', padding: 20, fontSize: 13 },
});
