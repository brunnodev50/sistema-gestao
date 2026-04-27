import React, { useState, useCallback } from 'react';
import {
  View, Text, ScrollView, TouchableOpacity,
  StyleSheet, ActivityIndicator, Alert, TextInput, StatusBar,
} from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import { C } from '../config/colors';
import { api } from '../config/api';
import { mascararData } from '../utils/mascaras';

const PERIODOS = [
  { key: 'hoje',   label: 'Hoje'    },
  { key: 'semana', label: 'Semana'  },
  { key: 'mes',    label: 'Mês'     },
  { key: 'ano',    label: 'Ano'     },
  { key: 'custom', label: 'Custom'  },
];

const fmt = (v) => `R$ ${Number(v).toFixed(2).replace('.', ',')}`;

function Card({ titulo, valor, cor }) {
  return (
    <View style={[s.card, { borderTopColor: cor }]}>
      <Text style={s.cardTit}>{titulo}</Text>
      <Text style={[s.cardVal, { color: cor }]}>{valor}</Text>
    </View>
  );
}

export default function RelatorioFinanceiroScreen() {
  const [periodo,  setPeriodo]  = useState('mes');
  const [dataIni,  setDataIni]  = useState('');
  const [dataFim,  setDataFim]  = useState('');
  const [dados,    setDados]    = useState(null);
  const [loading,  setLoading]  = useState(true);

  function carregar(p, ini, fim) {
    setLoading(true);
    api.getRelatorioFinanceiro(p, ini, fim)
      .then(setDados)
      .catch((e) => Alert.alert('Erro', e.message))
      .finally(() => setLoading(false));
  }

  useFocusEffect(useCallback(() => {
    carregar(periodo, dataIni, dataFim);
  }, []));

  function selecionarPeriodo(p) {
    setPeriodo(p);
    if (p !== 'custom') carregar(p, '', '');
  }

  const pagamentos = dados?.pagamentos ?? [];

  return (
    <View style={s.container}>
      <StatusBar barStyle="dark-content" backgroundColor="#f0f2fa" />
      <ScrollView contentContainerStyle={{ paddingBottom: 32 }}>

        {/* Seletor de período */}
        <View style={s.periodoBar}>
          <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={s.periodoScroll}>
            {PERIODOS.map((p) => (
              <TouchableOpacity
                key={p.key}
                style={[s.periodoBtn, periodo === p.key && s.periodoBtnSel]}
                onPress={() => selecionarPeriodo(p.key)}
                activeOpacity={0.7}>
                <Text style={[s.periodoBtnTxt, periodo === p.key && s.periodoBtnTxtSel]}>{p.label}</Text>
              </TouchableOpacity>
            ))}
          </ScrollView>
        </View>

        {/* Custom range */}
        {periodo === 'custom' && (
          <View style={s.customBar}>
            <TextInput
              style={s.customInput}
              value={dataIni}
              onChangeText={(v) => setDataIni(mascararData(v))}
              placeholder="DD/MM/AAAA"
              placeholderTextColor="#94a3b8"
              keyboardType="numeric"
              maxLength={10}
            />
            <Text style={s.customSep}>→</Text>
            <TextInput
              style={s.customInput}
              value={dataFim}
              onChangeText={(v) => setDataFim(mascararData(v))}
              placeholder="DD/MM/AAAA"
              placeholderTextColor="#94a3b8"
              keyboardType="numeric"
              maxLength={10}
            />
            <TouchableOpacity style={s.customBtn} onPress={() => carregar('custom', dataIni, dataFim)} activeOpacity={0.7}>
              <Text style={s.customBtnTxt}>Buscar</Text>
            </TouchableOpacity>
          </View>
        )}

        {loading ? (
          <ActivityIndicator color={C.PRIMARIA} style={{ marginTop: 40 }} size="large" />
        ) : (
          <>
            {/* Cards de métricas */}
            <View style={s.cards}>
              <View style={s.cardsRow}>
                <Card titulo="Nº de Vendas"       valor={dados ? String(dados.num_vendas) : '—'} cor={C.PRIMARIA}  />
                <Card titulo="Faturamento Bruto"  valor={dados ? fmt(dados.bruto)         : '—'} cor="#10a37f"     />
              </View>
              <View style={s.cardsRow}>
                <Card titulo="Total Descontos"    valor={dados ? fmt(dados.descontos)     : '—'} cor="#f59e0b"     />
                <Card titulo="Faturamento Líquido"valor={dados ? fmt(dados.liquido)       : '—'} cor="#22c55e"     />
              </View>
            </View>

            {/* Tabela por forma de pagamento */}
            <View style={s.tabCard}>
              <Text style={s.tabTitulo}>Vendas por Forma de Pagamento</Text>
              <View style={s.thead}>
                <Text style={[s.th, { flex: 1 }]}>Pagamento</Text>
                <Text style={[s.th, { width: 36, textAlign: 'center' }]}>Qtd</Text>
                <Text style={[s.th, { width: 88, textAlign: 'right' }]}>Total</Text>
                <Text style={[s.th, { width: 44, textAlign: 'center' }]}>%</Text>
              </View>
              {pagamentos.length === 0
                ? <Text style={s.vazio}>Nenhuma venda no período.</Text>
                : pagamentos.map((p, i) => (
                    <View key={i} style={[s.row, i % 2 === 0 ? s.rowPar : s.rowImpar]}>
                      <Text style={[s.cell, { flex: 1 }]}>{p.pagamento}</Text>
                      <Text style={[s.cell, { width: 36, textAlign: 'center' }]}>{p.qtd}</Text>
                      <Text style={[s.cell, { width: 88, textAlign: 'right', fontWeight: '600' }]}>{fmt(p.total)}</Text>
                      <Text style={[s.cell, { width: 44, textAlign: 'center' }]}>{Number(p.pct).toFixed(1)}%</Text>
                    </View>
                  ))}
            </View>
          </>
        )}
      </ScrollView>
    </View>
  );
}

