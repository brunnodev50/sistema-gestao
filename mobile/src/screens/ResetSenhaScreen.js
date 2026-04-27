import React, { useState, useRef } from 'react';
import {
  View, Text, TextInput, TouchableOpacity, ScrollView,
  StyleSheet, ActivityIndicator, Alert, StatusBar,
} from 'react-native';
import { C } from '../config/colors';
import { api } from '../config/api';

// ── Caixas OTP ────────────────────────────────────────────────────────────────

function CamposOTP({ value, onChange }) {
  const refs = [useRef(), useRef(), useRef(), useRef(), useRef(), useRef()];
  const digits = value.padEnd(6, '').split('').slice(0, 6);

  function handleChange(text, idx) {
    const d = text.replace(/\D/g, '');
    if (!d) return;
    const arr = value.padEnd(6, '').split('');
    arr[idx] = d[d.length - 1];
    const next = arr.join('').trimEnd();
    onChange(next);
    if (idx < 5) refs[idx + 1].current?.focus();
  }

  function handleKey(e, idx) {
    if (e.nativeEvent.key === 'Backspace') {
      if (digits[idx]) {
        const arr = value.padEnd(6, '').split('');
        arr[idx] = '';
        onChange(arr.join('').trimEnd());
      } else if (idx > 0) {
        refs[idx - 1].current?.focus();
        const arr = value.padEnd(6, '').split('');
        arr[idx - 1] = '';
        onChange(arr.join('').trimEnd());
      }
    }
  }

  return (
    <View style={o.row}>
      {[0, 1, 2, 3, 4, 5].map((i) => (
        <TextInput
          key={i}
          ref={refs[i]}
          style={[o.box, digits[i] && o.boxFilled]}
          value={digits[i] || ''}
          onChangeText={(t) => handleChange(t, i)}
          onKeyPress={(e) => handleKey(e, i)}
          keyboardType="number-pad"
          maxLength={1}
          selectTextOnFocus
          caretHidden
        />
      ))}
    </View>
  );
}

const o = StyleSheet.create({
  row: { flexDirection: 'row', justifyContent: 'center', gap: 10, marginVertical: 24 },
  box: {
    width: 46, height: 56, borderRadius: 10,
    borderWidth: 2, borderColor: '#cbd5e1',
    backgroundColor: '#fff',
    textAlign: 'center', fontSize: 22, fontWeight: 'bold', color: '#1e1e3c',
  },
  boxFilled: { borderColor: C.PRIMARIA },
});

// ── Tela principal ────────────────────────────────────────────────────────────

