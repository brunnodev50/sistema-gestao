import React from 'react';
import { NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { C } from './src/config/colors';

import LoginScreen            from './src/screens/LoginScreen';
import HomeScreen             from './src/screens/HomeScreen';
import ClientesScreen         from './src/screens/ClientesScreen';
import ProdutosScreen         from './src/screens/ProdutosScreen';
import NovoClienteScreen      from './src/screens/NovoClienteScreen';
import NovoProdutoScreen      from './src/screens/NovoProdutoScreen';
import FornecedoresScreen     from './src/screens/FornecedoresScreen';
import NovoFornecedorScreen   from './src/screens/NovoFornecedorScreen';
import PdvScreen              from './src/screens/PdvScreen';
import VendasScreen           from './src/screens/VendasScreen';
import VendaDetalhesScreen    from './src/screens/VendaDetalhesScreen';
import FuncionariosScreen     from './src/screens/FuncionariosScreen';
import NovoFuncionarioScreen  from './src/screens/NovoFuncionarioScreen';
import MovimentacaoScreen     from './src/screens/MovimentacaoScreen';
import RelatorioEstoqueScreen    from './src/screens/RelatorioEstoqueScreen';
import RelatorioFinanceiroScreen from './src/screens/RelatorioFinanceiroScreen';
import ResetSenhaScreen          from './src/screens/ResetSenhaScreen';

const Stack = createNativeStackNavigator();

const HDR_CLARO = {
  headerStyle:      { backgroundColor: '#ffffff' },
  headerTintColor:  C.PRIMARIA,
  headerTitleStyle: { color: '#1e1e3c', fontWeight: 'bold' },
  contentStyle:     { backgroundColor: '#f0f2fa' },
};

const HDR_ESCURO = {
  headerStyle:      { backgroundColor: C.BG_SIDEBAR },
  headerTintColor:  C.PRIMARIA,
  headerTitleStyle: { color: C.TEXTO_CLARO, fontWeight: 'bold' },
  contentStyle:     { backgroundColor: C.BG_ESCURO },
};

export default function App() {
  return (
    <NavigationContainer>
      <Stack.Navigator screenOptions={{ headerShown: false }}>
        <Stack.Screen name="Login"      component={LoginScreen} />
        <Stack.Screen name="ResetSenha" component={ResetSenhaScreen} options={{ headerShown: false }} />
        <Stack.Screen name="Home"       component={HomeScreen} />

        <Stack.Screen name="ClientesStack" options={{ headerShown: false }}>
          {() => (
            <Stack.Navigator screenOptions={HDR_CLARO}>
              <Stack.Screen name="ClientesList" component={ClientesScreen}    options={{ headerShown: false }} />
              <Stack.Screen name="NovoCliente"  component={NovoClienteScreen}
                options={({ route }) => ({ title: route.params?.cliente ? 'Editar Cliente' : 'Novo Cliente' })} />
            </Stack.Navigator>
          )}
        </Stack.Screen>

        <Stack.Screen name="ProdutosStack" options={{ headerShown: false }}>
          {() => (
            <Stack.Navigator screenOptions={HDR_CLARO}>
              <Stack.Screen name="ProdutosList" component={ProdutosScreen} options={{ headerShown: false }} />
              <Stack.Screen name="NovoProduto"  component={NovoProdutoScreen}
                options={({ route }) => ({ title: route.params?.produto ? 'Editar Produto' : 'Novo Produto' })} />
            </Stack.Navigator>
          )}
        </Stack.Screen>
        <Stack.Screen name="PdvStack" options={{ headerShown: false }}>
          {() => (
            <Stack.Navigator screenOptions={HDR_CLARO}>
              <Stack.Screen name="PdvMain" component={PdvScreen}
                options={{ title: 'PDV — Ponto de Venda' }} />
            </Stack.Navigator>
          )}
        </Stack.Screen>

        <Stack.Screen name="VendasStack" options={{ headerShown: false }}>
          {() => (
            <Stack.Navigator screenOptions={HDR_CLARO}>
              <Stack.Screen name="VendasList"    component={VendasScreen}
                options={{ title: 'Histórico de Vendas', headerShown: true }} />
              <Stack.Screen name="VendaDetalhes" component={VendaDetalhesScreen}
                options={({ route }) => ({ title: `Venda #${route.params?.venda?.id ?? ''}` })} />
            </Stack.Navigator>
          )}
        </Stack.Screen>

        <Stack.Screen name="FornecedoresStack" options={{ headerShown: false }}>
          {() => (
            <Stack.Navigator screenOptions={HDR_CLARO}>
              <Stack.Screen name="FornecedoresList" component={FornecedoresScreen} options={{ headerShown: false }} />
              <Stack.Screen name="NovoFornecedor"   component={NovoFornecedorScreen}
                options={({ route }) => ({ title: route.params?.fornecedor ? 'Editar Fornecedor' : 'Novo Fornecedor' })} />
            </Stack.Navigator>
          )}
        </Stack.Screen>

        <Stack.Screen name="FuncionariosStack" options={{ headerShown: false }}>
          {() => (
            <Stack.Navigator screenOptions={HDR_CLARO}>
              <Stack.Screen name="FuncionariosList" component={FuncionariosScreen}
                options={{ title: 'Funcionários', headerShown: true }} />
              <Stack.Screen name="NovoFuncionario"  component={NovoFuncionarioScreen}
                options={({ route }) => ({ title: route.params?.funcionario ? 'Editar Funcionário' : 'Novo Funcionário' })} />
            </Stack.Navigator>
          )}
        </Stack.Screen>

        <Stack.Screen name="MovimentacaoStack" options={{ headerShown: false }}>
          {() => (
            <Stack.Navigator screenOptions={HDR_CLARO}>
              <Stack.Screen name="MovimentacaoMain" component={MovimentacaoScreen}
                options={{ title: 'Movimentação de Estoque', headerShown: true }} />
            </Stack.Navigator>
          )}
        </Stack.Screen>

        <Stack.Screen name="RelEstoqueStack" options={{ headerShown: false }}>
          {() => (
            <Stack.Navigator screenOptions={HDR_CLARO}>
              <Stack.Screen name="RelEstoqueMain" component={RelatorioEstoqueScreen}
                options={{ title: 'Relatório de Estoque', headerShown: true }} />
            </Stack.Navigator>
          )}
        </Stack.Screen>

        <Stack.Screen name="RelFinanceiroStack" options={{ headerShown: false }}>
          {() => (
            <Stack.Navigator screenOptions={HDR_CLARO}>
              <Stack.Screen name="RelFinanceiroMain" component={RelatorioFinanceiroScreen}
                options={{ title: 'Relatório Financeiro', headerShown: true }} />
            </Stack.Navigator>
          )}
        </Stack.Screen>

      </Stack.Navigator>
    </NavigationContainer>
  );
}
