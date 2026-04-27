import React, { useState, useCallback } from 'react';
import {
  View, Text, FlatList, TouchableOpacity,
  StyleSheet, ActivityIndicator, Alert, TextInput, StatusBar,
} from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import { C } from '../config/colors';
import { api } from '../config/api';

const fmt = (v) => `R$ ${Number(v).toFixed(2).replace('.', ',')}`;

function Card({ titulo, valor, cor }) {
  return (
    <View style={[s.card, { borderTopColor: cor }]}>
      <Text style={s.cardTit}>{titulo}</Text>
      <Text style={[s.cardVal, { color: cor }]}>{valor}</Text>
    </View>
  );
}

export default function RelatorioEstoqueScreen() {
  const [dados,        setDados]        = useState(null);
  const [loading,      setLoading]      = useState(true);
  const [apenasAbaixo, setApenasAbaixo] = useState(false);
  const [busca,        setBusca]        = useState('');

  function carregar(abaixo) {
    setLoading(true);
    api.getRelatorioEstoque(abaixo)
      .then(setDados)
      .catch((e) => Alert.alert('Erro', e.message))
      .finally(() => setLoading(false));
  }

  useFocusEffect(useCallback(() => {
    carregar(apenasAbaixo);
  }, []));

  function toggleAbaixo() {
    const next = !apenasAbaixo;
    setApenasAbaixo(next);
    carregar(next);
  }

  const produtos = dados?.produtos ?? [];
  const lista = busca.trim()
    ? produtos.filter((p) =>
        p.nome.toLowerCase().includes(busca.toLowerCase()) ||
        p.codigo.toLowerCase().includes(busca.toLowerCase()) ||
        p.categoria.toLowerCase().includes(busca.toLowerCase()))
    : produtos;

  function corSituacao(sit) {
    if (sit === 'Critico')  return '#ef4444';
    if (sit === 'Atencao')  return '#f59e0b';
    return '#22c55e';
  }

  function labelSituacao(sit) {
    if (sit === 'Critico') return 'Crítico';
    if (sit === 'Atencao') return 'Atenção';
    return 'OK';
  }

  function fmtQ(v) {
    return Number(v) % 1 === 0 ? Number(v).toFixed(0) : Number(v).toFixed(2);
  }

  return (
    <View style={s.container}>
      <StatusBar barStyle="dark-content" backgroundColor="#f0f2fa" />

      {/* Cards de resumo */}
      <View style={s.cards}>
        <Card titulo="Total"   valor={dados ? String(dados.total)   : '—'} cor={C.PRIMARIA}  />
        <Card titulo="OK"      valor={dados ? String(dados.ok)      : '—'} cor="#22c55e"     />
        <Card titulo="Atenção" valor={dados ? String(dados.atencao) : '—'} cor="#f59e0b"     />
        <Card titulo="Crítico" valor={dados ? String(dados.critico) : '—'} cor="#ef4444"     />
      </View>

      {/* Filtros */}
      <View style={s.filtros}>
        <TextInput
          style={s.busca}
          placeholder="Buscar produto..."
          placeholderTextColor="#94a3b8"
          value={busca}
          onChangeText={setBusca}
        />
        <TouchableOpacity style={[s.btnAbaixo, apenasAbaixo && s.btnAbaixoSel]} onPress={toggleAbaixo} activeOpacity={0.7}>
          <Text style={[s.btnAbaixoTxt, apenasAbaixo && s.btnAbaixoTxtSel]}>
            {apenasAbaixo ? '✓ Abaixo do mín.' : 'Abaixo do mín.'}
          </Text>
        </TouchableOpacity>
        <TouchableOpacity style={s.btnAtt} onPress={() => carregar(apenasAbaixo)} activeOpacity={0.7}>
          <Text style={s.btnAttTxt}>↺</Text>
        </TouchableOpacity>
      </View>

      {/* Cabeçalho */}
      <View style={s.thead}>
        <Text style={[s.th, { flex: 1 }]}>Nome</Text>
        <Text style={[s.th, { width: 50, textAlign: 'center' }]}>Estq.</Text>
        <Text style={[s.th, { width: 50, textAlign: 'center' }]}>Mín.</Text>
        <Text style={[s.th, { width: 58, textAlign: 'center' }]}>Situação</Text>
      </View>

      {loading
        ? <ActivityIndicator color={C.PRIMARIA} style={{ marginTop: 40 }} size="large" />
        : <FlatList
            data={lista}
            keyExtractor={(item) => String(item.id)}
            renderItem={({ item, index }) => (
              <View style={[s.row, index % 2 === 0 ? s.rowPar : s.rowImpar]}>
                <View style={{ flex: 1 }}>
                  <Text style={s.prodNome} numberOfLines={1}>{item.nome}</Text>
                  <Text style={s.prodSub}>{item.categoria} · {fmt(item.preco_venda)}</Text>
                </View>
                <Text style={[s.cell, { width: 50, textAlign: 'center' }]}>{fmtQ(item.estoque_atual)}</Text>
                <Text style={[s.cell, { width: 50, textAlign: 'center' }]}>{fmtQ(item.estoque_minimo)}</Text>
                <View style={{ width: 58, alignItems: 'center' }}>
                  <Text style={[s.sitBadge, { backgroundColor: corSituacao(item.situacao) + '22', color: corSituacao(item.situacao) }]}>
                    {labelSituacao(item.situacao)}
                  </Text>
                </View>
              </View>
            )}
            ListEmptyComponent={<Text style={s.vazio}>Nenhum produto encontrado.</Text>}
          />}
    </View>
  );
}