export default function ResetSenhaScreen({ navigation }) {
  const [passo,    setPasso]    = useState(1);   // 1 | 2 | 3
  const [login,    setLogin]    = useState('');
  const [otp,      setOtp]      = useState('');
  const [novaSenha,setNovaSenha]= useState('');
  const [confirmar,setConfirmar]= useState('');
  const [loading,  setLoading]  = useState(false);
  const [funcId,   setFuncId]   = useState(null);
  const [emailMask,setEmailMask]= useState('');

  // ── Passo 1 ────────────────────────────────────────────────────────────────

  async function solicitarCodigo() {
    if (!login.trim()) { Alert.alert('Aviso', 'Informe o login ou e-mail.'); return; }
    setLoading(true);
    try {
      const res = await api.resetSolicitar(login.trim());
      setFuncId(res.id);
      setEmailMask(res.email_mascarado);
      setPasso(2);
    } catch (e) {
      Alert.alert('Erro', e.message);
    } finally {
      setLoading(false);
    }
  }

  // ── Passo 2 ────────────────────────────────────────────────────────────────

  async function verificarCodigo() {
    if (otp.length < 6) { Alert.alert('Aviso', 'Digite o código completo de 6 dígitos.'); return; }
    setLoading(true);
    try {
      await api.resetVerificar(funcId, otp);
      setPasso(3);
    } catch (e) {
      Alert.alert('Código inválido', e.message);
      setOtp('');
    } finally {
      setLoading(false);
    }
  }

  // ── Passo 3 ────────────────────────────────────────────────────────────────

  async function confirmarSenha() {
    if (novaSenha.length < 4) { Alert.alert('Aviso', 'A senha deve ter ao menos 4 caracteres.'); return; }
    if (novaSenha !== confirmar) { Alert.alert('Aviso', 'As senhas não coincidem.'); return; }
    setLoading(true);
    try {
      await api.resetConfirmar(funcId, novaSenha);
      Alert.alert('Senha redefinida!', 'Você já pode fazer login com a nova senha.', [
        { text: 'OK', onPress: () => navigation.goBack() },
      ]);
    } catch (e) {
      Alert.alert('Erro', e.message);
    } finally {
      setLoading(false);
    }
  }

  // ── Render ─────────────────────────────────────────────────────────────────

  return (
    <ScrollView
      style={s.container}
      contentContainerStyle={s.content}
      keyboardShouldPersistTaps="handled">
      <StatusBar barStyle="light-content" backgroundColor={C.PRIMARIA} />

      {/* Indicador de passos */}
      <View style={s.steps}>
        {[1, 2, 3].map((n) => (
          <React.Fragment key={n}>
            <View style={[s.step, passo >= n && s.stepAtivo]}>
              <Text style={[s.stepTxt, passo >= n && s.stepTxtAtivo]}>{n}</Text>
            </View>
            {n < 3 && <View style={[s.stepLine, passo > n && s.stepLineAtiva]} />}
          </React.Fragment>
        ))}
      </View>

      {/* ── Passo 1: login/e-mail ── */}
      {passo === 1 && (
        <View style={s.card}>
          <Text style={s.titulo}>Redefinir Senha</Text>
          <Text style={s.sub}>Informe seu login ou e-mail cadastrado</Text>

          <Text style={s.label}>Login ou E-mail</Text>
          <TextInput
            style={s.input}
            value={login}
            onChangeText={setLogin}
            placeholder="ex: joao.silva"
            placeholderTextColor="#94a3b8"
            autoCapitalize="none"
            autoFocus
            onSubmitEditing={solicitarCodigo}
          />

          <Text style={s.nota}>
            Um código de 6 dígitos será enviado para o e-mail cadastrado no seu perfil.
          </Text>

          <TouchableOpacity
            style={[s.btn, loading && { opacity: 0.6 }]}
            onPress={solicitarCodigo}
            disabled={loading}
            activeOpacity={0.8}>
            {loading
              ? <ActivityIndicator color="#fff" />
              : <Text style={s.btnTxt}>Enviar Código</Text>}
          </TouchableOpacity>

          <TouchableOpacity style={s.linkVoltar} onPress={() => navigation.goBack()}>
            <Text style={s.linkVoltarTxt}>← Voltar ao login</Text>
          </TouchableOpacity>
        </View>
      )}

      {/* ── Passo 2: código OTP ── */}
      {passo === 2 && (
        <View style={s.card}>
          <Text style={s.titulo}>Verificar Código</Text>
          <Text style={s.sub}>Digite o código de 6 dígitos enviado para</Text>
          <Text style={s.emailMask}>{emailMask}</Text>

          <CamposOTP value={otp} onChange={setOtp} />

          <TouchableOpacity
            style={[s.btn, loading && { opacity: 0.6 }]}
            onPress={verificarCodigo}
            disabled={loading}
            activeOpacity={0.8}>
            {loading
              ? <ActivityIndicator color="#fff" />
              : <Text style={s.btnTxt}>Verificar</Text>}
          </TouchableOpacity>

          <TouchableOpacity
            style={s.linkVoltar}
            onPress={() => { setPasso(1); setOtp(''); }}>
            <Text style={s.linkVoltarTxt}>← Voltar / Reenviar código</Text>
          </TouchableOpacity>
        </View>
      )}

      {/* ── Passo 3: nova senha ── */}
      {passo === 3 && (
        <View style={s.card}>
          <Text style={s.titulo}>Nova Senha</Text>
          <Text style={s.sub}>Crie uma nova senha para sua conta</Text>

          <Text style={s.label}>Nova Senha</Text>
          <TextInput
            style={s.input}
            value={novaSenha}
            onChangeText={setNovaSenha}
            placeholder="Mínimo 4 caracteres"
            placeholderTextColor="#94a3b8"
            secureTextEntry
            autoFocus
          />

          <Text style={s.label}>Confirmar Nova Senha</Text>
          <TextInput
            style={[
              s.input,
              confirmar.length > 0 && novaSenha !== confirmar && s.inputErro,
            ]}
            value={confirmar}
            onChangeText={setConfirmar}
            placeholder="Repita a senha"
            placeholderTextColor="#94a3b8"
            secureTextEntry
            onSubmitEditing={confirmarSenha}
          />
          {confirmar.length > 0 && novaSenha !== confirmar && (
            <Text style={s.erroTxt}>As senhas não coincidem</Text>
          )}

          <TouchableOpacity
            style={[s.btn, { marginTop: 24 }, loading && { opacity: 0.6 }]}
            onPress={confirmarSenha}
            disabled={loading}
            activeOpacity={0.8}>
            {loading
              ? <ActivityIndicator color="#fff" />
              : <Text style={s.btnTxt}>Redefinir Senha</Text>}
          </TouchableOpacity>
        </View>
      )}
    </ScrollView>
  );
}

