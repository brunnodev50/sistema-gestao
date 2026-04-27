import React, { useCallback, useState, useMemo } from 'react';
import {
  View, Text, FlatList, TouchableOpacity,
  StyleSheet, ActivityIndicator, Alert, RefreshControl, StatusBar, TextInput,
} from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import { C } from '../config/colors';
import { api } from '../config/api';

export default function VendasScreen({ navigation }) {
  const [vendas,   setVendas]   = useState([]);
  const [loading,  setLoading]  = useState(true);
  const [busca,    setBusca]    = useState('');

  const carregar = useCallback(() => {
    setLoading(true);
    api.getVendas()
      .then((data) => setVendas(data))
      .catch((e) => Alert.alert('Erro', e.message))
      .finally(() => setLoading(false));
  }, []);

  useFocusEffect(carregar);

  const filtradas = useMemo(() => {
    const q = busca.toLowerCase().trim();
    if (!q) return vendas;
    return vendas.filter(
      (v) =>
        (v.cliente_nome && v.cliente_nome.toLowerCase().includes(q)) ||
        (v.operador     && v.operador.toLowerCase().includes(q))     ||
        (v.pagamento    && v.pagamento.toLowerCase().includes(q))    ||
        String(v.id).includes(q),
    );
  }, [vendas, busca]);

  const fmt = (v) => `R$ ${Number(v).toFixed(2).replace('.', ',')}`;

  const statusCor = (s) => (s === 'Concluída' ? '#22c55e' : '#ef4444');

  return (
    <View style={s.container}>
      <StatusBar barStyle="dark-content" backgroundColor="#f0f2fa" />

      <View style={s.buscaWrap}>
        <TextInput
          style={s.buscaInput}
          placeholder="Buscar por cliente, operador ou pagamento..."
          placeholderTextColor="#94a3b8"
          value={busca}
          onChangeText={setBusca}
          clearButtonMode="while-editing"
        />
      </View>

      <View style={s.colHeader}>
        <Text style={[s.colHdrTxt, { width: 40 }]}>#</Text>
        <Text style={[s.colHdrTxt, { width: 84 }]}>Data</Text>
        <Text style={[s.colHdrTxt, { flex: 1 }]}>Cliente</Text>
        <Text style={[s.colHdrTxt, { width: 80, textAlign: 'right' }]}>Total</Text>
        <Text style={[s.colHdrTxt, { width: 22, textAlign: 'center' }]}>●</Text>
      </View>

      {loading ? (
        <ActivityIndicator style={{ flex: 1 }} color={C.PRIMARIA} size="large" />
      ) : (
        <FlatList
          data={filtradas}
          keyExtractor={(v) => String(v.id)}
          contentContainerStyle={{ paddingBottom: 24 }}
          refreshControl={
            <RefreshControl refreshing={loading} onRefresh={carregar} tintColor={C.PRIMARIA} />
          }
          ListEmptyComponent={
            <Text style={s.vazio}>Nenhuma venda encontrada.</Text>
          }
          renderItem={({ item, index }) => {
            const dataCurta = item.data
              ? item.data.split(' ')[0]   // dd/MM/yyyy
              : '—';
            const concluida = item.status === 'Concluída';
            return (
              <TouchableOpacity
                style={[s.linha, index % 2 === 0 ? s.linhaPar : s.linhaImpar]}
                onPress={() => navigation.navigate('VendaDetalhes', { venda: item })}
                activeOpacity={0.7}>
                <Text style={[s.celTxt, { width: 40, color: '#94a3b8', fontSize: 11 }]}>
                  #{item.id}
                </Text>
                <Text style={[s.celTxt, { width: 84, fontSize: 12 }]}>{dataCurta}</Text>
                <View style={{ flex: 1 }}>
                  <Text style={s.clienteTxt} numberOfLines={1}>
                    {item.cliente_nome || '—'}
                  </Text>
                  <Text style={s.pagTxt}>{item.pagamento}</Text>
                </View>
                <Text style={[s.totalTxt, { width: 80 }]}>{fmt(item.total)}</Text>
                <Text style={[s.statusDot, { width: 22, color: statusCor(item.status) }]}>●</Text>
              </TouchableOpacity>
            );
          }}
        />
      )}
    </View>
  );
}

const s = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#f0f2fa' },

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

  colHeader: {
    flexDirection: 'row', alignItems: 'center',
    backgroundColor: C.PRIMARIA,
    paddingHorizontal: 12, paddingVertical: 10,
  },
  colHdrTxt: { color: '#fff', fontWeight: 'bold', fontSize: 12 },

  linha: {
    flexDirection: 'row', alignItems: 'center',
    paddingHorizontal: 12, paddingVertical: 11,
    borderBottomWidth: 1, borderBottomColor: '#e8eaf0',
  },
  linhaPar:   { backgroundColor: '#f8f9ff' },
  linhaImpar: { backgroundColor: '#ffffff' },

  celTxt:    { fontSize: 13, color: '#1e1e3c' },
  clienteTxt:{ fontSize: 13, fontWeight: '600', color: '#1e1e3c' },
  pagTxt:    { fontSize: 11, color: '#64748b', marginTop: 1 },
  totalTxt:  { fontSize: 13, fontWeight: 'bold', color: '#1e1e3c', textAlign: 'right' },
  statusDot: { fontSize: 14, textAlign: 'center' },

  vazio: { color: '#64748b', textAlign: 'center', marginTop: 60, fontSize: 15 },
});
