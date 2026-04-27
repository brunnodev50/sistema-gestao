import React, { useState } from 'react';
import {
  View, Text, TextInput, TouchableOpacity,
  StyleSheet, ActivityIndicator, Alert,
  KeyboardAvoidingView, Platform, StatusBar,
} from 'react-native';
import { C } from '../config/colors';
import { api } from '../config/api';

export default function LoginScreen({ navigation }) {
  const [usuario, setUsuario] = useState('');
  const [senha,   setSenha]   = useState('');
  const [loading, setLoading] = useState(false);

  async function handleLogin() {
    if (!usuario.trim() || !senha.trim()) {
      Alert.alert('Atenção', 'Preencha usuário e senha.');
      return;
    }
    setLoading(true);
    try {
      const funcionario = await api.login(usuario.trim(), senha);
      navigation.replace('Home', { funcionario });
    } catch (e) {
      Alert.alert('Acesso negado', e.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <KeyboardAvoidingView style={s.container} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      <StatusBar barStyle="light-content" backgroundColor={C.PRIMARIA} />

      <View style={s.card}>
        <Text style={s.titulo}>Bem-vindo de volta</Text>
        <Text style={s.subtitulo}>Faça login para continuar</Text>

        <Text style={s.label}>Usuário</Text>
        <TextInput
          style={s.input}
          placeholder="Digite seu usuário"
          placeholderTextColor="#aaa"
          autoCapitalize="none"
          value={usuario}
          onChangeText={setUsuario}
        />

        <Text style={s.label}>Senha</Text>
        <TextInput
          style={s.input}
          placeholder="Digite sua senha"
          placeholderTextColor="#aaa"
          secureTextEntry
          value={senha}
          onChangeText={setSenha}
          onSubmitEditing={handleLogin}
        />

        <TouchableOpacity style={s.btn} onPress={handleLogin} disabled={loading}>
          {loading
            ? <ActivityIndicator color="#fff" />
            : <Text style={s.btnTxt}>Entrar</Text>}
        </TouchableOpacity>

        <TouchableOpacity style={s.linkEsqueci} onPress={() => navigation.navigate('ResetSenha')}>
          <Text style={s.linkEsqueciTxt}>Esqueceu a senha?</Text>
        </TouchableOpacity>
      </View>
    </KeyboardAvoidingView>
  );
}

const s = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: C.PRIMARIA,
    justifyContent: 'center',
    alignItems: 'center',
    paddingHorizontal: 24,
  },
  card: {
    width: '100%',
    backgroundColor: '#f0f2fa',
    borderRadius: 20,
    padding: 28,
    elevation: 8,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.3,
    shadowRadius: 8,
  },
  titulo:    { fontSize: 22, fontWeight: 'bold', color: '#1e1e3c', textAlign: 'center', marginBottom: 4 },
  subtitulo: { fontSize: 14, color: '#64748b', textAlign: 'center', marginBottom: 24 },
  label:     { color: '#1e1e3c', fontSize: 14, fontWeight: '600', marginBottom: 6 },
  input: {
    backgroundColor: '#fff',
    color: '#1e1e3c',
    borderRadius: 10,
    borderWidth: 1,
    borderColor: '#dde1f0',
    paddingHorizontal: 14,
    paddingVertical: 12,
    fontSize: 15,
    marginBottom: 16,
  },
  btn: {
    backgroundColor: C.PRIMARIA,
    borderRadius: 10,
    paddingVertical: 14,
    alignItems: 'center',
    marginTop: 4,
  },
  btnTxt: { color: '#fff', fontWeight: 'bold', fontSize: 16 },
  linkEsqueci:    { alignItems: 'center', marginTop: 16 },
  linkEsqueciTxt: { color: C.PRIMARIA, fontWeight: '600', fontSize: 14 },
});
