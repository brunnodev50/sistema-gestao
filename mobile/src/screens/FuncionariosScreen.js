import React, { useState, useCallback } from 'react';
import {
  View, Text, FlatList, TouchableOpacity,
  StyleSheet, TextInput, ActivityIndicator, Alert, StatusBar,
} from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import { C } from '../config/colors';
import { api } from '../config/api';

export default function FuncionariosScreen({ navigation }) {
  const [funcionarios, setFuncionarios] = useState([]);
  const [busca,        setBusca]        = useState('');
  const [loading,      setLoading]      = useState(true);

  useFocusEffect(useCallback(() => {
    setLoading(true);
    api.getFuncionarios()
      .then(setFuncionarios)
      .catch((e) => Alert.alert('Erro', e.message))
      .finally(() => setLoading(false));
  }, []));

  const lista = busca.trim()
    ? funcionarios.filter((f) =>
        f.nome.toLowerCase().includes(busca.toLowerCase()) ||
        f.login_usuario.toLowerCase().includes(busca.toLowerCase()) ||
        f.categoria.toLowerCase().includes(busca.toLowerCase()))
    : funcionarios;

  function corStatus(status) {
    if (status === 'Ativo')   return '#22c55e';
    if (status === 'Inativo') return '#ef4444';
    return '#94a3b8';
  }

  function renderItem({ item, index }) {
    return (
      <TouchableOpacity
        style={[s.row, index % 2 === 0 ? s.rowPar : s.rowImpar]}
        activeOpacity={0.7}
        onPress={() => navigation.navigate('NovoFuncionario', { funcionario: item })}>
        <View style={{ flex: 1 }}>
          <Text style={s.nome} numberOfLines={1}>{item.nome}</Text>
          <Text style={s.sub}>{item.login_usuario}</Text>
        </View>
        <Text style={s.categoria}>{item.categoria}</Text>
        <View style={[s.dot, { backgroundColor: corStatus(item.status) }]} />
      </TouchableOpacity>
    );
  }

  return (
    <View style={s.container}>
      <StatusBar barStyle="dark-content" backgroundColor="#f0f2fa" />

      <View style={s.topBar}>
        <TextInput
          style={s.busca}
          placeholder="Buscar funcionário..."
          placeholderTextColor="#94a3b8"
          value={busca}
          onChangeText={setBusca}
        />
        <TouchableOpacity
          style={s.btnNovo}
          onPress={() => navigation.navigate('NovoFuncionario', { funcionario: null })}>
          <Text style={s.btnNovoTxt}>+ Novo</Text>
        </TouchableOpacity>
      </View>

      {/* Cabeçalho da tabela */}
      <View style={s.thead}>
        <Text style={[s.th, { flex: 1 }]}>Nome / Login</Text>
        <Text style={[s.th, { width: 90, textAlign: 'center' }]}>Categoria</Text>
        <Text style={[s.th, { width: 32 }]}> </Text>
      </View>

      {loading
        ? <ActivityIndicator color={C.PRIMARIA} style={{ marginTop: 40 }} size="large" />
        : <FlatList
            data={lista}
            keyExtractor={(item) => String(item.id)}
            renderItem={renderItem}
            ListEmptyComponent={<Text style={s.vazio}>Nenhum funcionário encontrado.</Text>}
          />}
    </View>
  );
}

const s = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#f0f2fa' },
  topBar: {
    flexDirection: 'row', gap: 8,
    paddingHorizontal: 14, paddingVertical: 10,
    backgroundColor: '#fff',
    borderBottomWidth: 1, borderBottomColor: '#e2e8f0',
  },
  busca: {
    flex: 1, height: 40, borderRadius: 8,
    backgroundColor: '#f1f5f9', paddingHorizontal: 12,
    fontSize: 14, color: '#1e1e3c',
  },
  btnNovo: {
    backgroundColor: C.PRIMARIA, borderRadius: 8,
    paddingHorizontal: 14, justifyContent: 'center',
  },
  btnNovoTxt: { color: '#fff', fontWeight: 'bold', fontSize: 14 },
  thead: {
    flexDirection: 'row', alignItems: 'center',
    backgroundColor: C.PRIMARIA,
    paddingHorizontal: 14, paddingVertical: 10,
  },
  th: { color: '#fff', fontWeight: 'bold', fontSize: 12 },
  row: {
    flexDirection: 'row', alignItems: 'center',
    paddingHorizontal: 14, paddingVertical: 12,
    borderBottomWidth: 1, borderBottomColor: '#f0f2fa',
  },
  rowPar:   { backgroundColor: '#f8f9ff' },
  rowImpar: { backgroundColor: '#fff' },
  nome:     { fontSize: 14, fontWeight: '600', color: '#1e1e3c' },
  sub:      { fontSize: 12, color: '#64748b', marginTop: 2 },
  categoria:{ width: 90, fontSize: 12, color: '#1e1e3c', textAlign: 'center' },
  dot:      { width: 10, height: 10, borderRadius: 5, marginLeft: 8 },
  vazio:    { color: '#64748b', textAlign: 'center', padding: 32, fontSize: 14 },
});
