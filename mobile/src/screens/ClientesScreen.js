import React, { useCallback, useState, useMemo } from 'react';
import {
  View, Text, FlatList, TouchableOpacity,
  StyleSheet, ActivityIndicator, Alert, RefreshControl, StatusBar, TextInput,
} from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import { C } from '../config/colors';
import { api } from '../config/api';

export default function ClientesScreen({ navigation }) {
  const [clientes, setClientes] = useState([]);
  const [loading,  setLoading]  = useState(true);
  const [busca,    setBusca]    = useState('');

  const clientesFiltrados = useMemo(() => {
    const q = busca.toLowerCase().trim();
    if (!q) return clientes;
    return clientes.filter(c =>
      c.nome.toLowerCase().includes(q) ||
      (c.documento && c.documento.includes(q))
    );
  }, [clientes, busca]);

  const carregar = useCallback(() => {
    setLoading(true);
    api.getClientes()
      .then((data) => setClientes(data))
      .catch((e) => Alert.alert('Erro', e.message))
      .finally(() => setLoading(false));
  }, []);

  useFocusEffect(carregar);

  return (
    <View style={s.container}>
      <StatusBar barStyle="dark-content" backgroundColor="#f0f2fa" />

      {/* Cabeçalho igual ao desktop */}
      <View style={s.header}>
        <Text style={s.headerTitulo}>Clientes</Text>
        <TouchableOpacity style={s.btnNovo} onPress={() => navigation.navigate('NovoCliente')}>
          <Text style={s.btnNovoTxt}>+ Novo Cliente</Text>
        </TouchableOpacity>
      </View>

      {/* Barra de busca */}
      <View style={s.buscaWrap}>
        <TextInput
          style={s.buscaInput}
          placeholder="Buscar por nome ou documento..."
          placeholderTextColor="#94a3b8"
          value={busca}
          onChangeText={setBusca}
          clearButtonMode="while-editing"
        />
      </View>

      {/* Linha de título das colunas */}
      <View style={s.colunas}>
        <Text style={[s.colTxt, { flex: 2 }]}>Nome</Text>
        <Text style={[s.colTxt, { flex: 1.5 }]}>Documento</Text>
        <Text style={[s.colTxt, { flex: 1, textAlign: 'center' }]}>Status</Text>
      </View>

      {loading
        ? <ActivityIndicator style={{ flex: 1 }} color={C.PRIMARIA} size="large" />
        : (
          <FlatList
            data={clientesFiltrados}
            keyExtractor={(c) => String(c.id)}
            contentContainerStyle={{ paddingBottom: 24 }}
            refreshControl={<RefreshControl refreshing={loading} onRefresh={carregar} tintColor={C.PRIMARIA} />}
            ListEmptyComponent={<Text style={s.vazio}>Nenhum cliente cadastrado.</Text>}
            renderItem={({ item, index }) => (
              <View style={[s.linha, index % 2 === 0 ? s.linhaPar : s.linhaImpar]}>
                <View style={{ flex: 2 }}>
                  <Text style={s.nome}>{item.nome}</Text>
                  <Text style={s.tipo}>{item.tipo === 'Pessoa Física' ? 'CPF' : 'CNPJ'}</Text>
                </View>
                <Text style={[s.celTxt, { flex: 1.5 }]}>{item.documento || '—'}</Text>
                <Text style={[s.status, { flex: 1 }]}>
                  {item.status === 'Ativo' ? '● Ativo' : '● Inativo'}
                </Text>
                <TouchableOpacity style={s.btnEditar}
                  onPress={() => navigation.navigate('NovoCliente', { cliente: item })}>
                  <Text style={s.btnEditarTxt}>Editar</Text>
                </TouchableOpacity>
              </View>
            )}
          />
        )}
    </View>
  );
}

const s = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#f0f2fa' },

  header: {
    flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center',
    paddingHorizontal: 16, paddingVertical: 14,
    backgroundColor: '#fff',
    borderBottomWidth: 1, borderBottomColor: '#e2e8f0',
  },
  headerTitulo: { fontSize: 20, fontWeight: 'bold', color: '#1e1e3c' },
  btnNovo: {
    backgroundColor: C.PRIMARIA, borderRadius: 8,
    paddingHorizontal: 14, paddingVertical: 8,
  },
  btnNovoTxt: { color: '#fff', fontWeight: 'bold', fontSize: 13 },

  buscaWrap: {
    backgroundColor: '#fff',
    paddingHorizontal: 12, paddingVertical: 8,
    borderBottomWidth: 1, borderBottomColor: '#e2e8f0',
  },
  buscaInput: {
    backgroundColor: '#f0f2fa',
    borderRadius: 8, borderWidth: 1, borderColor: '#dde1f0',
    paddingHorizontal: 12, paddingVertical: 8,
    fontSize: 14, color: '#1e1e3c',
  },

  colunas: {
    flexDirection: 'row', backgroundColor: C.PRIMARIA,
    paddingHorizontal: 16, paddingVertical: 10,
  },
  colTxt: { color: '#fff', fontWeight: 'bold', fontSize: 13 },

  linha: {
    flexDirection: 'row', alignItems: 'center',
    paddingHorizontal: 16, paddingVertical: 12,
    borderBottomWidth: 1, borderBottomColor: '#e8eaf0',
  },
  linhaPar:   { backgroundColor: '#f8f9ff' },
  linhaImpar: { backgroundColor: '#ffffff' },

  nome:   { color: '#1e1e3c', fontSize: 14, fontWeight: '600' },
  tipo:   { color: '#64748b', fontSize: 12, marginTop: 1 },
  celTxt: { color: '#1e1e3c', fontSize: 13 },
  status: { color: '#22c55e', fontSize: 13, fontWeight: '600', textAlign: 'center' },

  vazio: { color: '#64748b', textAlign: 'center', marginTop: 60, fontSize: 15 },
  btnEditar: {
    backgroundColor: '#3b82f6', borderRadius: 6,
    paddingHorizontal: 10, paddingVertical: 5,
  },
  btnEditarTxt: { color: '#fff', fontSize: 12, fontWeight: 'bold' },
});
