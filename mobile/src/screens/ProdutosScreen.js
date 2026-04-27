import React, { useCallback, useState, useMemo } from 'react';
import {
  View, Text, FlatList, TouchableOpacity, Image,
  StyleSheet, ActivityIndicator, Alert, RefreshControl, StatusBar, TextInput,
} from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import { C } from '../config/colors';
import { api } from '../config/api';

export default function ProdutosScreen({ navigation }) {
  const [produtos, setProdutos] = useState([]);
  const [loading,  setLoading]  = useState(true);
  const [busca,    setBusca]    = useState('');

  const carregar = useCallback(() => {
    setLoading(true);
    api.getProdutos()
      .then((data) => setProdutos(data))
      .catch((e) => Alert.alert('Erro', e.message))
      .finally(() => setLoading(false));
  }, []);

  useFocusEffect(carregar);

  const produtosFiltrados = useMemo(() => {
    const q = busca.toLowerCase().trim();
    if (!q) return produtos;
    return produtos.filter(p =>
      p.nome.toLowerCase().includes(q) ||
      (p.codigo    && p.codigo.toLowerCase().includes(q)) ||
      (p.categoria && p.categoria.toLowerCase().includes(q))
    );
  }, [produtos, busca]);

  const fmt = (v) => `R$ ${Number(v).toFixed(2).replace('.', ',')}`;

  return (
    <View style={s.container}>
      <StatusBar barStyle="dark-content" backgroundColor="#f0f2fa" />

      {/* Cabeçalho */}
      <View style={s.header}>
        <Text style={s.headerTitulo}>Produtos</Text>
        <TouchableOpacity style={s.btnNovo} onPress={() => navigation.navigate('NovoProduto')}>
          <Text style={s.btnNovoTxt}>+ Novo Produto</Text>
        </TouchableOpacity>
      </View>

      {/* Barra de busca */}
      <View style={s.buscaWrap}>
        <TextInput
          style={s.buscaInput}
          placeholder="Buscar por nome, código ou categoria..."
          placeholderTextColor="#94a3b8"
          value={busca}
          onChangeText={setBusca}
          clearButtonMode="while-editing"
        />
      </View>

      {/* Colunas */}
      <View style={s.colunas}>
        <Text style={[s.colTxt, { flex: 2 }]}>Nome</Text>
        <Text style={[s.colTxt, { flex: 1.2, textAlign: 'right' }]}>Preço</Text>
        <Text style={[s.colTxt, { flex: 1, textAlign: 'center' }]}>Estoque</Text>
        <Text style={[s.colTxt, { flex: 1, textAlign: 'center' }]}>Status</Text>
        <View style={{ width: 54 }} />
      </View>

      {loading
        ? <ActivityIndicator style={{ flex: 1 }} color={C.PRIMARIA} size="large" />
        : (
          <FlatList
            data={produtosFiltrados}
            keyExtractor={(p) => String(p.id)}
            contentContainerStyle={{ paddingBottom: 24 }}
            refreshControl={<RefreshControl refreshing={loading} onRefresh={carregar} tintColor={C.PRIMARIA} />}
            ListEmptyComponent={<Text style={s.vazio}>Nenhum produto encontrado.</Text>}
            renderItem={({ item, index }) => (
              <View style={[s.linha, index % 2 === 0 ? s.linhaPar : s.linhaImpar]}>
                {item.imagem_base64
                  ? <Image source={{ uri: `data:image/jpeg;base64,${item.imagem_base64}` }} style={s.thumb} />
                  : (
                    <View style={s.thumbPlaceholder}>
                      <Text style={s.thumbLetra}>{item.nome.charAt(0).toUpperCase()}</Text>
                    </View>
                  )}
                <View style={{ flex: 2 }}>
                  <Text style={s.nome}>{item.nome}</Text>
                  {!!item.codigo    && <Text style={s.sub}>Cód: {item.codigo}</Text>}
                  {!!item.categoria && <Text style={s.sub}>{item.categoria}</Text>}
                </View>
                <Text style={[s.preco, { flex: 1.2 }]}>{fmt(item.preco_venda)}</Text>
                <Text style={[s.celTxt, { flex: 1, textAlign: 'center' }]}>
                  {Number(item.estoque_atual).toFixed(0)} {item.unidade}
                </Text>
                <Text style={[s.status, { flex: 1 }]}>
                  {item.status === 'Ativo' ? '● Ativo' : '● Inativo'}
                </Text>
                <TouchableOpacity style={s.btnEditar}
                  onPress={() => navigation.navigate('NovoProduto', { produto: item })}>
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
    backgroundColor: '#fff', borderBottomWidth: 1, borderBottomColor: '#e2e8f0',
  },
  headerTitulo: { fontSize: 20, fontWeight: 'bold', color: '#1e1e3c' },
  btnNovo: {
    backgroundColor: C.PRIMARIA, borderRadius: 8,
    paddingHorizontal: 14, paddingVertical: 8,
  },
  btnNovoTxt: { color: '#fff', fontWeight: 'bold', fontSize: 13 },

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

  colunas: {
    flexDirection: 'row', alignItems: 'center',
    backgroundColor: C.PRIMARIA, paddingHorizontal: 12, paddingVertical: 10,
  },
  colTxt: { color: '#fff', fontWeight: 'bold', fontSize: 12 },

  linha: {
    flexDirection: 'row', alignItems: 'center',
    paddingHorizontal: 12, paddingVertical: 10,
    borderBottomWidth: 1, borderBottomColor: '#e8eaf0',
  },
  linhaPar:   { backgroundColor: '#f8f9ff' },
  linhaImpar: { backgroundColor: '#ffffff' },

  thumb: {
    width: 44, height: 44, borderRadius: 8,
    marginRight: 10, backgroundColor: '#e2e8f0',
  },
  thumbPlaceholder: {
    width: 44, height: 44, borderRadius: 8,
    marginRight: 10, backgroundColor: '#6d28d9',
    alignItems: 'center', justifyContent: 'center',
  },
  thumbLetra: { color: '#fff', fontWeight: 'bold', fontSize: 18 },

  nome:   { color: '#1e1e3c', fontSize: 13, fontWeight: '600' },
  sub:    { color: '#64748b', fontSize: 11, marginTop: 1 },
  preco:  { color: '#1e1e3c', fontSize: 13, fontWeight: 'bold', textAlign: 'right' },
  celTxt: { color: '#1e1e3c', fontSize: 12 },
  status: { color: '#22c55e', fontSize: 12, fontWeight: '600', textAlign: 'center' },
  vazio:  { color: '#64748b', textAlign: 'center', marginTop: 60, fontSize: 15 },

  btnEditar: {
    backgroundColor: '#3b82f6', borderRadius: 6,
    paddingHorizontal: 8, paddingVertical: 5,
  },
  btnEditarTxt: { color: '#fff', fontSize: 12, fontWeight: 'bold' },
});
