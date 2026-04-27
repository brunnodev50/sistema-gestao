import React, { useState } from 'react';
import {
  View, Text, TextInput, TouchableOpacity, ScrollView,
  StyleSheet, ActivityIndicator, Alert, StatusBar,
} from 'react-native';
import { C } from '../config/colors';
import { api } from '../config/api';
import { mascararDocumento, mascararCelular, mascararFixo } from '../utils/mascaras';

function normalizaTipo(t) {
  if (!t) return 'Pessoa Jurídica';
  return t.toLowerCase().includes('f') && !t.toLowerCase().includes('jur')
    ? 'Pessoa Física' : 'Pessoa Jurídica';
}

export default function NovoFornecedorScreen({ navigation, route }) {
  const fn = route.params?.fornecedor ?? null;
  const modoEdicao = fn !== null;

  const [tipo,       setTipo]       = useState(normalizaTipo(fn?.tipo));
  const [nome,       setNome]       = useState(fn?.nome        ?? '');
  const [documento,  setDocumento]  = useState(fn?.documento   ?? '');
  const [ie,         setIe]         = useState(fn?.ie          ?? '');
  const [email,      setEmail]      = useState(fn?.email       ?? '');
  const [telFixo,    setTelFixo]    = useState(fn?.tel_fixo    ?? '');
  const [telFixoWpp, setTelFixoWpp] = useState(fn?.tel_fixo_wpp ?? false);
  const [celular,    setCelular]    = useState(fn?.celular     ?? '');
  const [celularWpp, setCelularWpp] = useState(fn?.celular_wpp ?? false);
  const [status,     setStatus]     = useState(fn?.status      ?? 'Ativo');
  const [observacao, setObservacao] = useState(fn?.observacao  ?? '');
  const [loading,    setLoading]    = useState(false);

  async function salvar() {
    if (!nome.trim()) { Alert.alert('Atenção', 'Nome é obrigatório.'); return; }
    setLoading(true);
    const dados = {
      tipo, nome, documento, ie, email,
      tel_fixo: telFixo, tel_fixo_wpp: String(telFixoWpp),
      celular,  celular_wpp: String(celularWpp),
      status,   observacao,
    };
    try {
      if (modoEdicao) {
        await api.editarFornecedor(fn.id, dados);
        Alert.alert('Sucesso', 'Fornecedor atualizado!', [{ text: 'OK', onPress: () => navigation.goBack() }]);
      } else {
        await api.criarFornecedor(dados);
        Alert.alert('Sucesso', 'Fornecedor cadastrado!', [{ text: 'OK', onPress: () => navigation.goBack() }]);
      }
    } catch (e) {
      Alert.alert('Erro', e.message);
    } finally {
      setLoading(false);
    }
  }

  const Opcao = ({ valor, atual, onPress, label }) => (
    <TouchableOpacity style={s.opcao} onPress={onPress} activeOpacity={0.7}>
      <View style={s.radio}>{atual === valor && <View style={s.radioDot} />}</View>
      <Text style={s.opcaoTxt}>{label}</Text>
    </TouchableOpacity>
  );

  const Checkbox = ({ value, onPress, label }) => (
    <TouchableOpacity style={s.checkRow} onPress={onPress} activeOpacity={0.7}>
      <View style={[s.check, value && s.checkAtivo]}>
        {value && <Text style={s.checkMark}>✓</Text>}
      </View>
      <Text style={s.checkTxt}>{label}</Text>
    </TouchableOpacity>
  );

  return (
    <ScrollView style={s.container} contentContainerStyle={{ padding: 20, paddingBottom: 40 }}>
      <StatusBar barStyle="dark-content" backgroundColor="#f0f2fa" />

      {/* Tipo */}
      <View style={s.tipoRow}>
        <Opcao valor="Pessoa Física"   atual={tipo} label="Pessoa Física (CPF)"
          onPress={() => { setTipo('Pessoa Física');   setDocumento(''); }} />
        <Opcao valor="Pessoa Jurídica" atual={tipo} label="Pessoa Jurídica (CNPJ)"
          onPress={() => { setTipo('Pessoa Jurídica'); setDocumento(''); }} />
      </View>

      <Text style={s.label}>Nome / Razão Social *</Text>
      <TextInput style={s.input} placeholder="Nome do fornecedor" placeholderTextColor="#aaa"
        value={nome} onChangeText={setNome} />

      <Text style={s.label}>{tipo === 'Pessoa Física' ? 'CPF *' : 'CNPJ *'}</Text>
      <TextInput style={s.input}
        placeholder={tipo === 'Pessoa Física' ? '000.000.000-00' : '00.000.000/0001-00'}
        placeholderTextColor="#aaa" keyboardType="numeric"
        value={documento}
        onChangeText={(v) => setDocumento(mascararDocumento(v, tipo))} />

      <Text style={s.label}>IE / Inscrição Estadual</Text>
      <TextInput style={s.input} placeholder="Opcional" placeholderTextColor="#aaa"
        value={ie} onChangeText={setIe} />

      <Text style={s.label}>E-mail</Text>
      <TextInput style={s.input} placeholder="email@fornecedor.com" placeholderTextColor="#aaa"
        keyboardType="email-address" autoCapitalize="none"
        value={email} onChangeText={setEmail} />

      {/* Contato */}
      <Text style={s.secao}>Contato</Text>
      <View style={s.divisor} />

      <Text style={s.label}>Telefone Fixo</Text>
      <View style={s.campoComCheck}>
        <TextInput style={[s.input, { flex: 1, marginBottom: 0 }]}
          placeholder="(00) 0000-0000" placeholderTextColor="#aaa"
          keyboardType="phone-pad" value={telFixo} onChangeText={(v) => setTelFixo(mascararFixo(v))} />
        <Checkbox value={telFixoWpp} onPress={() => setTelFixoWpp(!telFixoWpp)} label="WhatsApp" />
      </View>

      <Text style={s.label}>Celular</Text>
      <View style={s.campoComCheck}>
        <TextInput style={[s.input, { flex: 1, marginBottom: 0 }]}
          placeholder="(00) 90000-0000" placeholderTextColor="#aaa"
          keyboardType="phone-pad" value={celular} onChangeText={(v) => setCelular(mascararCelular(v))} />
        <Checkbox value={celularWpp} onPress={() => setCelularWpp(!celularWpp)} label="WhatsApp" />
      </View>

      {/* Status */}
      <View style={s.divisor} />
      <Text style={s.label}>Status</Text>
      <View style={s.tipoRow}>
        <Opcao valor="Ativo"   atual={status} label="Ativo"   onPress={() => setStatus('Ativo')} />
        <Opcao valor="Inativo" atual={status} label="Inativo" onPress={() => setStatus('Inativo')} />
      </View>

      <Text style={s.label}>Observação</Text>
      <TextInput style={[s.input, { height: 80, textAlignVertical: 'top' }]}
        placeholder="Opcional" placeholderTextColor="#aaa" multiline
        value={observacao} onChangeText={setObservacao} />

      <TouchableOpacity style={s.btn} onPress={salvar} disabled={loading}>
        {loading ? <ActivityIndicator color="#fff" /> : <Text style={s.btnTxt}>Salvar Fornecedor</Text>}
      </TouchableOpacity>
    </ScrollView>
  );
}

