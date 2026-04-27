import React, { useState } from 'react';
import {
  View, Text, TextInput, TouchableOpacity, ScrollView,
  StyleSheet, ActivityIndicator, Alert, StatusBar, Image,
} from 'react-native';
import { Picker } from '@react-native-picker/picker';
import * as ImagePicker from 'expo-image-picker';
import * as ImageManipulator from 'expo-image-manipulator';
import { C } from '../config/colors';
import { api } from '../config/api';

const UNIDADES = ['UN', 'KG', 'L', 'CX', 'PC', 'M', 'HR', 'PAR'];

const CATEGORIAS = [
  '', 'Alimentos',
  'Bebidas Alcoólicas', 'Bebidas Não Alcoólicas',
  'Laticínios', 'Frios & Embutidos',
  'Carnes & Aves', 'Hortifruti',
  'Padaria & Confeitaria', 'Congelados', 'Mercearia',
  'Higiene Pessoal', 'Limpeza & Conservação',
  'Cosméticos & Perfumaria', 'Medicamentos', 'Suplementos',
  'Vestuário', 'Calçados', 'Acessórios',
  'Eletrodomésticos', 'Eletrônicos',
  'Informática', 'Celulares & Tablets',
  'Ferramentas', 'Materiais de Construção',
  'Móveis', 'Decoração',
  'Papelaria & Escritório', 'Brinquedos & Games',
  'Esporte & Lazer', 'Automotivo',
  'Agropecuária', 'Sementes & Mudas',
  'Fertilizantes & Defensivos', 'Pet Shop',
  'Serviços', 'Outros',
];

