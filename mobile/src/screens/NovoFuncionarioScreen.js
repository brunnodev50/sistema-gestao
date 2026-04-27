import React, { useState } from 'react';
import {
  View, Text, TextInput, TouchableOpacity, ScrollView,
  StyleSheet, ActivityIndicator, Alert, StatusBar,
} from 'react-native';
import { C } from '../config/colors';
import { api } from '../config/api';
import { mascararDocumento, mascararCelular } from '../utils/mascaras';

const TIPOS      = ['Pessoa Física', 'Pessoa Jurídica'];
const CATEGORIAS = ['Vendedor', 'Caixa', 'Estoquista', 'Gerente'];
const SEXOS      = ['M', 'F'];
const STATUS     = ['Ativo', 'Inativo'];

function Radio({ label, options, value, onChange }) {
  return (
    <View style={r.group}>
      <Text style={r.label}>{label}</Text>
      <View style={r.row}>
        {options.map((opt) => (
          <TouchableOpacity
            key={opt}
            style={[r.btn, value === opt && r.btnSel]}
            onPress={() => onChange(opt)}
            activeOpacity={0.7}>
            <Text style={[r.txt, value === opt && r.txtSel]}>{opt}</Text>
          </TouchableOpacity>
        ))}
      </View>
    </View>
  );
}