const s = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#f0f2fa' },
  cards: {
    flexDirection: 'row', gap: 8,
    paddingHorizontal: 12, paddingTop: 12, paddingBottom: 8,
  },
  card: {
    flex: 1, backgroundColor: '#fff',
    borderRadius: 10, borderTopWidth: 3,
    padding: 10, elevation: 2,
    shadowColor: '#000', shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.15, shadowRadius: 2,
  },
  cardTit: { fontSize: 11, color: '#64748b', marginBottom: 4 },
  cardVal: { fontSize: 22, fontWeight: 'bold' },
  filtros: {
    flexDirection: 'row', gap: 8, alignItems: 'center',
    paddingHorizontal: 12, paddingBottom: 8,
  },
  busca: {
    flex: 1, height: 38, borderRadius: 8,
    backgroundColor: '#fff', paddingHorizontal: 12,
    fontSize: 13, color: '#1e1e3c',
    borderWidth: 1, borderColor: '#e2e8f0',
  },
  btnAbaixo: {
    paddingHorizontal: 10, paddingVertical: 8, borderRadius: 8,
    borderWidth: 1.5, borderColor: '#cbd5e1', backgroundColor: '#fff',
  },
  btnAbaixoSel: { borderColor: C.PRIMARIA, backgroundColor: C.PRIMARIA + '18' },
  btnAbaixoTxt: { fontSize: 12, color: '#64748b' },
  btnAbaixoTxtSel: { color: C.PRIMARIA, fontWeight: 'bold' },
  btnAtt: {
    width: 38, height: 38, borderRadius: 8,
    backgroundColor: C.PRIMARIA, alignItems: 'center', justifyContent: 'center',
  },
  btnAttTxt: { color: '#fff', fontSize: 18, fontWeight: 'bold' },
  thead: {
    flexDirection: 'row', alignItems: 'center',
    backgroundColor: C.PRIMARIA, paddingHorizontal: 12, paddingVertical: 10,
  },
  th: { color: '#fff', fontWeight: 'bold', fontSize: 12 },
  row: {
    flexDirection: 'row', alignItems: 'center',
    paddingHorizontal: 12, paddingVertical: 10,
    borderBottomWidth: 1, borderBottomColor: '#f0f2fa',
  },
  rowPar:   { backgroundColor: '#f8f9ff' },
  rowImpar: { backgroundColor: '#fff' },
  prodNome: { fontSize: 13, fontWeight: '600', color: '#1e1e3c' },
  prodSub:  { fontSize: 11, color: '#94a3b8', marginTop: 2 },
  cell:     { fontSize: 13, color: '#1e1e3c' },
  sitBadge: {
    fontSize: 10, fontWeight: 'bold', borderRadius: 6,
    paddingHorizontal: 6, paddingVertical: 3, overflow: 'hidden',
  },
  vazio:    { color: '#64748b', textAlign: 'center', padding: 32, fontSize: 14 },
});