export default function NovoProdutoScreen({ navigation, route }) {
  const produtoExistente = route.params?.produto ?? null;
  const modoEdicao = produtoExistente !== null;

  const fmt = (v) => v != null && v !== '' ? String(v).replace('.', ',') : '';

  const [codigo,       setCodigo]       = useState(produtoExistente?.codigo       ?? '');
  const [nome,         setNome]         = useState(produtoExistente?.nome         ?? '');
  const [descricao,    setDescricao]    = useState(produtoExistente?.descricao    ?? '');
  const [categoria,    setCategoria]    = useState(produtoExistente?.categoria    ?? '');
  const [unidade,      setUnidade]      = useState(produtoExistente?.unidade      ?? 'UN');
  const [precoCusto,   setPrecoCusto]   = useState(fmt(produtoExistente?.preco_custo));
  const [precoVenda,   setPrecoVenda]   = useState(fmt(produtoExistente?.preco_venda));
  const [estoqueAtual, setEstoqueAtual] = useState(fmt(produtoExistente?.estoque_atual) || '0');
  const [estoqueMin,   setEstoqueMin]   = useState(fmt(produtoExistente?.estoque_minimo) || '0');
  const [status,       setStatus]       = useState(produtoExistente?.status       ?? 'Ativo');

  const imgB64Inicial = produtoExistente?.imagem_base64 || null;
  const [imagemUri,    setImagemUri]    = useState(
    imgB64Inicial ? `data:image/jpeg;base64,${imgB64Inicial}` : null
  );
  const [imagemBase64, setImagemBase64] = useState(imgB64Inicial);
  const [loading,      setLoading]      = useState(false);

  async function processarImagem(uri) {
    const manipulada = await ImageManipulator.manipulateAsync(
      uri,
      [{ resize: { width: 400, height: 400 } }],
      { compress: 0.6, format: ImageManipulator.SaveFormat.JPEG, base64: true }
    );
    setImagemUri(manipulada.uri);
    setImagemBase64(manipulada.base64);
  }

  async function escolherImagem() {
    const { status: perm } = await ImagePicker.requestMediaLibraryPermissionsAsync();
    if (perm !== 'granted') { Alert.alert('Permissão negada', 'Permita o acesso à galeria nas configurações.'); return; }
    const result = await ImagePicker.launchImageLibraryAsync({
      mediaTypes: ImagePicker.MediaTypeOptions.Images,
      allowsEditing: true, aspect: [1, 1], quality: 1,
    });
    if (!result.canceled && result.assets[0]) await processarImagem(result.assets[0].uri);
  }

  async function tirarFoto() {
    const { status: perm } = await ImagePicker.requestCameraPermissionsAsync();
    if (perm !== 'granted') { Alert.alert('Permissão negada', 'Permita o acesso à câmera nas configurações.'); return; }
    const result = await ImagePicker.launchCameraAsync({
      allowsEditing: true, aspect: [1, 1], quality: 1,
    });
    if (!result.canceled && result.assets[0]) await processarImagem(result.assets[0].uri);
  }

  function opcoesImagem() {
    Alert.alert('Imagem do Produto', 'Escolha uma opção:', [
      { text: 'Galeria',  onPress: escolherImagem },
      { text: 'Câmera',   onPress: tirarFoto },
      { text: 'Cancelar', style: 'cancel' },
    ]);
  }

  async function salvar() {
    if (!nome.trim())                         { Alert.alert('Atenção', 'Nome é obrigatório.'); return; }
    if (!precoVenda || Number(precoVenda.replace(',','.')) <= 0) {
      Alert.alert('Atenção', 'Informe o preço de venda.'); return;
    }
    setLoading(true);
    const dados = {
      codigo, nome, descricao, categoria, unidade,
      preco_custo: precoCusto || '0', preco_venda: precoVenda,
      estoque_atual: estoqueAtual || '0', estoque_minimo: estoqueMin || '0',
      status,
      ...(imagemBase64 ? { imagem_base64: imagemBase64 } : {}),
    };
    try {
      if (modoEdicao) {
        await api.editarProduto(produtoExistente.id, dados);
        Alert.alert('Sucesso', 'Produto atualizado!', [{ text: 'OK', onPress: () => navigation.goBack() }]);
      } else {
        await api.criarProduto(dados);
        Alert.alert('Sucesso', 'Produto cadastrado!', [{ text: 'OK', onPress: () => navigation.goBack() }]);
      }
    } catch (e) {
      Alert.alert('Erro', e.message);
    } finally {
      setLoading(false);
    }
  }

  const Opcao = ({ valor, atual, onPress, label }) => (
    <TouchableOpacity style={s.opcao} onPress={onPress} activeOpacity={0.7}>
      <View style={s.radio}>
        {atual === valor && <View style={s.radioDot} />}
      </View>
      <Text style={s.opcaoTxt}>{label}</Text>
    </TouchableOpacity>
  );

  const Campo = ({ label, obrigatorio, ...props }) => (
    <>
      <Text style={s.label}>{label}{obrigatorio ? ' *' : ''}</Text>
      <TextInput style={s.input} placeholderTextColor="#aaa" {...props} />
    </>
  );

  return (
    <ScrollView style={s.container} contentContainerStyle={{ padding: 20, paddingBottom: 40 }}>
      <StatusBar barStyle="dark-content" backgroundColor="#f0f2fa" />

      {/* Imagem do produto */}
      <Text style={s.label}>Imagem do Produto</Text>
      <TouchableOpacity style={s.imagemWrap} onPress={opcoesImagem} activeOpacity={0.8}>
        {imagemUri
          ? <Image source={{ uri: imagemUri }} style={s.imagem} resizeMode="cover" />
          : (
            <View style={s.imagemPlaceholder}>
              <Text style={s.imagemIcone}>📷</Text>
              <Text style={s.imagemTxt}>Toque para adicionar imagem</Text>
            </View>
          )}
      </TouchableOpacity>
      {imagemUri && (
        <TouchableOpacity onPress={() => { setImagemUri(null); setImagemBase64(null); }}>
          <Text style={s.removerTxt}>Remover imagem</Text>
        </TouchableOpacity>
      )}

      <Campo label="Código" placeholder="Ex: 001" value={codigo} onChangeText={setCodigo} />
      <Campo label="Nome" obrigatorio placeholder="Nome do produto" value={nome} onChangeText={setNome} />
      <Campo label="Descrição" placeholder="Opcional" value={descricao} onChangeText={setDescricao} />

      <Text style={s.label}>Categoria</Text>
      <View style={s.pickerWrap}>
        <Picker selectedValue={categoria} onValueChange={setCategoria} style={s.picker} dropdownIconColor="#64748b">
          {CATEGORIAS.map((c) => <Picker.Item key={c} label={c || '— Selecione —'} value={c} color="#1e1e3c" />)}
        </Picker>
      </View>

      <Text style={s.label}>Unidade</Text>
      <View style={s.pickerWrap}>
        <Picker selectedValue={unidade} onValueChange={setUnidade} style={s.picker} dropdownIconColor="#64748b">
          {UNIDADES.map((u) => <Picker.Item key={u} label={u} value={u} color="#1e1e3c" />)}
        </Picker>
      </View>

      {/* Preços */}
      <Text style={s.secao}>Preços</Text>
      <View style={s.divisor} />
      <Campo label="Preço de Custo (R$)" placeholder="0,00" keyboardType="decimal-pad"
        value={precoCusto} onChangeText={setPrecoCusto} />
      <Campo label="Preço de Venda (R$)" obrigatorio placeholder="0,00" keyboardType="decimal-pad"
        value={precoVenda} onChangeText={setPrecoVenda} />

      {/* Estoque */}
      <Text style={s.secao}>Estoque</Text>
      <View style={s.divisor} />
      <Campo label="Quantidade Atual" placeholder="0" keyboardType="decimal-pad"
        value={estoqueAtual} onChangeText={setEstoqueAtual} />
      <Campo label="Quantidade Mínima" placeholder="0" keyboardType="decimal-pad"
        value={estoqueMin} onChangeText={setEstoqueMin} />

      {/* Status */}
      <View style={s.divisor} />
      <Text style={s.label}>Status</Text>
      <View style={s.opcaoRow}>
        <Opcao valor="Ativo"   atual={status} label="Ativo"   onPress={() => setStatus('Ativo')} />
        <Opcao valor="Inativo" atual={status} label="Inativo" onPress={() => setStatus('Inativo')} />
      </View>

      <TouchableOpacity style={s.btn} onPress={salvar} disabled={loading}>
        {loading ? <ActivityIndicator color="#fff" /> : <Text style={s.btnTxt}>Salvar Produto</Text>}
      </TouchableOpacity>
    </ScrollView>
  );
}