const s = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#f0f2fa' },
  periodoBar: {
    backgroundColor: '#fff',
    borderBottomWidth: 1, borderBottomColor: '#e2e8f0',
  },
  periodoScroll: { paddingHorizontal: 12, paddingVertical: 10, gap: 8 },
  periodoBtn: {
    paddingHorizontal: 16, paddingVertical: 8,
    borderRadius: 20, borderWidth: 1.5, borderColor: '#cbd5e1',
    backgroundColor: '#fff',
  },
  periodoBtnSel: { borderColor: C.PRIMARIA, backgroundColor: C.PRIMARIA },
  periodoBtnTxt:    { fontSize: 13, color: '#64748b' },
  periodoBtnTxtSel: { color: '#fff', fontWeight: 'bold' },
  customBar: {
    flexDirection: 'row', alignItems: 'center', gap: 8,
    paddingHorizontal: 12, paddingVertical: 10,
    backgroundColor: '#fff', borderBottomWidth: 1, borderBottomColor: '#e2e8f0',
  },
  customInput: {
    flex: 1, height: 38, borderRadius: 8,
    backgroundColor: '#f1f5f9', paddingHorizontal: 10,
    fontSize: 13, color: '#1e1e3c',
    borderWidth: 1, borderColor: '#e2e8f0',
  },
  customSep: { color: '#94a3b8', fontSize: 14 },
  customBtn: {
    backgroundColor: C.PRIMARIA, borderRadius: 8,
    paddingHorizontal: 14, paddingVertical: 9,
  },
  customBtnTxt: { color: '#fff', fontWeight: 'bold', fontSize: 13 },
  cards:    { padding: 12, gap: 8 },
  cardsRow: { flexDirection: 'row', gap: 8 },
  card: {
    flex: 1, backgroundColor: '#fff',
    borderRadius: 10, borderTopWidth: 3,
    padding: 12, elevation: 2,
    shadowColor: '#000', shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.15, shadowRadius: 2,
  },
  cardTit: { fontSize: 11, color: '#64748b', marginBottom: 6 },
  cardVal: { fontSize: 17, fontWeight: 'bold' },
  tabCard: {
    marginHorizontal: 12, backgroundColor: '#fff',
    borderRadius: 12, borderWidth: 1, borderColor: '#e2e8f0',
    overflow: 'hidden', marginTop: 4,
  },
  tabTitulo: {
    fontSize: 13, fontWeight: 'bold', color: '#1e1e3c',
    paddingHorizontal: 14, paddingTop: 12, paddingBottom: 8,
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
  cell:     { fontSize: 13, color: '#1e1e3c' },
  vazio:    { color: '#64748b', textAlign: 'center', padding: 24, fontSize: 13 },
});