const s = StyleSheet.create({
  container:    { flex: 1, backgroundColor: '#f0f2fa' },
  tipoRow:      { flexDirection: 'row', flexWrap: 'wrap', gap: 16, marginBottom: 16, marginTop: 4 },
  opcao:        { flexDirection: 'row', alignItems: 'center', gap: 6 },
  radio: {
    width: 18, height: 18, borderRadius: 9,
    borderWidth: 2, borderColor: C.PRIMARIA,
    alignItems: 'center', justifyContent: 'center',
  },
  radioDot:     { width: 9, height: 9, borderRadius: 5, backgroundColor: C.PRIMARIA },
  opcaoTxt:     { color: '#1e1e3c', fontSize: 13 },
  label:        { color: '#1e1e3c', fontSize: 14, fontWeight: '600', marginBottom: 6, marginTop: 12 },
  input: {
    backgroundColor: '#fff', color: '#1e1e3c',
    borderRadius: 8, borderWidth: 1, borderColor: '#dde1f0',
    paddingHorizontal: 12, paddingVertical: 10, fontSize: 14, marginBottom: 4,
  },
  secao:        { color: C.PRIMARIA, fontWeight: 'bold', fontSize: 14, marginTop: 20, marginBottom: 4 },
  divisor:      { height: 1, backgroundColor: '#dde1f0', marginBottom: 4 },
  campoComCheck:{ flexDirection: 'row', alignItems: 'center', gap: 10, marginBottom: 4 },
  checkRow:     { flexDirection: 'row', alignItems: 'center', gap: 6 },
  check: {
    width: 18, height: 18, borderRadius: 4,
    borderWidth: 2, borderColor: C.PRIMARIA,
    alignItems: 'center', justifyContent: 'center',
  },
  checkAtivo:   { backgroundColor: C.PRIMARIA },
  checkMark:    { color: '#fff', fontSize: 11, fontWeight: 'bold' },
  checkTxt:     { color: C.PRIMARIA, fontSize: 13, fontWeight: '600' },
  btn: {
    backgroundColor: C.PRIMARIA, borderRadius: 10,
    paddingVertical: 14, alignItems: 'center', marginTop: 24,
  },
  btnTxt: { color: '#fff', fontWeight: 'bold', fontSize: 16 },
});
