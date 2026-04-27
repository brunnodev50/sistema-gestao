import React from 'react';
import {
  View, Text, TouchableOpacity, StyleSheet,
  ScrollView, Dimensions, StatusBar,
} from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { C } from '../config/colors';

const { width } = Dimensions.get('window');
const TILE = (width - 48) / 2;

const MENU = [
  { label: 'PDV',           icon: '🛒', cor: '#22c55e',  tela: 'PdvStack',            pdv: true },
  { label: 'Histórico',     icon: '📋', cor: '#f59e0b',  tela: 'VendasStack'          },
  { label: 'Clientes',      icon: '👥', cor: C.PRIMARIA, tela: 'ClientesStack'        },
  { label: 'Produtos',      icon: '📦', cor: '#7c3aed',  tela: 'ProdutosStack'        },
  { label: 'Fornecedores',  icon: '🏭', cor: '#0891b2',  tela: 'FornecedoresStack'    },
  { label: 'Funcionários',  icon: '👤', cor: '#db2777',  tela: 'FuncionariosStack'    },
  { label: 'Movimentação',  icon: '📊', cor: '#ea580c',  tela: 'MovimentacaoStack',   func: true },
  { label: 'Est. Estoque',  icon: '📈', cor: '#0e7490',  tela: 'RelEstoqueStack'      },
  { label: 'Est. Financ.',  icon: '💰', cor: '#16a34a',  tela: 'RelFinanceiroStack'   },
];

export default function HomeScreen({ navigation, route }) {
  const { funcionario } = route.params;
  const insets = useSafeAreaInsets();

  return (
    <View style={[s.container, { paddingTop: insets.top }]}>
      <StatusBar barStyle="light-content" backgroundColor={C.BG_ESCURO} />

      <View style={s.header}>
        <Text style={s.titulo}>Sistema</Text>
        <Text style={s.subtitulo}>Olá, {funcionario.nome.split(' ')[0]}</Text>
      </View>

      <ScrollView contentContainerStyle={s.grid}>
        {MENU.map((item) => (
          <TouchableOpacity
            key={item.label}
            style={[s.tile, { borderTopColor: item.cor }]}
            activeOpacity={0.75}
            onPress={() => {
              if (item.pdv)  navigation.navigate(item.tela, { screen: 'PdvMain',   params: { funcionario } });
              else if (item.func) navigation.navigate(item.tela, { screen: 'MovimentacaoMain', params: { funcionario } });
              else navigation.navigate(item.tela);
            }}
          >
            <View style={[s.iconBox, { backgroundColor: item.cor + '33' }]}>
              <Text style={s.icon}>{item.icon}</Text>
            </View>
            <Text style={s.tileLabel}>{item.label}</Text>
          </TouchableOpacity>
        ))}
      </ScrollView>

      <View style={[s.footer, { paddingBottom: insets.bottom + 12 }]}>
        <Text style={s.footerTxt}>{funcionario.categoria} · {funcionario.login_usuario}</Text>
      </View>
    </View>
  );
}

const s = StyleSheet.create({
  container: { flex: 1, backgroundColor: C.BG_ESCURO },
  header: {
    paddingHorizontal: 20, paddingVertical: 20,
    borderBottomWidth: 1, borderBottomColor: C.BORDA,
    backgroundColor: C.BG_SIDEBAR,
  },
  titulo:    { fontSize: 22, fontWeight: 'bold', color: C.TEXTO_CLARO },
  subtitulo: { fontSize: 14, color: C.TEXTO_MUTED, marginTop: 2 },
  grid: {
    flexDirection: 'row', flexWrap: 'wrap',
    padding: 16, gap: 16,
  },
  tile: {
    width: TILE, height: TILE,
    backgroundColor: C.BG_CARD,
    borderRadius: 14, borderTopWidth: 3,
    alignItems: 'center', justifyContent: 'center',
    padding: 12, elevation: 4,
    shadowColor: '#000', shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.5, shadowRadius: 4,
  },
  iconBox: {
    width: 64, height: 64, borderRadius: 18,
    alignItems: 'center', justifyContent: 'center', marginBottom: 12,
  },
  icon:      { fontSize: 30 },
  tileLabel: { fontSize: 15, fontWeight: 'bold', color: C.TEXTO_CLARO, textAlign: 'center' },
  footer: {
    paddingHorizontal: 20, paddingTop: 10,
    borderTopWidth: 1, borderTopColor: C.BORDA,
    backgroundColor: C.BG_SIDEBAR,
    alignItems: 'center',
  },
  footerTxt: { color: C.TEXTO_MUTED, fontSize: 12 },
});