const s = StyleSheet.create({
  container: { flex: 1, backgroundColor: C.PRIMARIA },
  content:   { flexGrow: 1, justifyContent: 'center', padding: 24, paddingTop: 60 },

  steps: {
    flexDirection: 'row', alignItems: 'center',
    justifyContent: 'center', marginBottom: 28,
  },
  step: {
    width: 32, height: 32, borderRadius: 16,
    backgroundColor: 'rgba(255,255,255,0.25)',
    alignItems: 'center', justifyContent: 'center',
  },
  stepAtivo: { backgroundColor: '#fff' },
  stepTxt:    { color: 'rgba(255,255,255,0.7)', fontWeight: 'bold', fontSize: 14 },
  stepTxtAtivo: { color: C.PRIMARIA },
  stepLine: { flex: 1, height: 2, backgroundColor: 'rgba(255,255,255,0.25)', maxWidth: 48 },
  stepLineAtiva: { backgroundColor: '#fff' },

  card: {
    backgroundColor: '#fff', borderRadius: 20,
    padding: 28, elevation: 8,
    shadowColor: '#000', shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.3, shadowRadius: 8,
  },
  titulo:    { fontSize: 22, fontWeight: 'bold', color: '#1e1e3c', textAlign: 'center', marginBottom: 6 },
  sub:       { fontSize: 14, color: '#64748b', textAlign: 'center', marginBottom: 4 },
  emailMask: { fontSize: 14, fontWeight: 'bold', color: '#22c55e', textAlign: 'center', marginBottom: 4 },
  nota: {
    fontSize: 12, color: '#94a3b8',
    textAlign: 'center', marginVertical: 16, lineHeight: 18,
  },
  label: { fontSize: 14, fontWeight: '600', color: '#1e1e3c', marginBottom: 6, marginTop: 14 },
  input: {
    backgroundColor: '#f1f5f9', borderRadius: 10,
    borderWidth: 1.5, borderColor: '#e2e8f0',
    paddingHorizontal: 14, paddingVertical: 12,
    fontSize: 15, color: '#1e1e3c',
  },
  inputErro: { borderColor: '#ef4444' },
  erroTxt:   { color: '#ef4444', fontSize: 12, marginTop: 4 },
  btn: {
    backgroundColor: C.PRIMARIA, borderRadius: 10,
    paddingVertical: 14, alignItems: 'center', marginTop: 8,
  },
  btnTxt:       { color: '#fff', fontWeight: 'bold', fontSize: 16 },
  linkVoltar:   { alignItems: 'center', marginTop: 16 },
  linkVoltarTxt:{ color: C.PRIMARIA, fontWeight: '600', fontSize: 14 },
});