const r = StyleSheet.create({
  group: { marginBottom: 14 },
  label: { fontSize: 13, color: '#64748b', marginBottom: 6, fontWeight: '500' },
  row:   { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  btn:   {
    paddingHorizontal: 14, paddingVertical: 8,
    borderRadius: 8, borderWidth: 1.5, borderColor: '#cbd5e1',
    backgroundColor: '#fff',
  },
  btnSel: { borderColor: C.PRIMARIA, backgroundColor: C.PRIMARIA + '18' },
  txt:    { fontSize: 13, color: '#64748b' },
  txtSel: { color: C.PRIMARIA, fontWeight: 'bold' },
});

function Campo({ label, value, onChangeText, placeholder, keyboardType, secureTextEntry }) {
  return (
    <View style={s.campoWrap}>
      <Text style={s.campoLabel}>{label}</Text>
      <TextInput
        style={s.input}
        value={value}
        onChangeText={onChangeText}
        placeholder={placeholder ?? ''}
        placeholderTextColor="#94a3b8"
        keyboardType={keyboardType ?? 'default'}
        secureTextEntry={secureTextEntry ?? false}
        autoCapitalize="none"
      />
    </View>
  );
}

export default function NovoFuncionarioScreen({ route, navigation }) {
  const editando = route.params?.funcionario ?? null;

  const [tipo,         setTipo]         = useState(editando?.tipo          ?? 'Pessoa Física');
  const [nome,         setNome]         = useState(editando?.nome          ?? '');
  const [documento,    setDocumento]    = useState(editando?.documento      ?? '');
  const [ie,           setIe]           = useState(editando?.ie            ?? '');
  const [matricula,    setMatricula]    = useState(editando?.matricula      ?? '');
  const [email,        setEmail]        = useState(editando?.email          ?? '');
  const [celular,      setCelular]      = useState(editando?.celular        ?? '');
  const [celularWpp,   setCelularWpp]   = useState(editando?.celular_wpp    ?? false);
  const [loginUsuario, setLoginUsuario] = useState(editando?.login_usuario  ?? '');
  const [loginSenha,   setLoginSenha]   = useState('');
  const [categoria,    setCategoria]    = useState(editando?.categoria      ?? 'Vendedor');
  const [sexo,         setSexo]         = useState(editando?.sexo           ?? 'M');
  const [status,       setStatus]       = useState(editando?.status         ?? 'Ativo');
  const [salvando,     setSalvando]     = useState(false);

  async function salvar() {
    if (!nome.trim())         { Alert.alert('Aviso', 'Nome obrigatório.');            return; }
    if (!loginUsuario.trim()) { Alert.alert('Aviso', 'Login obrigatório.');           return; }
    if (!editando && !loginSenha.trim()) { Alert.alert('Aviso', 'Senha obrigatória.'); return; }

    setSalvando(true);
    const body = {
      tipo, nome: nome.trim(), documento: documento.trim(),
      ie: ie.trim(), matricula: matricula.trim(),
      email: email.trim(), celular: celular.trim(),
      celular_wpp: celularWpp ? 'true' : 'false',
      login_usuario: loginUsuario.trim(), login_senha: loginSenha.trim(),
      categoria, sexo, status,
    };
    try {
      if (editando) await api.editarFuncionario(editando.id, body);
      else          await api.criarFuncionario(body);
      navigation.goBack();
    } catch (e) {
      Alert.alert('Erro', e.message);
    } finally {
      setSalvando(false);
    }
  }

  return (
    <ScrollView style={s.container} contentContainerStyle={s.content} keyboardShouldPersistTaps="handled">
      <StatusBar barStyle="dark-content" backgroundColor="#f0f2fa" />

      <Radio label="Tipo" options={TIPOS} value={tipo} onChange={setTipo} />

      <Campo label="Nome *" value={nome} onChangeText={setNome} />
      <Campo
        label={tipo === 'Pessoa Jurídica' ? 'CNPJ' : 'CPF'}
        value={documento}
        onChangeText={(v) => setDocumento(mascararDocumento(v, tipo))}
        keyboardType="numeric"
        placeholder={tipo === 'Pessoa Jurídica' ? '00.000.000/0000-00' : '000.000.000-00'}
      />
      {tipo === 'Pessoa Jurídica' && (
        <Campo label="Inscrição Estadual" value={ie} onChangeText={setIe} />
      )}
      <Campo label="Matrícula" value={matricula} onChangeText={setMatricula} />
      <Campo label="E-mail" value={email} onChangeText={setEmail} keyboardType="email-address" />
      <Campo label="Celular" value={celular} onChangeText={(v) => setCelular(mascararCelular(v))} keyboardType="phone-pad" placeholder="(00) 90000-0000" />

      {/* WhatsApp toggle */}
      <TouchableOpacity
        style={s.wppRow}
        onPress={() => setCelularWpp(!celularWpp)}
        activeOpacity={0.7}>
        <View style={[s.check, celularWpp && s.checkSel]}>
          {celularWpp && <Text style={s.checkMark}>✓</Text>}
        </View>
        <Text style={s.wppLabel}>É WhatsApp</Text>
      </TouchableOpacity>

      <View style={s.separador} />
      <Text style={s.secao}>Acesso ao sistema</Text>

      <Campo label="Login *" value={loginUsuario} onChangeText={setLoginUsuario} />
      <Campo
        label={editando ? 'Nova senha (deixe em branco para manter)' : 'Senha *'}
        value={loginSenha}
        onChangeText={setLoginSenha}
        secureTextEntry
      />

      <View style={s.separador} />
      <Text style={s.secao}>Perfil</Text>

      <Radio label="Categoria" options={CATEGORIAS} value={categoria} onChange={setCategoria} />
      <Radio label="Sexo"      options={SEXOS}      value={sexo}      onChange={setSexo}      />
      <Radio label="Status"    options={STATUS}     value={status}    onChange={setStatus}    />

      <TouchableOpacity
        style={[s.btnSalvar, salvando && { opacity: 0.6 }]}
        onPress={salvar}
        disabled={salvando}
        activeOpacity={0.8}>
        {salvando
          ? <ActivityIndicator color="#fff" />
          : <Text style={s.btnSalvarTxt}>{editando ? 'Salvar Alterações' : 'Cadastrar Funcionário'}</Text>}
      </TouchableOpacity>
    </ScrollView>
  );
}

const s = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#f0f2fa' },
  content:   { padding: 16, paddingBottom: 32 },
  campoWrap: { marginBottom: 14 },
  campoLabel:{ fontSize: 13, color: '#64748b', marginBottom: 5, fontWeight: '500' },
  input: {
    backgroundColor: '#fff', borderRadius: 8,
    borderWidth: 1, borderColor: '#e2e8f0',
    paddingHorizontal: 12, paddingVertical: 10,
    fontSize: 14, color: '#1e1e3c',
  },
  wppRow: { flexDirection: 'row', alignItems: 'center', marginBottom: 14 },
  check: {
    width: 22, height: 22, borderRadius: 5,
    borderWidth: 1.5, borderColor: '#cbd5e1',
    backgroundColor: '#fff', alignItems: 'center', justifyContent: 'center',
    marginRight: 8,
  },
  checkSel: { borderColor: C.PRIMARIA, backgroundColor: C.PRIMARIA },
  checkMark:{ color: '#fff', fontWeight: 'bold', fontSize: 13 },
  wppLabel: { fontSize: 14, color: '#1e1e3c' },
  separador:{ height: 1, backgroundColor: '#e2e8f0', marginVertical: 16 },
  secao:    { fontSize: 13, fontWeight: 'bold', color: C.PRIMARIA, marginBottom: 12 },
  btnSalvar:{
    backgroundColor: C.PRIMARIA, borderRadius: 10,
    paddingVertical: 14, alignItems: 'center', marginTop: 8,
  },
  btnSalvarTxt: { color: '#fff', fontWeight: 'bold', fontSize: 15 },
});