const s = StyleSheet.create({
  container:  { flex: 1, backgroundColor: '#f0f2fa' },
  label:      { color: '#1e1e3c', fontSize: 14, fontWeight: '600', marginBottom: 6, marginTop: 12 },
  input: {
    backgroundColor: '#fff', color: '#1e1e3c',
    borderRadius: 8, borderWidth: 1, borderColor: '#dde1f0',
    paddingHorizontal: 12, paddingVertical: 10, fontSize: 14, marginBottom: 4,
  },
  pickerWrap: { backgroundColor: '#fff', borderRadius: 8, borderWidth: 1, borderColor: '#dde1f0', marginBottom: 4 },
  picker:     { color: '#1e1e3c' },
  secao:      { color: C.PRIMARIA, fontWeight: 'bold', fontSize: 14, marginTop: 20, marginBottom: 4 },
  divisor:    { height: 1, backgroundColor: '#dde1f0', marginBottom: 4 },
  opcaoRow:   { flexDirection: 'row', gap: 24, marginTop: 6 },
  opcao:      { flexDirection: 'row', alignItems: 'center', gap: 6 },
  radio: {
    width: 18, height: 18, borderRadius: 9,
    borderWidth: 2, borderColor: C.PRIMARIA,
    alignItems: 'center', justifyContent: 'center',
  },
  radioDot:  { width: 9, height: 9, borderRadius: 5, backgroundColor: C.PRIMARIA },
  opcaoTxt:  { color: '#1e1e3c', fontSize: 13 },
  imagemWrap: {
    width: '100%', height: 180, borderRadius: 12,
    borderWidth: 2, borderColor: '#dde1f0', borderStyle: 'dashed',
    overflow: 'hidden', backgroundColor: '#fff', marginBottom: 4,
  },
  imagem:            { width: '100%', height: '100%' },
  imagemPlaceholder: { flex: 1, alignItems: 'center', justifyContent: 'center' },
  imagemIcone:       { fontSize: 36, marginBottom: 8 },
  imagemTxt:         { color: '#94a3b8', fontSize: 13 },
  removerTxt:        { color: '#ef4444', fontSize: 13, textAlign: 'center', marginBottom: 4 },

  btn: {
    backgroundColor: C.PRIMARIA, borderRadius: 10,
    paddingVertical: 14, alignItems: 'center', marginTop: 24,
  },
  btnTxt: { color: '#fff', fontWeight: 'bold', fontSize: 16 },
});
